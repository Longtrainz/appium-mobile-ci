package qa.mobile.tests;

/** TestNG groups. Suites in src/test/resources/suites select tests by these names. */
public final class Groups {

    /** A few critical tests: run on every change. */
    public static final String SMOKE = "smoke";

    /** All native app tests. */
    public static final String REGRESSION = "regression";

    /** Tests of a website in the phone browser. */
    public static final String WEB = "web";

    private Groups() {
    }
}
