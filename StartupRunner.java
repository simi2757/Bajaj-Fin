package org.apache.maven.archetypes.maven_archetype_quickstart;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.HashMap;
import java.util.Map;

@Component
public class StartupRunner implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        RestTemplate restTemplate = new RestTemplate();

        // Step 1: Call generateWebhook API
        String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "John Doe");
        requestBody.put("regNo", "REG12347");
        requestBody.put("email", "john@example.com");

        ResponseEntity<Map> response = restTemplate.postForEntity(generateWebhookUrl, requestBody, Map.class);

        String webhookUrl = (String) response.getBody().get("webhook");
        String accessToken = (String) response.getBody().get("accessToken");

        // 🔹 Here you put your SQL query
        String finalQuery = "SELECT \n"
        		+ "    e1.EMP_ID,\n"
        		+ "    e1.FIRST_NAME,\n"
        		+ "    e1.LAST_NAME,\n"
        		+ "    d.DEPARTMENT_NAME,\n"
        		+ "    COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT\n"
        		+ "FROM EMPLOYEE e1\n"
        		+ "JOIN DEPARTMENT d \n"
        		+ "    ON e1.DEPARTMENT = d.DEPARTMENT_ID\n"
        		+ "LEFT JOIN EMPLOYEE e2\n"
        		+ "    ON e1.DEPARTMENT = e2.DEPARTMENT\n"
        		+ "   AND e2.DOB > e1.DOB   -- younger means later DOB\n"
        		+ "GROUP BY \n"
        		+ "    e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME\n"
        		+ "ORDER BY \n"
        		+ "    e1.EMP_ID DESC;"; 

        // Step 2: Submit the SQL query
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        Map<String, String> finalBody = new HashMap<>();
        finalBody.put("finalQuery", finalQuery);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(finalBody, headers);
        restTemplate.postForEntity(webhookUrl, entity, String.class);

        System.out.println("✅ SQL query submitted successfully!");
    }
}


