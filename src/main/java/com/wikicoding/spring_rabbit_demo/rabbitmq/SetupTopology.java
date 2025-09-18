package com.wikicoding.spring_rabbit_demo.rabbitmq;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class SetupTopology {
    @Value("${spring.rabbitmq.template.default-receive-queue}")
    private String queue;
    @Value("${spring.rabbitmq.template.default-receive-queue.dlq}")
    private String dlqQueue;
    @Value("${spring.rabbitmq.template.default-receive-queue.durable}")
    private boolean isQueueDurable;
    @Value("${spring.rabbitmq.template.default-receive-queue.dlq.durable}")
    private boolean isDlqQueueDurable;
    @Value("${spring.rabbitmq.template.exchange}")
    private String exchange;
    @Value("${spring.rabbitmq.template.routing-key}")
    private String routingKey;
    @Value("${spring.rabbitmq.template.exchange.dlq}")
    private String exchangeDlq;
    @Value("${spring.rabbitmq.template.exchange.dlq.header}")
    private String exchangeHeaderDlq;
    @Value("${spring.rabbitmq.template.routing-key.dlq.header}")
    private String routingKeyDlqHeader;
    @Value("${spring.rabbitmq.template.routing-key.dlq}")
    private String routingKeyDlq;

    @Bean
    public Queue queue() {
        Map<String, Object> args = new HashMap<>();
        args.put(exchangeHeaderDlq, exchangeDlq);
        args.put(routingKeyDlqHeader, routingKeyDlq);
        return new Queue(queue, isQueueDurable, false, false, args);
    }

    @Bean
    public Queue deadLetterQueue() {
        return new Queue(dlqQueue, isDlqQueueDurable);
    }

    @Bean
    public Binding binding(Queue queue, DirectExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(routingKey);
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(routingKeyDlq);
    }

    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(exchange);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(exchangeDlq);
    }
}
