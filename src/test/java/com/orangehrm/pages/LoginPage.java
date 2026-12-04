package com.orangehrm.pages;

import com.orangehrm.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class LoginPage extends BasePage {

    private static final By USERNAME = By.name("username");
    private static final By PASSWORD = By.name("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By ERROR_ALERT = By.cssSelector(".oxd-alert-content-text");
    private static final By FIELD_ERRORS = By.cssSelector(".oxd-input-field-error-message");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(ConfigReader.get("baseUrl"));
        visible(USERNAME);
        return this;
    }

    public void enterUsername(String username) {
        type(USERNAME, username);
    }

    public void enterPassword(String password) {
        type(PASSWORD, password);
    }

    public void submit() {
        click(LOGIN_BUTTON);
    }

    public void loginAs(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        submit();
    }

    public boolean isLoaded() {
        waitForUrlContaining("/auth/login");
        return visible(LOGIN_BUTTON).isDisplayed();
    }

    public String errorMessage() {
        return text(ERROR_ALERT);
    }

    /** Count of "Required" validation messages under the inputs. */
    public int requiredFieldErrorCount() {
        visible(FIELD_ERRORS);
        List<WebElement> errors = driver.findElements(FIELD_ERRORS);
        return (int) errors.stream().filter(e -> e.getText().trim().equals("Required")).count();
    }
}
