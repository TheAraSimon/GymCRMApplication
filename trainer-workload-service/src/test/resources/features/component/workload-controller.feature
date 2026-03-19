Feature: Workload controller

  Scenario: Get trainer workload summary successfully
    Given trainer summary exists for username "Ara.Simon"
    When I request workload summary for "Ara.Simon" with valid API key
    Then the response status should be 200
    And the response should contain trainer username "Ara.Simon"

  Scenario: Get trainer workload summary returns 404
    When I request workload summary for "Unknown.User" with valid API key
    Then the response status should be 404

  Scenario: Get trainer workload summary without API key
    When I request workload summary for "Ara.Simon" without API key
    Then the response status should be 401

  Scenario: Get trainer workload summary with invalid API key
    When I request workload summary for "Ara.Simon" with invalid API key
    Then the response status should be 401