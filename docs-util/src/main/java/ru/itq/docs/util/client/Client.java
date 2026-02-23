package ru.itq.docs.util.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import ru.itq.docs.util.dto.DocumentCreateRequest;
import ru.itq.docs.util.dto.DocumentDto;

@FeignClient(name = "document", path = "/document", url = "${util.http.backend-url}")
public interface Client {

    @PostMapping
    DocumentDto createDocument(@RequestBody DocumentCreateRequest request,
                               @RequestHeader("X-Username") String username);

}


