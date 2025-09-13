package com.cobrojuridico.auth.infrastructure.persistence;

import com.cobrojuridico.auth.domain.entities.OtpSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpSessionJpaRepository extends JpaRepository<OtpSession, String> {
    Optional<OtpSession> findByCorreoElectronico(String correoElectronico);
}