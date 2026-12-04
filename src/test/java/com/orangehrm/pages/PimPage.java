package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** PIM module: Add Employee form and Employee List search. */
public class PimPage extends BasePage {

    private static final By ADD_EMPLOYEE_TAB = By.xpath("//a[normalize-space()='Add Employee']");
    private static final By EMPLOYEE_LIST_TAB = By.xpath("//a[normalize-space()='Employee List']");

    private static final By FIRST_NAME = By.name("firstName");
    private static final By MIDDLE_NAME = By.name("middleName");
    private static final By LAST_NAME = By.name("lastName");
    private static final By EMPLOYEE_ID = inputForLabel("Employee Id");
    private static final By SUBMIT = By.cssSelector("button[type='submit']");
    private static final By SUCCESS_TOAST = By.cssSelector(".oxd-toast--success");

    private static final By PERSONAL_DETAILS_NAME = By.cssSelector(".orangehrm-edit-employee-name h6");
    private static final By RESULT_ROWS = By.cssSelector(".oxd-table-body .oxd-table-card");
    private static final By NO_RECORDS = By.xpath("//span[normalize-space()='No Records Found']");
    /** "(N) Records Found" / "(1) Record Found" / "No Records Found" above the table. */
    private static final By RECORDS_HEADER = By.xpath("//span[contains(normalize-space(),'Record') and contains(normalize-space(),'Found')]");

    public PimPage(WebDriver driver) {
        super(driver);
    }

    /** Text input that follows a form label, e.g. "Employee Id". */
    private static By inputForLabel(String label) {
        return By.xpath("//label[normalize-space()='" + label + "']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    }

    public void openAddEmployee() {
        click(ADD_EMPLOYEE_TAB);
        visible(FIRST_NAME);
    }

    /**
     * Opens the Employee List and waits until its results header has rendered. Opening the PIM menu
     * already lands here, and clicking the tab again would reload the page under any typed input.
     */
    public void openEmployeeList() {
        if (!driver.getCurrentUrl().contains("/pim/viewEmployeeList")) {
            click(EMPLOYEE_LIST_TAB);
            waitForUrlContaining("/pim/viewEmployeeList");
        }
        waitForLoaderToDisappear();
        visible(RECORDS_HEADER);
    }

    public void fillEmployee(String firstName, String middleName, String lastName, String employeeId) {
        type(FIRST_NAME, firstName);
        if (middleName != null && !middleName.isBlank()) {
            type(MIDDLE_NAME, middleName);
        }
        type(LAST_NAME, lastName);
        type(EMPLOYEE_ID, employeeId);
    }

    public void save() {
        click(SUBMIT);
    }

    public boolean saveSucceeded() {
        visible(SUCCESS_TOAST);
        waitForUrlContaining("/pim/viewPersonalDetails");
        return true;
    }

    public String personalDetailsName() {
        WebElement header = visible(PERSONAL_DETAILS_NAME);
        // The name header renders before its text is filled in
        wait.until(d -> !header.getText().isBlank());
        return header.getText().trim();
    }

    public void searchByEmployeeId(String employeeId) {
        type(EMPLOYEE_ID, employeeId);
        wait.until(ExpectedConditions.attributeToBe(EMPLOYEE_ID, "value", employeeId));
        click(SUBMIT);
        waitForLoaderToDisappear();
    }

    /** Waits for the results table to show either rows or the empty-state message. */
    public List<WebElement> resultRows() {
        wait.until(d -> !d.findElements(RESULT_ROWS).isEmpty() || !d.findElements(NO_RECORDS).isEmpty());
        return driver.findElements(RESULT_ROWS);
    }

    public boolean noRecordsFound() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(NO_RECORDS));
        return isDisplayed(NO_RECORDS);
    }

    /** Polls the table, since rows from the unfiltered list can linger briefly after a search. */
    public boolean resultsContain(String employeeId, String firstAndMiddleName, String lastName) {
        try {
            return wait.until(d -> d.findElements(RESULT_ROWS).stream()
                    .map(WebElement::getText)
                    .anyMatch(text -> text.contains(employeeId)
                            && text.contains(firstAndMiddleName)
                            && text.contains(lastName)));
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }
}
