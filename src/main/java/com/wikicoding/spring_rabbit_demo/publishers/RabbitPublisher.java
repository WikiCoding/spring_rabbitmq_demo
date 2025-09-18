package com.wikicoding.spring_rabbit_demo.publishers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import com.wikicoding.spring_rabbit_demo.messages.RabbitMsg;

@Service
@RequiredArgsConstructor
@Slf4j
public class RabbitPublisher {
    private final ObjectMapper objectMapper;
    private final RabbitTemplate rabbitTemplate;

    public void publishMessage(String content) throws JsonProcessingException {
        RabbitMsg message = new RabbitMsg(content);

        String msg = objectMapper.writeValueAsString(message);

        rabbitTemplate.convertAndSend(msg);

        log.info("Message published: {}", msg);
    }
}
