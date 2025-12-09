package com.example.provisioning.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "user_request_log")
@Getter
@Setter
@NoArgsConstructor
public class UserRequestLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sessionId;

    @Column(nullable = false)
    private String requestType;

    @Column(nullable = false, columnDefinition = "text")
    private String requestPayload;

    @Column(nullable = false)
    private Instant createdAt;

    @JdbcTypeCode(SqlTypes.VECTOR)
    @Column(columnDefinition = "vector(1536)")
    private float[] embedding;

    @Builder
    public UserRequestLog(Long id, String sessionId, String requestType, String requestPayload, Instant createdAt, float[] embedding) {
        this.id = id;
        this.sessionId = sessionId;
        this.requestType = requestType;
        this.requestPayload = requestPayload;
        this.createdAt = createdAt;
        this.embedding = embedding;
    }
}
