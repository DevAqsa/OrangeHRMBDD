@navigation
Feature: Main menu navigation
  As a logged-in admin
  I want the side menu to open each module
  So that I can move around the system

  Background:
    Given I am logged in as the admin user

  Scenario Outline: Open a module from the side menu
    When I open the "<module>" menu
    Then the page header should read "<header>"

    Examples:
      | module      | header      |
      | Admin       | Admin       |
      | PIM         | PIM         |
      | Leave       | Leave       |
      | Time        | Time        |
      | Recruitment | Recruitment |
      | Dashboard   | Dashboard   |
