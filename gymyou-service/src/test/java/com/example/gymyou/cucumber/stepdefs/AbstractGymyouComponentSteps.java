package com.example.gymyou.cucumber.stepdefs;

import com.example.gymyou.cucumber.context.ScenarioContext;
import io.cucumber.datatable.DataTable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public abstract class AbstractGymyouComponentSteps {

    @LocalServerPort
    protected int port;

    @Autowired
    protected TestRestTemplate restTemplate;

    @Autowired
    protected ScenarioContext scenarioContext;

    protected void sendGet(String path) {
        HttpEntity<Void> entity = new HttpEntity<>(scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                buildUrl(path),
                HttpMethod.GET,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    protected void sendDelete(String path) {
        HttpEntity<Void> entity = new HttpEntity<>(scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                buildUrl(path),
                HttpMethod.DELETE,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    protected void sendPost(String path, String body) {
        HttpEntity<String> entity = new HttpEntity<>(body, getOrCreateJsonHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                buildUrl(path),
                HttpMethod.POST,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    protected void sendPut(String path, String body) {
        HttpEntity<String> entity = new HttpEntity<>(body, getOrCreateJsonHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                buildUrl(path),
                HttpMethod.PUT,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    protected void sendPatch(String path, String body) {
        HttpEntity<String> entity = new HttpEntity<>(body, getOrCreateJsonHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                buildUrl(path),
                HttpMethod.PATCH,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    protected HttpHeaders getOrCreateJsonHeaders() {
        HttpHeaders headers = scenarioContext.getHeaders();
        if (headers == null) {
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            scenarioContext.setHeaders(headers);
        } else if (headers.getContentType() == null) {
            headers.setContentType(MediaType.APPLICATION_JSON);
        }
        return headers;
    }

    protected String getResponseBody() {
        return scenarioContext.getResponse() == null ? null : scenarioContext.getResponse().getBody();
    }

    protected String buildUrl(String path) {
        return "http://localhost:" + port + path;
    }

    protected List<String> normalizeSingleColumnTable(DataTable dataTable) {
        List<List<String>> rows = dataTable.cells();
        List<String> result = new ArrayList<>();

        for (List<String> row : rows) {
            if (row.isEmpty()) {
                result.add("");
            } else {
                result.add(row.getFirst() == null ? "" : row.getFirst().trim());
            }
        }

        return result;
    }
}