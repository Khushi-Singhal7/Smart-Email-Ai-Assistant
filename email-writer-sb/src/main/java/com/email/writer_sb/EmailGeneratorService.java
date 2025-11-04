package com.email.writer_sb;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
public class EmailGeneratorService {

    @Autowired
    public EmailRequest emailRequest;

    @Value("${gemini.api.url}")
    private String gemini_api_url;
    @Value("${gemini.api.key}")
    private String gemini_api_key;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public EmailGeneratorService(WebClient.Builder webClient, ObjectMapper objectMapper) {

        this.webClient = webClient.build();
        this.objectMapper = new ObjectMapper();
    }

    public String getEmailReply(EmailRequest emailRequest) {
        String prompt = buildPrompt(emailRequest);

        // ✅ Correct payload
        Map<String, Object> request = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                )
        );

        try {
            String responseJson = webClient.post()
                    .uri("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + gemini_api_key)
                    .header("Content-Type", "application/json")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            System.out.println("Gemini Raw Response: " + responseJson); // 👀 Debug

            JsonNode root = objectMapper.readTree(responseJson);

            if (root.has("error")) {
                return "Gemini API Error: " + root.path("error").path("message").asText();
            }

            return root.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

        } catch (Exception e) {
            e.printStackTrace();
            return "Something went wrong while calling Gemini: " + e.getMessage();
        }
    }

    private String buildPrompt(EmailRequest emailRequest) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Generate a reply for the emailContent i have recieved.");
        if(emailRequest.getTone()!=null && !emailRequest.getTone().isEmpty()){
            prompt.append("Use a ").append(emailRequest.getTone()).append(" tone");
        }
        prompt.append("\nOrignal email: \n").append(emailRequest.getEmailContent());
        return prompt.toString();
    }
}
