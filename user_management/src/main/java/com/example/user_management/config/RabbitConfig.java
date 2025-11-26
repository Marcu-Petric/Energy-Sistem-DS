package com.example.user_management.config;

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

    @Value("${app.queue.synchronization.user-management.name}")
    private String queueName;

    @Value("${app.queue.synchronization.user-management.routing-key}")
    private String routingKey;

    @Bean
    public TopicExchange synchronizationExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue userManagementQueue() {
        return new Queue(queueName, true);
    }

    @Bean
    public Binding userManagementBinding() {
        return BindingBuilder
                .bind(userManagementQueue())
                .to(synchronizationExchange())
                .with(routingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}

