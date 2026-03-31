Feature: Workload event listener component

  Scenario: ADD event is delegated to service
    When workload listener handles ADD event for trainer "Ara.Simon" on "2025-03-05" with duration 60
    Then trainer summary service should receive ADD event for trainer "Ara.Simon" on "2025-03-05" with duration 60

  Scenario: DELETE event is delegated to service
    When workload listener handles DELETE event for trainer "Ara.Simon" on "2025-03-05" with duration 20
    Then trainer summary service should receive DELETE event for trainer "Ara.Simon" on "2025-03-05" with duration 20

  Scenario: Invalid event fails validation
    When workload listener handles invalid event without trainer username
    Then listener processing should fail with IllegalArgumentException