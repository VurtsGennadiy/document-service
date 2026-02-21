package ru.itq.docs.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.itq.docs.backend.entity.RegistryEntry;
import ru.itq.docs.backend.repository.RegistryRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApprovalRegistryServiceImpl implements ApprovalRegistryService {
    private final RegistryRepository repository;

    /**
     * Вставка одного документа в реестр утвержденных документов.
     * Метод должен вызываться только в рамках существующей транзакции из DocumentService
     * @param documentsId идентификатор документа.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    @Override
    public void insert(Long documentsId) {
        log.debug("Запрос на сохранение документа id = {} в реестр утверждений", documentsId);
        repository.save(new RegistryEntry(documentsId));
        log.info("В реестр утверждений сохранен документ id = {}", documentsId);
    }
}
