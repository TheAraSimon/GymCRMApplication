Feature: Workload event listener

  Scenario: ADD event creates new trainer summary
    When workload listener receives ADD event for trainer "Ara.Simon" on "2025-03-05" with duration 60
    Then trainer summary for "Ara.Simon" should have 60 minutes in year 2025 month 3

  Scenario: ADD event increments existing month duration
    Given trainer summary exists for username "Ara.Simon"
    When workload listener receives ADD event for trainer "Ara.Simon" on "2025-03-05" with duration 30
    Then trainer summary for "Ara.Simon" should have 150 minutes in year 2025 month 3

  Scenario: DELETE event decreases duration
    Given trainer summary exists for username "Ara.Simon"
    When workload listener receives DELETE event for trainer "Ara.Simon" on "2025-03-05" with duration 20
    Then trainer summary for "Ara.Simon" should have 100 minutes in year 2025 month 3

  Scenario: DELETE event does not go below zero
    Given trainer summary exists for username "Ara.Simon"
    When workload listener receives DELETE event for trainer "Ara.Simon" on "2025-03-05" with duration 999
    Then trainer summary for "Ara.Simon" should have 0 minutes in year 2025 month 3

  Scenario: Invalid event fails validation
    When workload listener receives invalid event without trainer username
    Then listener processing should fail with IllegalArgumentException