Feature: Trainee registration

  Scenario: Register trainee successfully
    When the client sends a valid trainee registration request
    Then the response status should be 200
    And the trainee registration response should contain username and password
    And the registered trainee should exist in the database

  Scenario: Register trainee with invalid request
    When the client sends an invalid trainee registration request
    Then the response status should be 400

  Scenario: Register trainee with duplicate first and last name
    Given a trainee exists with first name "George" and last name "Simon"
    When the client sends a valid trainee registration request for first name "George" and last name "Simon"
    Then the response status should be 200
    And the trainee registration response should contain generated unique username
    And the registered trainee should exist in the database