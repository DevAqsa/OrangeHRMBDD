package com.orangehrm.steps;

import com.orangehrm.config.ConfigReader;
import com.orangehrm.context.TestContext;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoginSteps {

    private final TestContext context;

    public LoginSteps(TestContext context) {
        this.context = context;
    }

    private LoginPage loginPage() {
        return new LoginPage(context.getDriver());
    }

    private DashboardPage dashboard() {
        return new DashboardPage(context.getDriver());
    }

    @Given("I am on the OrangeHRM login page")
    public void iAmOnTheLoginPage() {
        loginPage().open();
    }

    @Given("I am logged in as the admin user")
    public void iAmLoggedInAsAdmin() {
        loginPage().open();
        iLogInAsAdmin();
        assertTrue(dashboard().isLoaded(), "Dashboard did not load after admin login");
    }

    @When("I log in as the admin user")
    public void iLogInAsAdmin() {
        loginPage().loginAs(ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));
    }

    @When("I log in with username {string} and password {string}")
    public void iLogInWith(String username, String password) {
        loginPage().loginAs(username, password);
    }

    @When("I submit the login form without entering credentials")
    public void iSubmitEmptyLoginForm() {
        loginPage().submit();
    }

    @When("I log out")
    public void iLogOut() {
        dashboard().logout();
    }

    @Then("I should see the Dashboard")
    public void iShouldSeeTheDashboard() {
        assertTrue(dashboard().isLoaded(), "Dashboard did not load");
        assertEquals("Dashboard", dashboard().headerTitle());
    }

    @Then("I should see the login error {string}")
    public void iShouldSeeLoginError(String expected) {
        assertEquals(expected, loginPage().errorMessage());
    }

    @Then("I should see {int} {string} validation messages")
    public void iShouldSeeValidationMessages(int count, String message) {
        assertEquals("Required", message, "Only 'Required' messages are supported by this step");
        assertEquals(count, loginPage().requiredFieldErrorCount());
    }

    @Then("I should be back on the login page")
    public void iShouldBeOnLoginPage() {
        assertTrue(loginPage().isLoaded(), "Login page was not shown after logout");
    }
}
