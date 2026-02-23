package ru.itq.docs.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.itq.docs.backend.dto.RegistryEntryDto;
import ru.itq.docs.backend.entity.RegistryEntry;
import ru.itq.docs.backend.repository.RegistryRepository;
import ru.itq.docs.backend.util.mapper.RegistryMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApprovalRegistryServiceImpl implements ApprovalRegistryService {
    private final RegistryRepository repository;
    private final RegistryMapper mapper;

    /**
     * Вставка одного документа в реестр утвержденных документов.
     * Метод должен вызываться только в рамках существующей транзакции из DocumentService
     * @param documentsId идентификатор документа.
     */
    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void save(Long documentsId) {
        log.debug("Запрос на сохранение документа id = {} в реестр утверждений", documentsId);
        repository.saveAndFlush(new RegistryEntry(documentsId));
        log.info("Документ id = {} сохранён в реестр утверждений", documentsId);
    }

    /**
     * Получить из реестра все записи утверждения для документа по его идентификатору.
     * И убедиться что их не более 1.
     */
    @Override
    @Transactional(readOnly = true)
    public List<RegistryEntryDto> findAllByDocumentId(Long documentId) {
        List<RegistryEntry> entries = repository.findAllByDocumentId(documentId);
        return mapper.toDto(entries);
    }

    /**
     * Удаление документов из реестра по списку идентификаторов.
     * Используется для очищения после теста конкурентного утверждения.
     */
    @Override
    @Transactional
    public void deleteAllByDocumentsIds(List<Long> documentsIds) {
        log.debug("Удаление записей из реестра утверждений. Идентификаторы документов: {}", documentsIds);
        int count = repository.deleteAllByDocumentIdIn(documentsIds);
        log.info("Удалены записи из реестра утверждений в количестве: {}", count);
    }
}
