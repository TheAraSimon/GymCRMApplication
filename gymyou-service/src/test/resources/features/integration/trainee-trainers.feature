Feature: Trainee trainers management

  Scenario: Get not assigned trainers successfully
    Given a trainee exists with username "George.Simon"
    And active trainers exist and are not assigned to trainee "George.Simon"
    And an authenticated user "George.Simon"
    When the client requests not assigned trainers for trainee "George.Simon"
    Then the response status should be 200
    And the response should contain not assigned trainers

  Scenario: Get not assigned trainers without authentication
    Given a trainee exists with username "George.Simon"
    And no authentication token
    When the client requests not assigned trainers for trainee "George.Simon"
    Then the response status should be 401

  Scenario: Update trainee trainers successfully
    Given a trainee exists with username "George.Simon"
    And trainers exist with usernames
      | Ara.Simon |
      | John.Doe  |
    And an authenticated user "George.Simon"
    When the client updates trainers for trainee "George.Simon" with usernames
      | Ara.Simon |
      | John.Doe  |
    Then the response status should be 200
    And the response should contain assigned trainers
      | Ara.Simon |
      | John.Doe  |
    And trainee "George.Simon" should have assigned trainers in the database
      | Ara.Simon |
      | John.Doe  |

  Scenario: Clear trainee trainers successfully
    Given a trainee exists with username "George.Simon"
    And trainee "George.Simon" has assigned trainers
      | Ara.Simon |
    And an authenticated user "George.Simon"
    When the client updates trainers for trainee "George.Simon" with usernames
      |           |
    Then the response status should be 200
    And the response should contain no assigned trainers
    And trainee "George.Simon" should have no assigned trainers in the database

  Scenario: Update trainee trainers when trainee does not exist
    Given trainers exist with usernames
      | Ara.Simon |
    And an authenticated user "Ara.Simon"
    When the client updates trainers for trainee "Unknown.User" with usernames
      | Ara.Simon |
    Then the response status should be 404

  Scenario: Update trainee trainers when one trainer does not exist
    Given a trainee exists with username "George.Simon"
    And an authenticated user "George.Simon"
    When the client updates trainers for trainee "George.Simon" with usernames
      | Missing.Trainer |
    Then the response status should be 404