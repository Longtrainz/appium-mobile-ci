"""Build public Allure reports from a limited set of test metadata."""
import hashlib
import json
import shutil
import os
import re
import subprocess
import sys
from pathlib import Path

PLATFORMS = {"android": "Android", "ios": "iOS"}
SITE = Path("site")


RAW = Path("target/allure-results")
MEDIA = Path("target/public-media")
MIB = 1024 * 1024
TYPES = {("Screenshot", "image/png"): ".png", ("Screen recording", "video/mp4"): ".mp4"}


def archive_results():
    # Keep the originals for Pages. Videos may be attached to a test, step or teardown.
    def strip_video(item):
        if "attachments" in item:
            item["attachments"] = [
                a for a in item["attachments"]
                if not a.get("type", "").startswith("video/")
                and not a.get("source", "").lower().endswith(".mp4")
            ]
        for key in ("steps", "befores", "afters"):
            for child in item.get(key, []):
                strip_video(child)

    archive = Path("target/archive-results")
    shutil.copytree(RAW, archive, ignore=shutil.ignore_patterns("*.mp4", "*.MP4"))
    for pattern in ("*-result.json", "*-container.json"):
        for path in archive.glob(pattern):
            data = json.loads(path.read_text())
            strip_video(data)
            path.write_text(json.dumps(data))


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


# Only structured diagnostics go to Pages. Raw messages may include credentials or DOM content.
EXCEPTION = re.compile(r"[\w.$]+(?:Exception|Error)\b")
FRAME = re.compile(r"at (?:[\w.]+(?:@[\w.+-]+)?/)?[\w.$]+(?:\.<(?:init|clinit)>)?"
                   r"\((?:[\w$.-]+\.java(?::\d+)?|Native Method|Unknown Source)\)")
DEMO = re.compile(r"\[Demo failure\]\s*expected:\s*999\s+but was:\s*(\d{1,6})")


def public_diagnostics(details):
    trace = details.get("trace") or ""
    reason = details.get("message") or ""
    kind = EXCEPTION.match(trace)
    message = kind[0] if kind else "See run artifacts for full diagnostics"
    demo = DEMO.fullmatch(reason.strip())
    if demo and message == "java.lang.AssertionError":
        message += f" — Demo failure: expected 999 items, actual count {demo[1]}"

    frames = []
    location = None
    for line in trace.splitlines():
        line = line.strip()
        if FRAME.fullmatch(line):
            frames.append(line)
            if not location and line.startswith("at qa.mobile."):
                location = line
        elif line.startswith(("Caused by: ", "Suppressed: ")):
            prefix, _, cause = line.partition(": ")
            match = EXCEPTION.match(cause)
            if match:
                frames.append(f"{prefix}: {match[0]}")
        elif re.fullmatch(r"\.\.\. \d+ more", line):
            frames.append(line)
    if location:
        message += "\n" + location
    if len(frames) > 160:
        frames = frames[:120] + ["... see run artifacts for omitted frames ..."] + frames[-40:]
    return {"message": message, "trace": "\n".join(frames)}


def failure_details(test, fixtures, budget):
    public = public_diagnostics(test.get("statusDetails") or {})
    media = []
    for item in [test, *fixtures]:
        for att in item.get("attachments", []):
            ext = TYPES.get((att.get("name"), att.get("type")))
            name = att.get("source", "")
            if not ext or not re.fullmatch(r"[\w-]+" + re.escape(ext), name):
                continue
            path = RAW / name
            if not path.is_file() or path.is_symlink():
                continue
            size = path.stat().st_size
            if not 0 < size <= min(30 * MIB, budget):
                print(f"::warning::Skipped {name} due to media limits", file=sys.stderr)
                continue
            MEDIA.mkdir(exist_ok=True)
            shutil.copyfile(path, MEDIA / name)
            budget -= size
            media.append(dict(name=att["name"], type=att["type"], source=name))
    return public, media, budget


def stage_media(report, platform, results, fresh):
    for test in report["tests"]:
        for att in test.get("attachments", []):
            name = att["source"]
            if not re.fullmatch(r"[\w-]+\.(png|mp4)", name):
                raise ValueError("Invalid media filename")
            dest = results / name
            if fresh:
                shutil.copyfile(Path("incoming/public-media") / name, dest)
            else:
                # Allure renames attachments. Restore them from the last deployment.
                file = report["media"][name]
                if not re.fullmatch(r"[\w-]+\.(png|mp4)", file):
                    raise ValueError("Invalid published filename")
                base = os.environ["BASE_URL"].rstrip("/")
                subprocess.run(["curl", "-fsSL", "--retry", "3", "-o", str(dest),
                                f"{base}/{platform}/data/attachments/{file}"], check=True)


# Only render known demo fixtures. Never copy arbitrary runtime arguments to Pages.
PRODUCTS = ("Sauce Labs Backpack", "Sauce Labs Backpack - Black",
            "Sauce Labs Backpack (orange)", "Sauce Labs Backpack - Orange",
            "Test.allTheThings() T-Shirt (yellow)", "Test.allTheThings() T-Shirt - Yellow")
PUBLIC_VALUES = {
    "product": PRODUCTS,
    "productName": PRODUCTS,
    "address": ("https://www.saucedemo.com", "not a url"),
    "user": ("bob@example.com", "alice@example.com", ""),
    "username": ("standard_user", "locked_out_user"),
    "sort": ("NAME_ASCENDING", "NAME_DESCENDING", "PRICE_ASCENDING", "PRICE_DESCENDING"),
    "option": ("Price (low to high)", "Price (high to low)", "Name (A to Z)", "Name (Z to A)"),
}


def public_step_names():
    names = set()
    for source in Path("src/test/java").rglob("*.java"):
        for template in re.findall(r'@Step\("([^"]+)"\)', source.read_text()):
            fields = re.findall(r"\{([^}]+)\}", template)
            if not fields:
                names.add(template)
            elif len(fields) == 1:
                field = fields[0]
                for value in PUBLIC_VALUES.get(field, ()):
                    names.add(template.replace("{" + field + "}", value))
    return names


def public_results():
    names = public_step_names()

    def clean(item, root=False):
        result = {k: item[k] for k in ("status", "start", "stop", "stage") if k in item}
        if root:
            for key in ("uuid", "historyId", "fullName", "name"):
                if key in item:
                    result[key] = item[key]
            result["labels"] = [label for label in item.get("labels", [])
                                if label["name"] in ("suite", "parentSuite", "subSuite",
                                                     "testClass", "testMethod", "package")]
        else:
            result["name"] = item["name"] if item["name"] in names else "Step (value hidden)"
            if item.get("status") in ("failed", "broken") and item.get("statusDetails"):
                # Allure shows step messages separately. Keep the stack only once per test.
                result["statusDetails"] = {"message": public_diagnostics(item["statusDetails"])["message"]}
        result["steps"] = [clean(step) for step in item.get("steps", [])]
        return result

    # TestNG @AfterMethod attachments live in fixture containers.
    fixtures = {}
    for path in RAW.glob("*-container.json"):
        container = json.loads(path.read_text())
        for uuid in container.get("children", []):
            fixtures.setdefault(uuid, []).extend(container.get("afters", []))
    tests = []
    budget = 150 * MIB
    for path in sorted(RAW.glob("*-result.json")):
        test = json.loads(path.read_text())
        result = clean(test, True)
        if test.get("status") in ("failed", "broken"):
            details, media, budget = failure_details(test, fixtures.get(test["uuid"], []), budget)
            result.update(statusDetails=details, attachments=media)
        tests.append(result)
    return tests


def build():
    # Pages replaces the whole site. Carry forward the other platform's public data.
    state = json.loads(Path("previous.json").read_text())
    current = []
    for platform in PLATFORMS:
        path = Path("incoming") / f"{platform}.json"
        if path.exists():
            tests = json.loads(path.read_text())
            if tests:
                state[platform] = dict(tests=tests, suite=os.environ["SUITE"],
                                       run=int(os.environ["GITHUB_RUN_NUMBER"]))
                current.append(platform)
    if not current:
        raise SystemExit("No new Allure test results. Leaving Pages unchanged.")

    SITE.mkdir()
    links = []
    for platform, title in PLATFORMS.items():
        if platform not in state:
            continue
        report = state[platform]
        results = Path("public-results") / platform
        results.mkdir(parents=True)
        stage_media(report, platform, results, platform in current)
        for i, test in enumerate(report["tests"]):
            (results / f"{i}-result.json").write_text(json.dumps(test))
        subprocess.run(["allure", "generate", str(results), "-o", str(SITE / platform)], check=True)
        files = {digest(f): f.name for f in (SITE / platform / "data/attachments").glob("*") if f.is_file()}
        report["media"] = {f.name: files[digest(f)] for f in results.iterdir()
                           if f.suffix in (".png", ".mp4") and digest(f) in files}
        links.append(f'<p><a href="{platform}/">{title} · {report["suite"]} · run #{report["run"]}</a></p>')
    (SITE / "index.html").write_text(
        '<!doctype html><meta charset="utf-8"><title>Mobile tests</title>'
        '<style>body{font:18px system-ui;max-width:42rem;margin:10vh auto;padding:1rem}</style>'
        '<h1>Mobile tests</h1><p>Latest Allure reports</p>' + "".join(links))
    (SITE / "reports.json").write_text(json.dumps(state))


def summary(url):
    print("## Allure · " + os.environ["SUITE"])
    if os.getenv("DEMO_FAILURE_TARGET") in ("web", "native"):
        print("> **Demo failure enabled** — the cart test intentionally expects 999 items after adding one.\n")
    print("| Platform | Total | Passed | Failed | Broken | Skipped | Unknown |")
    print("|---|---:|---:|---:|---:|---:|---:|")
    for platform, title in PLATFORMS.items():
        if os.environ["REQUESTED"] not in (platform, "both"):
            continue
        source = Path("incoming") / f"{platform}.json"
        if not source.exists() or not json.loads(source.read_text()):
            print(f"| {title} — no results | — | — | — | — | — | — |")
            continue
        stats = json.loads((SITE / platform / "widgets/summary.json").read_text())["statistic"]
        counts = [stats[k] for k in ("total", "passed", "failed", "broken", "skipped", "unknown")]
        print(f"| [{title} report]({url.rstrip('/')}/{platform}/) | " + " | ".join(map(str, counts)) + " |")
    print("\nLinks open the latest report per platform. Download this run’s artifacts for full diagnostics.")


if __name__ == "__main__":
    if sys.argv[1] == "archive":
        archive_results()
    elif sys.argv[1] == "export":
        print(json.dumps(public_results()))
    elif sys.argv[1] == "build":
        build()
    elif sys.argv[1] == "summary":
        summary(sys.argv[2])
