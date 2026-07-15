package com.cliplet.repository;

import com.cliplet.entity.Clipboard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClipboardRepository extends JpaRepository<Clipboard, Long> {

    Optional<Clipboard> findByCodeAndDeletedFalseAndExpiresAtAfter(String code, LocalDateTime now);

    boolean existsByCodeAndDeletedFalseAndExpiresAtAfter(String code, LocalDateTime now);

    List<Clipboard> findByDeletedFalseAndExpiresAtBefore(LocalDateTime now);

    List<Clipboard> findByDeletedTrue();
}
