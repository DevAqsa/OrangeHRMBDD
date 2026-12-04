package com.orangehrm.context;

import org.openqa.selenium.WebDriver;

import java.util.HashMap;
import java.util.Map;

/**
 * Per-scenario state shared between hooks and step classes.
 * PicoContainer creates one instance per scenario and injects it via constructors.
 */
public class TestContext {

    private WebDriver driver;
    private final Map<String, Object> scenarioData = new HashMap<>();

    public WebDriver getDriver() {
        if (driver == null) {
            throw new IllegalStateException("WebDriver has not been started for this scenario");
        }
        return driver;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public boolean hasDriver() {
        return driver != null;
    }

    public void put(String key, Object value) {
        scenarioData.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        if (!scenarioData.containsKey(key)) {
            throw new IllegalStateException("No scenario data stored under '" + key + "'");
        }
        return (T) scenarioData.get(key);
    }
}
