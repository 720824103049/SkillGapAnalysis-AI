
package com.skillgap.skill_ai.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillgap.skill_ai.dto.CodeExecutionRequest;
import com.skillgap.skill_ai.dto.CodeExecutionResponse;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CodeExecutionService {

    private static final String PISTON_URL =
            "http://localhost:2000/api/v2/execute";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public CodeExecutionService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public CodeExecutionResponse executeCode(CodeExecutionRequest request) {

        try {
            // Prepare Piston request
            Map<String, Object> pistonRequest = new HashMap<>();

            pistonRequest.put("language", request.getLanguage());
            pistonRequest.put("version", request.getVersion());

            Map<String, String> file = new HashMap<>();
            file.put("name", "Main.java");
            file.put("content", request.getCode());

            pistonRequest.put("files", List.of(file));
            pistonRequest.put(
                    "stdin",
                    request.getStdin() == null ? "" : request.getStdin()
            );

            // Set HTTP headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity =
                    new HttpEntity<>(pistonRequest, headers);

            // Send request to Piston
            String response = restTemplate.postForObject(
                    PISTON_URL,
                    entity,
                    String.class
            );

            // Read Piston response
            JsonNode root = objectMapper.readTree(response);
            JsonNode run = root.path("run");

            return new CodeExecutionResponse(
                    run.path("stdout").asText(""),
                    run.path("stderr").asText(""),
                    run.has("code") && !run.get("code").isNull()
                            ? run.get("code").asInt()
                            : null,
                    run.has("cpu_time") && !run.get("cpu_time").isNull()
                            ? run.get("cpu_time").asLong()
                            : null,
                    run.has("memory") && !run.get("memory").isNull()
                            ? run.get("memory").asLong()
                            : null
            );

        } catch (RestClientException e) {
            throw new RuntimeException(
                    "Unable to connect to Piston code execution service."
            );

        } catch (Exception e) {
            throw new RuntimeException(
                    "Code execution failed: " + e.getMessage()
            );
        }
    }
}
