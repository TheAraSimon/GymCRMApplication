Feature: Training deletion

  Scenario: Authenticated user deletes training successfully
    Given a training exists
    And an authenticated user "Ara.Simon"
    When the client deletes the existing training
    Then the response status should be 200
    And the training should not exist in the database
    And a delete workload event should be published

  Scenario: Authenticated user deletes non existing training
    Given an authenticated user "Ara.Simon"
    When the client deletes training with id 999999
    Then the response status should be 404
    And no workload event should be published

  Scenario: Unauthenticated user tries to delete training
    Given a training exists
    And no authentication token
    When the client deletes the existing training
    Then the response status should be 401