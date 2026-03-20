Feature: Authentication and password management

  Scenario: User logs in successfully
    Given a user exists with username "Ara.Simon" and password "oldPass123"
    When the client sends a valid login request with username "Ara.Simon" and password "oldPass123"
    Then the response status should be 200
    And the response should contain authorization header

  Scenario: User login fails with wrong password
    Given a user exists with username "Ara.Simon" and password "oldPass123"
    When the client sends a valid login request with username "Ara.Simon" and password "wrongPass"
    Then the response status should be 401

  Scenario: Inactive user cannot log in
    Given an inactive user exists with username "Ara.Simon" and password "oldPass123"
    When the client sends a valid login request with username "Ara.Simon" and password "oldPass123"
    Then the response status should be 401

  Scenario: Authenticated user changes password successfully
    Given a user exists with username "Ara.Simon" and password "oldPass123"
    And an authenticated user "Ara.Simon" with password "oldPass123"
    When the client sends a valid change password request for username "Ara.Simon" with old password "oldPass123" and new password "newPass123"
    Then the response status should be 200
    And the user's password is updated in the database for username "Ara.Simon"
    When the client sends a valid login request with username "Ara.Simon" and password "newPass123"
    Then the response status should be 200
    And the response should contain authorization header
    When the client sends a valid login request with username "Ara.Simon" and password "oldPass123"
    Then the response status should be 401

  Scenario: Authenticated user changes password with wrong old password
    Given an authenticated user "Ara.Simon"
    And a user exists with username "Ara.Simon" and password "oldPass123"
    When the client sends a valid change password request for username "Ara.Simon" with old password "wrongPass" and new password "newPass123"
    Then the response status should be 401

  Scenario: Unauthenticated user tries to change password
    Given no authentication token
    When the client sends a valid change password request for username "Ara.Simon" with old password "oldPass123" and new password "newPass123"
    Then the response status should be 401