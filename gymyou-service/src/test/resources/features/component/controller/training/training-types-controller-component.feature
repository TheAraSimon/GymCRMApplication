Feature: Training summary controller component

  Scenario: Authenticated user gets trainer monthly summary successfully
    Given an authenticated user "Ara.Simon"
    And trainer workload service returns summary for trainer "Ara.Simon"
    When the client requests training summary for trainer "Ara.Simon"
    Then the response status should be 200
    And the response should contain monthly workload summary for trainer "Ara.Simon"

  Scenario: Unauthenticated user tries to get trainer monthly summary
    Given no authentication token
    When the client requests training summary for trainer "Ara.Simon"
    Then the response status should be 401

  Scenario: Trainer workload service returns error
    Given an authenticated user "Ara.Simon"
    And trainer workload service is unavailable for trainer "Ara.Simon"
    When the client requests training summary for trainer "Ara.Simon"
    Then the response status should be 500