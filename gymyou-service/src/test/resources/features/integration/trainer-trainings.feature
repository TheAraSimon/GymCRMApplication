Feature: Trainer trainings query

  Scenario: Get trainer trainings without filters
    Given trainer trainings exist for trainer "Ara.Simon"
    And an authenticated user "Ara.Simon"
    When the client requests trainings for trainer "Ara.Simon" without filters
    Then the response status should be 200
    And the response should contain trainer trainings list

  Scenario: Get trainer trainings filtered by date range
    Given trainer trainings exist for trainer "Ara.Simon"
    And an authenticated user "Ara.Simon"
    When the client requests trainings for trainer "Ara.Simon" from "2025-03-01" to "2025-03-31"
    Then the response status should be 200
    And the response should contain only trainer trainings in date range

  Scenario: Get trainer trainings filtered by trainee name
    Given trainer trainings exist for trainer "Ara.Simon"
    And an authenticated user "Ara.Simon"
    When the client requests trainings for trainer "Ara.Simon" with trainee name "George"
    Then the response status should be 200
    And the response should contain only trainings with trainee name "George"

  Scenario: Get trainer trainings with invalid date format
    Given an authenticated user "Ara.Simon"
    When the client requests trainings for trainer "Ara.Simon" with invalid from date
    Then the response status should be 400

  Scenario: Get trainer trainings when trainer does not exist
    Given an authenticated user "Ara.Simon"
    When the client requests trainings for trainer "Unknown.User" without filters
    Then the response status should be 200
    And the response should contain empty trainings list

  Scenario: Get trainer trainings returns empty list when no trainings exist
    Given a trainer exists with username "Ara.Simon"
    And an authenticated user "Ara.Simon"
    When the client requests trainings for trainer "Ara.Simon" without filters
    Then the response status should be 200
    And the response should contain empty trainings list for trainer

  Scenario: Get trainer trainings without authentication
    Given no authentication token
    When the client requests trainings for trainer "Ara.Simon" without filters
    Then the response status should be 401