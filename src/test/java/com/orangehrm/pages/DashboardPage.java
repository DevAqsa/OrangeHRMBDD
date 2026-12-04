package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** The logged-in shell: header, side menu and user dropdown. */
public class DashboardPage extends BasePage {

    private static final By PAGE_HEADER = By.cssSelector(".oxd-topbar-header-breadcrumb-module");
    private static final By USER_DROPDOWN = By.cssSelector(".oxd-userdropdown-tab");
    private static final By LOGOUT_LINK = By.xpath("//a[normalize-space()='Logout']");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        waitForUrlContaining("/dashboard");
        return visible(PAGE_HEADER).isDisplayed();
    }

    public String headerTitle() {
        return text(PAGE_HEADER);
    }

    public void openMenu(String menuItem) {
        click(By.xpath("//span[contains(@class,'oxd-main-menu-item--name') and normalize-space()='" + menuItem + "']"));
        waitForHeader(menuItem);
    }

    /** Waits until the breadcrumb header shows the given module name. */
    public void waitForHeader(String expected) {
        wait.until(d -> expected.equals(d.findElement(PAGE_HEADER).getText().trim()));
    }

    public void logout() {
        click(USER_DROPDOWN);
        click(LOGOUT_LINK);
    }
}
