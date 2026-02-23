package ru.itq.docs.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import ru.itq.docs.util.client.Client;
import ru.itq.docs.util.dto.DocumentCreateRequest;
import ru.itq.docs.util.dto.DocumentDto;

@Service
@RequiredArgsConstructor
@Slf4j
public class UtilRunner implements CommandLineRunner {
    private final Client client;

    @Value("${util.document.target-generate}")
    private int documentTargetGenerate;

    @Value("${util.document.name}")
    private String documentName;

    @Value("${util.document.username}")
    private String username;

    @Override
    public void run(String... args) throws Exception {
        log.info("Запущен процесс генерации документов. " +
                        "Параметры: количество - {}, имя документа - \"{}\", имя пользователя - \"{}\"",
                documentTargetGenerate, documentName, username);

        for (int i = 1; i <= documentTargetGenerate; i++) {
            try {
                DocumentCreateRequest request = new DocumentCreateRequest();
                request.setName(documentName);

                DocumentDto dto = client.createDocument(request, username);
                log.info("Создан документ {} из {}: {}", i, documentTargetGenerate, dto);
            } catch (Exception e) {
                log.error("Ошибка создания документа {} из {}", i, documentTargetGenerate, e);
            }
        }
    }
}
