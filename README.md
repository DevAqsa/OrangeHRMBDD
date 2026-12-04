# OrangeHRM BDD Framework

[![BDD tests](https://github.com/DevAqsa/OrangeHRMBDD/actions/workflows/tests.yml/badge.svg)](https://github.com/DevAqsa/OrangeHRMBDD/actions/workflows/tests.yml)

Behaviour-driven UI tests as readable Gherkin over a Cucumber + Selenium framework.

Scenarios are written in plain-language Gherkin. Each step maps to a step definition, and the step definitions drive the [OrangeHRM open-source demo](https://opensource-demo.orangehrmlive.com) through page objects.

## Stack

| Layer           | Tool                                          |
|-----------------|-----------------------------------------------|
| Language/build  | Java 17+, Maven                               |
| BDD             | Cucumber 7 (JUnit Platform engine)            |
| Browser driving | Selenium 4 (Selenium Manager fetches drivers) |
| DI              | Cucumber PicoContainer                        |
| Assertions      | JUnit 5                                       |

## Layout

```
src/test/
├── java/com/orangehrm/
│   ├── config/ConfigReader.java     # config.properties + -D overrides
│   ├── context/TestContext.java     # per-scenario driver and shared data
│   ├── driver/DriverFactory.java    # chrome / firefox / edge, headless option
│   ├── hooks/Hooks.java             # start browser; screenshot on failure; quit
│   ├── pages/                       # page objects (Login, Dashboard, PIM)
│   ├── runner/RunCucumberTest.java  # JUnit Platform suite
│   └── steps/                       # step definitions
└── resources/
    ├── features/                    # login, navigation, pim .feature files
    ├── config.properties
    └── junit-platform.properties    # glue, reports, parallelism
```

## Running

You need a JDK 17 or newer, Maven, and Chrome, Firefox or Edge.

```powershell
mvn test
```

To run headless or in another browser:

```powershell
mvn test "-Dheadless=true" "-Dbrowser=firefox"
```

To run only some scenarios, filter by tag (`@smoke`, `@login`, `@navigation`, `@pim`):

```powershell
mvn test "-Dcucumber.filter.tags=@smoke"
```

Any key in `config.properties` (for example `baseUrl` or `explicitWaitSeconds`) can be overridden with `-D<key>=<value>` in the same way.

## Running against a local OrangeHRM (Docker)

The public demo is sometimes down for maintenance. If it is, you can run OrangeHRM 5.7 and MariaDB locally with Docker. The site is then served at `http://localhost:8090`.

First, start the containers:

```powershell
docker compose -f docker/docker-compose.yml up -d
```

The first time only, install OrangeHRM. The installer is non-interactive and reads `docker/install-config.yaml`:

```powershell
docker compose -f docker/docker-compose.yml exec -T orangehrm sh -c "chown -R www-data:www-data lib/confs; php installer/cli_install.php"
```

Then run the tests with the local profile. `-Denv=local` layers `config-local.properties` on top of `config.properties`:

```powershell
mvn test "-Denv=local" "-Dheadless=true"
```

The admin password in `docker/install-config.yaml` must match the one in `src/test/resources/config-local.properties`. Both are test-only values for this local instance. To stop the containers, run `docker compose -f docker/docker-compose.yml down`. To also wipe the database and start fresh, add `-v` to that command.

## Continuous integration

[`.github/workflows/tests.yml`](.github/workflows/tests.yml) runs the whole suite headless in both Chrome and Firefox. It runs on every push to `main` and on every pull request. Each run follows these steps:

1. Start OrangeHRM and MariaDB with `docker/docker-compose.yml`.
2. Install OrangeHRM with the command-line installer.
3. Run `mvn test -Denv=local` against it.

Because it uses its own OrangeHRM instance, CI doesn't depend on the public demo being up. Each browser's Cucumber and Surefire reports are uploaded as run artifacts.

You can also start a run by hand from the **Actions** tab, using **Run workflow**. That form takes an optional tag expression, such as `@smoke`.

## Reports

Each run writes its reports to `target/cucumber-reports/`:

- `cucumber.html` is the readable report. When a scenario fails, its screenshot is attached here.
- `cucumber.json` is the JSON report for CI tools.

## Adding a scenario

1. Write the scenario in a `.feature` file under `src/test/resources/features`.
2. Run `mvn test`. For any step that has no definition yet, Cucumber prints a snippet you can start from.
3. Put the step definition in the matching class under `steps/`. If a step class needs per-scenario state, give it a `TestContext` constructor parameter.
4. Put locators and page interactions in a page object under `pages/`, not in the step definitions.

## Notes

- The tests run against OrangeHRM's shared public demo. Its data is reset from time to time and other people use it too, so the PIM scenarios create employees with random IDs (`BDD#######`).
- Parallel runs are turned off by default. To turn them on, set `cucumber.execution.parallel.enabled=true` in `junit-platform.properties`.
