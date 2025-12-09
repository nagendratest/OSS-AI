package com.example.provisioning.service;

import com.example.provisioning.domain.UserRequestLog;
import com.example.provisioning.repository.UserRequestLogRepository;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

@Service
public class UserRequestLoggingService {

    private static final Logger log = LoggerFactory.getLogger(UserRequestLoggingService.class);

    private final UserRequestLogRepository repository;
    private final EmbeddingModel embeddingModel;

    public UserRequestLoggingService(UserRequestLogRepository repository, EmbeddingModel embeddingModel) {
        this.repository = repository;
        this.embeddingModel = embeddingModel;
    }

    public void logRequest(String sessionId, String requestType, String payload) {
        float[] embedding = embeddingModel.embed(payload);
        UserRequestLog entity = new UserRequestLog(
            null,
            sessionId,
            requestType,
            payload,
            Instant.now(),
            embedding
        );
        repository.save(entity);
        log.info("Stored user request for session {}", sessionId);
    }

    public List<UserRequestLog> findBySession(String sessionId) {
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }
}
