package com.orangehrm.steps;

import com.orangehrm.context.TestContext;
import com.orangehrm.pages.DashboardPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NavigationSteps {

    private final TestContext context;

    public NavigationSteps(TestContext context) {
        this.context = context;
    }

    private DashboardPage shell() {
        return new DashboardPage(context.getDriver());
    }

    @When("I open the {string} menu")
    public void iOpenTheMenu(String menuItem) {
        shell().openMenu(menuItem);
    }

    @Then("the page header should read {string}")
    public void thePageHeaderShouldRead(String expected) {
        assertEquals(expected, shell().headerTitle());
    }
}
