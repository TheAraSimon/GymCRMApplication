Feature: Trainee trainings query

  Scenario: Get trainee trainings without filters
    Given trainee trainings exist for trainee "George.Simon"
    And an authenticated user "George.Simon"
    When the client requests trainings for trainee "George.Simon" without filters
    Then the response status should be 200
    And the response should contain trainee trainings list

  Scenario: Get trainee trainings filtered by date range
    Given trainee trainings exist for trainee "George.Simon"
    And an authenticated user "George.Simon"
    When the client requests trainings for trainee "George.Simon" from "2025-03-01" to "2025-03-31"
    Then the response status should be 200
    And the response should contain only trainee trainings in date range

  Scenario: Get trainee trainings filtered by trainer name
    Given trainee trainings exist for trainee "George.Simon"
    And an authenticated user "George.Simon"
    When the client requests trainings for trainee "George.Simon" with trainer name "Ara"
    Then the response status should be 200
    And the response should contain only trainings with trainer name "Ara"

  Scenario: Get trainee trainings filtered by training type
    Given trainee trainings exist for trainee "George.Simon"
    And an authenticated user "George.Simon"
    When the client requests trainings for trainee "George.Simon" with training type "FITNESS"
    Then the response status should be 200
    And the response should contain only trainings with training type "FITNESS"

  Scenario: Get trainee trainings with invalid date format
    Given an authenticated user "George.Simon"
    When the client requests trainings for trainee "George.Simon" with invalid from date
    Then the response status should be 400

  Scenario: Get trainee trainings with invalid training type
    Given an authenticated user "George.Simon"
    When the client requests trainings for trainee "George.Simon" with invalid training type
    Then the response status should be 400

  Scenario: Get trainee trainings without authentication
    Given no authentication token
    When the client requests trainings for trainee "George.Simon" without filters
    Then the response status should be 401

  Scenario: Get trainee trainings returns empty list when no trainings exist
    Given a trainee exists with username "George.Simon"
    And an authenticated user "George.Simon"
    When the client requests trainings for trainee "George.Simon" without filters
    Then the response status should be 200
    And the response should contain empty trainings list for trainee