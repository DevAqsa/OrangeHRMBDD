@pim
Feature: Employee management (PIM)
  As an HR admin
  I want to add employees and find them again
  So that the employee directory stays accurate

  Background:
    Given I am logged in as the admin user
    And I open the "PIM" menu

  @smoke
  Scenario: Add a new employee
    When I add an employee with these details:
      | firstName | middleName | lastName |
      | Ava       | Grace      | Tester   |
    Then the employee should be saved
    And the personal details page should show "Ava Tester"

  Scenario: Find a newly added employee by employee id
    Given I have added an employee with these details:
      | firstName | middleName | lastName |
      | Liam      |            | Searcher |
    When I search the employee list by that employee id
    Then the results should list that employee

  Scenario: Search for an employee id that does not exist
    When I search the employee list by employee id "ZZ-000000"
    Then I should see "No Records Found"
