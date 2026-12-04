package com.orangehrm.runner;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * Entry point for Maven Surefire. Glue, plugins and parallelism are configured in
 * src/test/resources/junit-platform.properties. Filter by tag with
 * {@code mvn test -Dcucumber.filter.tags="@smoke"}.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
public class RunCucumberTest {
}
