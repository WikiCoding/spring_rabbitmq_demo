# Summary
Springboot RabbitMQ simple demo on running RabbitMQ, starting the exchanges, queues and bind queues to exchanges.

# Run the project
1. First open docker and run `docker-compose up -d`
2. Then you can navigate to http://localhost:15672/ and login with user admin and password admin
3. After you start the Spring Application, and you'll see the exchanges and queues getting created
4. Finally, you open the file in the root directory of the project named `Request.http` with a pre-filled HTTP POST request so you'll see the message send out and consumed

# Topology
```java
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
```

# Publisher
```java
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
```

# Subscriber
```java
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
```

# See more at:
1. Official Spring documentation https://spring.io/guides/gs/messaging-rabbitmq
2. Animation about exchanges https://jmcle.github.io/rabbitmq-visualizer/
3. Short diagram about how RabbitMQ works
![img.png](rabbitmq_diagram.png)