Feature: Trainer training summary service component

  Scenario: ADD event creates new trainer summary
    Given no trainer summary exists for "Ara.Simon"
    When service applies ADD event for trainer "Ara.Simon" on "2025-03-05" with duration 60
    Then repository should save summary for "Ara.Simon" with 60 minutes in year 2025 month 3

  Scenario: ADD event increments existing month duration
    Given existing trainer summary for "Ara.Simon" has 120 minutes in year 2025 month 3
    When service applies ADD event for trainer "Ara.Simon" on "2025-03-05" with duration 30
    Then repository should save summary for "Ara.Simon" with 150 minutes in year 2025 month 3

  Scenario: DELETE event decreases duration
    Given existing trainer summary for "Ara.Simon" has 120 minutes in year 2025 month 3
    When service applies DELETE event for trainer "Ara.Simon" on "2025-03-05" with duration 20
    Then repository should save summary for "Ara.Simon" with 100 minutes in year 2025 month 3

  Scenario: DELETE event does not go below zero
    Given existing trainer summary for "Ara.Simon" has 120 minutes in year 2025 month 3
    When service applies DELETE event for trainer "Ara.Simon" on "2025-03-05" with duration 999
    Then repository should save summary for "Ara.Simon" with 0 minutes in year 2025 month 3