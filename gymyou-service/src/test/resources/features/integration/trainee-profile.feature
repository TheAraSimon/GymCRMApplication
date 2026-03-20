Feature: Trainee profile management

  Scenario: Get trainee profile successfully
    Given a trainee exists with username "George.Simon"
    And an authenticated user "George.Simon"
    When the client requests trainee profile for username "George.Simon"
    Then the response status should be 200
    And the response should contain trainee profile data

  Scenario: Get trainee profile without authentication
    Given a trainee exists with username "George.Simon"
    And no authentication token
    When the client requests trainee profile for username "George.Simon"
    Then the response status should be 401

  Scenario: Get trainee profile when trainee does not exist
    Given an authenticated user "Ara.Simon"
    When the client requests trainee profile for username "Unknown.User"
    Then the response status should be 404

  Scenario: Update trainee profile successfully
    Given a trainee exists with username "George.Simon"
    And an authenticated user "George.Simon"
    When the client sends a valid trainee update request for username "George.Simon"
    Then the response status should be 200
    And the response should contain updated trainee data for username "George.Simon"
    And the trainee "George.Simon" should be updated in the database

  Scenario: Update trainee profile with invalid request
    Given a trainee exists with username "George.Simon"
    And an authenticated user "George.Simon"
    When the client sends an invalid trainee update request for username "George.Simon"
    Then the response status should be 400

  Scenario: Update trainee profile when trainee does not exist
    Given an authenticated user "Ara.Simon"
    When the client sends a valid trainee update request for username "Unknown.User"
    Then the response status should be 404

  Scenario: Delete trainee profile successfully
    Given a trainee exists with username "George.Simon"
    And an authenticated user "George.Simon"
    When the client deletes trainee profile for username "George.Simon"
    Then the response status should be 200
    And trainee "George.Simon" should not exist in the database

  Scenario: Delete trainee profile when trainee does not exist
    Given an authenticated user "Ara.Simon"
    When the client deletes trainee profile for username "Unknown.User"
    Then the response status should be 404

  Scenario: Activate inactive trainee successfully by admin
    Given an inactive trainee exists with username "George.Simon"
    And an authenticated user "Ara.Simon"
    When the client sends activation request with active "true" for trainee "George.Simon"
    Then the response status should be 200
    And trainee "George.Simon" should be active in the database

  Scenario: Deactivate active trainee successfully
    Given an active trainee exists with username "George.Simon"
    And an authenticated user "George.Simon"
    When the client sends activation request with active "false" for trainee "George.Simon"
    Then the response status should be 200
    And trainee "George.Simon" should be inactive in the database

  Scenario: Activate already active trainee
    Given an active trainee exists with username "George.Simon"
    And an authenticated user "George.Simon"
    When the client sends activation request with active "true" for trainee "George.Simon"
    Then the response status should be 400

  Scenario: Deactivate already inactive trainee by admin
    Given an inactive trainee exists with username "George.Simon"
    And an authenticated user "Ara.Simon"
    When the client sends activation request with active "false" for trainee "George.Simon"
    Then the response status should be 400