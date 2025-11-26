package com.example.authorization_service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${app.exchange.synchronization.name}")
    private String exchangeName;

    @Value("${app.queue.synchronization.authorization-service.name}")
    private String queueName;

    @Value("${app.queue.synchronization.authorization-service.routing-key}")
    private String routingKey;

    @Value("${app.queue.synchronization.authorization-service.delete.name}")
    private String deleteQueueName;

    @Value("${app.queue.synchronization.authorization-service.delete.routing-key}")
    private String deleteRoutingKey;

    @Bean
    public TopicExchange synchronizationExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue authorizationServiceQueue() {
        return new Queue(queueName, true);
    }

    @Bean
    public Queue authorizationServiceDeleteQueue() {
        return new Queue(deleteQueueName, true);
    }

    @Bean
    public Binding authorizationServiceBinding() {
        return BindingBuilder
                .bind(authorizationServiceQueue())
                .to(synchronizationExchange())
                .with(routingKey);
    }

    @Bean
    public Binding authorizationServiceDeleteBinding() {
        return BindingBuilder
                .bind(authorizationServiceDeleteQueue())
                .to(synchronizationExchange())
                .with(deleteRoutingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}

