@login
Feature: Login
  As an OrangeHRM user
  I want to sign in with my credentials
  So that I can reach the HR system securely

  Background:
    Given I am on the OrangeHRM login page

  @smoke
  Scenario: Admin logs in with valid credentials
    When I log in as the admin user
    Then I should see the Dashboard

  Scenario Outline: Login is rejected for invalid credentials
    When I log in with username "<username>" and password "<password>"
    Then I should see the login error "Invalid credentials"

    Examples:
      | username  | password  |
      | Admin     | wrongpass |
      | nobody    | admin123  |
      | nobody    | wrongpass |

  Scenario: Both fields are required
    When I submit the login form without entering credentials
    Then I should see 2 "Required" validation messages

  @smoke
  Scenario: Admin logs out
    Given I am logged in as the admin user
    When I log out
    Then I should be back on the login page
