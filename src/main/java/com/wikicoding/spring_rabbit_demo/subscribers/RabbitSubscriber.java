package com.wikicoding.spring_rabbit_demo.subscribers;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@Slf4j
public class RabbitSubscriber {
    @RabbitListener(queues = "${spring.rabbitmq.template.default-receive-queue}",
    ackMode = "${spring.rabbitmq.listener.direct.acknowledge-mode}")
    public void receiveMessage(Message message, Channel channel) throws IOException {
        String payload = new String(message.getBody());

        log.info("Received Message: {}", payload);

        try {
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
//            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true); // b: multiple; b1: requeue
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }
}
