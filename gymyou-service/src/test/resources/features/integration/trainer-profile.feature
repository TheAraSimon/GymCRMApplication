Feature: Trainer profile management

  Scenario: Get trainer profile successfully
    Given a trainer exists with username "Ara.Simon"
    And an authenticated user "Ara.Simon"
    When the client requests trainer profile for username "Ara.Simon"
    Then the response status should be 200
    And the response should contain trainer profile data

  Scenario: Get trainer profile without authentication
    Given a trainer exists with username "Ara.Simon"
    And no authentication token
    When the client requests trainer profile for username "Ara.Simon"
    Then the response status should be 401

  Scenario: Get trainer profile when trainer does not exist
    Given an authenticated user "Ara.Simon"
    When the client requests trainer profile for username "Unknown.User"
    Then the response status should be 404

  Scenario: Update trainer profile successfully
    Given a trainer exists with username "Ara.Simon"
    And an authenticated user "Ara.Simon"
    When the client sends a valid trainer update request for username "Ara.Simon"
    Then the response status should be 200
    And the response should contain updated trainer data for username "Ara.Simon"
    And the trainer "Ara.Simon" should be updated in the database

  Scenario: Update trainer profile with invalid request
    Given a trainer exists with username "Ara.Simon"
    And an authenticated user "Ara.Simon"
    When the client sends an invalid trainer update request for username "Ara.Simon"
    Then the response status should be 400

  Scenario: Update trainer profile when trainer does not exist
    Given an authenticated user "Ara.Simon"
    When the client sends a valid trainer update request for username "Unknown.User"
    Then the response status should be 404

  Scenario: Activate inactive trainer successfully by admin
    Given an inactive trainer exists with username "Ara.Simon"
    And an authenticated user "George.Simon"
    When the client sends activation request with active "true" for trainer "Ara.Simon"
    Then the response status should be 200
    And trainer "Ara.Simon" should be active in the database

  Scenario: Deactivate active trainer successfully
    Given an active trainer exists with username "Ara.Simon"
    And an authenticated user "Ara.Simon"
    When the client sends activation request with active "false" for trainer "Ara.Simon"
    Then the response status should be 200
    And trainer "Ara.Simon" should be inactive in the database

  Scenario: Activate already active trainer
    Given an active trainer exists with username "Ara.Simon"
    And an authenticated user "Ara.Simon"
    When the client sends activation request with active "true" for trainer "Ara.Simon"
    Then the response status should be 400

  Scenario: Deactivate already inactive trainer by admin
    Given an inactive trainer exists with username "Ara.Simon"
    And an authenticated user "George.Simon"
    When the client sends activation request with active "false" for trainer "Ara.Simon"
    Then the response status should be 400