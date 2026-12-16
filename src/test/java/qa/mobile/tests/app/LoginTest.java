package qa.mobile.tests.app;

import org.testng.annotations.Test;
import qa.mobile.config.Platform;
import qa.mobile.data.OnPlatform;
import qa.mobile.tests.Groups;

import static org.assertj.core.api.Assertions.assertThat;
import static qa.mobile.data.TestData.LOCKED_USERNAME;
import static qa.mobile.data.TestData.PASSWORD;
import static qa.mobile.data.TestData.USERNAME;

public class LoginTest extends BaseAppTest {

    @Test(groups = {Groups.REGRESSION, Groups.SMOKE}, description = "A user logs in from the menu and gets the catalog")
    public void userLogsInFromTheMenu() {
        var catalog = catalog().openMenu().openLogin().logIn(USERNAME, PASSWORD);

        assertThat(catalog.visibleProductNames()).isNotEmpty();
    }

    @Test(groups = Groups.REGRESSION, description = "Empty username: error")
    public void usernameIsRequired() {
        var login = catalog().openMenu().openLogin().submit("", PASSWORD);

        assertThat(login.errorMessage()).isEqualTo("Username is required");
    }

    /** The two apps word this error differently: a real inconsistency that a test makes visible. */
    @Test(groups = Groups.REGRESSION, description = "Empty password: error")
    public void passwordIsRequired() {
        var login = catalog().openMenu().openLogin().submit(USERNAME, "");

        assertThat(login.errorMessage())
                .isEqualTo(new OnPlatform("Enter Password", "Password is required").value());
    }

    @Test(groups = Groups.REGRESSION, description = "A locked user cannot log in")
    public void lockedUserCannotLogIn() {
        onlyOn(Platform.ANDROID, "the iOS app has no locked user");

        var login = catalog().openMenu().openLogin().submit(LOCKED_USERNAME, PASSWORD);

        assertThat(login.errorMessage()).isEqualTo("Sorry this user has been locked out.");
    }
}
