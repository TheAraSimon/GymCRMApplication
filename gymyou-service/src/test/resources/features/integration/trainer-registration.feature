Feature: Trainer registration

  Scenario: Register trainer successfully
    When the client sends a valid trainer registration request
    Then the response status should be 200
    And the trainer registration response should contain username and password
    And the registered trainer should exist in the database

  Scenario: Register trainer with invalid request
    When the client sends an invalid trainer registration request
    Then the response status should be 400

  Scenario: Register trainer with duplicate first and last name
    Given a trainer exists with first name "Ara" and last name "Simon"
    When the client sends a valid trainer registration request for first name "Ara" and last name "Simon"
    Then the response status should be 200
    And the trainer registration response should contain generated unique username
    And the registered trainer should exist in the database