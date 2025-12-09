package com.example.provisioning.repository;

import com.example.provisioning.domain.UserRequestLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRequestLogRepository extends JpaRepository<UserRequestLog, Long> {

    List<UserRequestLog> findBySessionIdOrderByCreatedAtDesc(String sessionId);
}
