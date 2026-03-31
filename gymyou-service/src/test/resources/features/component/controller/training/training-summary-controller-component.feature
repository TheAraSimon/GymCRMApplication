Feature: Training types controller component

  Scenario: Authenticated user gets training types successfully
    Given an authenticated user "Ara.Simon"
    When the client requests training types
    Then the response status should be 200
    And the response should contain available training types

  Scenario: Unauthenticated user tries to get training types
    Given no authentication token
    When the client requests training types
    Then the response status should be 401