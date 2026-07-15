package com.cliplet.service;

import com.cliplet.entity.Clipboard;
import com.cliplet.repository.ClipboardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class JpaClipboardStorageService implements ClipboardStorageService {

    private final ClipboardRepository repository;

    public JpaClipboardStorageService(ClipboardRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Clipboard> findActiveByCode(String code, LocalDateTime now) {
        return repository.findByCodeAndDeletedFalseAndExpiresAtAfter(code, now);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsActiveByCode(String code, LocalDateTime now) {
        return repository.existsByCodeAndDeletedFalseAndExpiresAtAfter(code, now);
    }

    @Override
    public Clipboard save(Clipboard clipboard) {
        return repository.save(clipboard);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Clipboard> findExpired(LocalDateTime now) {
        return repository.findByDeletedFalseAndExpiresAtBefore(now);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Clipboard> findSoftDeleted() {
        return repository.findByDeletedTrue();
    }

    @Override
    public void delete(Clipboard clipboard) {
        repository.delete(clipboard);
    }

    @Override
    public void deleteAll(List<Clipboard> clipboards) {
        repository.deleteAll(clipboards);
    }
}
