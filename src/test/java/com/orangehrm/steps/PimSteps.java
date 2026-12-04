package com.orangehrm.steps;

import com.orangehrm.context.TestContext;
import com.orangehrm.pages.PimPage;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PimSteps {

    private static final String EMPLOYEE_ID = "employeeId";
    private static final String FIRST_NAME = "firstName";
    private static final String MIDDLE_NAME = "middleName";
    private static final String LAST_NAME = "lastName";

    private final TestContext context;

    public PimSteps(TestContext context) {
        this.context = context;
    }

    private PimPage pim() {
        return new PimPage(context.getDriver());
    }

    /** OrangeHRM caps Employee Id at 10 characters and requires it to be unique. */
    private static String uniqueEmployeeId() {
        return "BDD" + ThreadLocalRandom.current().nextInt(1_000_000, 10_000_000);
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    @When("I add an employee with these details:")
    public void iAddAnEmployee(DataTable table) {
        Map<String, String> row = table.asMaps().get(0);
        String employeeId = uniqueEmployeeId();
        String first = valueOrEmpty(row.get(FIRST_NAME));
        String middle = valueOrEmpty(row.get(MIDDLE_NAME));
        String last = valueOrEmpty(row.get(LAST_NAME));

        PimPage pim = pim();
        pim.openAddEmployee();
        pim.fillEmployee(first, middle, last, employeeId);
        pim.save();

        context.put(EMPLOYEE_ID, employeeId);
        context.put(FIRST_NAME, first);
        context.put(MIDDLE_NAME, middle);
        context.put(LAST_NAME, last);
    }

    @Given("I have added an employee with these details:")
    public void iHaveAddedAnEmployee(DataTable table) {
        iAddAnEmployee(table);
        theEmployeeShouldBeSaved();
    }

    @Then("the employee should be saved")
    public void theEmployeeShouldBeSaved() {
        assertTrue(pim().saveSucceeded(), "Employee was not saved");
    }

    @Then("the personal details page should show {string}")
    public void personalDetailsShouldShow(String expectedName) {
        assertEquals(expectedName, pim().personalDetailsName());
    }

    @When("I search the employee list by that employee id")
    public void iSearchByStoredEmployeeId() {
        iSearchByEmployeeId(context.get(EMPLOYEE_ID));
    }

    @When("I search the employee list by employee id {string}")
    public void iSearchByEmployeeId(String employeeId) {
        PimPage pim = pim();
        pim.openEmployeeList();
        pim.searchByEmployeeId(employeeId);
    }

    @Then("the results should list that employee")
    public void theResultsShouldListThatEmployee() {
        String first = context.get(FIRST_NAME);
        String middle = context.get(MIDDLE_NAME);
        String firstAndMiddle = middle.isEmpty() ? first : first + " " + middle;
        String id = context.get(EMPLOYEE_ID);

        assertTrue(pim().resultsContain(id, firstAndMiddle, context.get(LAST_NAME)),
                "Employee " + id + " was not found in the search results");
    }

    @Then("I should see {string}")
    public void iShouldSee(String message) {
        assertEquals("No Records Found", message, "Only 'No Records Found' is supported by this step");
        assertTrue(pim().noRecordsFound(), "Expected the empty-results message");
    }
}
