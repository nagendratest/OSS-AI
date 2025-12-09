package com.example.provisioning.service.impl;

import com.example.provisioning.domain.ServiceOrder;
import com.example.provisioning.service.NlpOrderInterpreter;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Component;

@Component
public class OpenAiNlpOrderInterpreter implements NlpOrderInterpreter {

    private static final Logger log = LoggerFactory.getLogger(OpenAiNlpOrderInterpreter.class);
    private static final String SYSTEM_PROMPT = """
        You are a telecom service order interpreter. Given a user description, produce strictly valid JSON for a TMF641-like ServiceOrder with fields: id, externalId, orderDate (ISO-8601), state, customer {id,name}, orderItem array of {id, action, service {id, serviceType, serviceCharacteristic [{name,valueType,value}]}}.
        Respond with JSON only.
        """;

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public OpenAiNlpOrderInterpreter(ChatClient chatClient, ObjectMapper objectMapper) {
        this.chatClient = chatClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public ServiceOrder interpret(String naturalLanguageOrder) {
        log.info("Interpreting natural language order");
        PromptTemplate template = new PromptTemplate("""
            System: {system}
            User request: {input}
            """);
        String userPrompt = template.render(Map.of("system", SYSTEM_PROMPT, "input", naturalLanguageOrder));

        String response = chatClient.prompt()
            .system(SYSTEM_PROMPT)
            .user(userPrompt)
            .call()
            .content();
        try {
            String cleaned = stripMarkdownFence(response);
            return objectMapper.readValue(cleaned, ServiceOrder.class);
        } catch (Exception e) {
            log.error("Failed to parse OpenAI response: {}", response, e);
            throw new IllegalArgumentException("Unable to parse interpreted order", e);
        }
    }

    private String stripMarkdownFence(String content) {
        if (content == null) {
            return "";
        }
        String trimmed = content.trim();
        if (trimmed.startsWith("```")) {
            // Remove leading ``` (optionally with language) and trailing ```
            trimmed = trimmed.replaceFirst("^```[a-zA-Z0-9]*\\s*", "");
            trimmed = trimmed.replaceFirst("\\s*```$", "");
        }
        return trimmed.trim();
    }
}
