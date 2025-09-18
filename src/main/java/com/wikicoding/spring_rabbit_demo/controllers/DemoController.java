package com.wikicoding.spring_rabbit_demo.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.wikicoding.spring_rabbit_demo.dtos.ContentRequest;
import com.wikicoding.spring_rabbit_demo.publishers.RabbitPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/demo")
@RequiredArgsConstructor
public class DemoController {
    private final RabbitPublisher rabbitPublisher;

    @PostMapping
    public ResponseEntity<String> publishMessage(@RequestBody ContentRequest content) throws JsonProcessingException {
        if (content.getContent().isEmpty()) return ResponseEntity.badRequest().build();

        rabbitPublisher.publishMessage(content.getContent());

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
