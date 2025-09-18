package com.wikicoding.spring_rabbit_demo.messages;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class RabbitMsg {
    private final String messageId = UUID.randomUUID().toString();
    private final String content;
}
