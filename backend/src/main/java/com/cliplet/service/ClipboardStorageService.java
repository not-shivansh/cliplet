package com.cliplet.service;

import com.cliplet.entity.Clipboard;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ClipboardStorageService {

    Optional<Clipboard> findActiveByCode(String code, LocalDateTime now);

    boolean existsActiveByCode(String code, LocalDateTime now);

    Clipboard save(Clipboard clipboard);

    List<Clipboard> findExpired(LocalDateTime now);

    List<Clipboard> findSoftDeleted();

    void delete(Clipboard clipboard);

    void deleteAll(List<Clipboard> clipboards);
}
