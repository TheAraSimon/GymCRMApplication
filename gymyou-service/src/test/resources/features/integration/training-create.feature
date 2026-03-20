Feature: Training creation

  Scenario: Authenticated user creates training successfully
    Given trainer and trainee exist
    And an authenticated user "Ara.Simon"
    When the client sends a valid create training request
    Then the response status should be 200
    And the training should be created in the database
    And a workload event should be published

  Scenario: Authenticated user sends invalid create training request
    Given trainer and trainee exist
    And an authenticated user "Ara.Simon"
    When the client sends an invalid create training request
    Then the response status should be 400
    And no workload event should be published

  Scenario: Unauthenticated user tries to create training
    Given trainer and trainee exist
    And no authentication token
    When the client sends a valid create training request
    Then the response status should be 401

  Scenario: Create training when trainee does not exist
    Given a trainer exists with username "Ara.Simon"
    And an authenticated user "Ara.Simon"
    When the client sends a create training request for missing trainee
    Then the response status should be 404

  Scenario: Create training when trainer does not exist
    Given a trainee exists with username "George.Simon"
    And an authenticated user "Ara.Simon"
    When the client sends a create training request for missing trainer
    Then the response status should be 404