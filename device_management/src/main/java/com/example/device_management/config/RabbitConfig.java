package com.example.device_management.config;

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

    @Value("${app.queue.synchronization.device-management.name}")
    private String queueName;

    @Value("${app.queue.synchronization.device-management.routing-key}")
    private String routingKey;

    @Value("${app.queue.synchronization.device-management.delete.name}")
    private String deleteQueueName;

    @Value("${app.queue.synchronization.device-management.delete.routing-key}")
    private String deleteRoutingKey;

    @Bean
    public TopicExchange synchronizationExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue deviceManagementQueue() {
        return new Queue(queueName, true);
    }

    @Bean
    public Queue deviceManagementDeleteQueue() {
        return new Queue(deleteQueueName, true);
    }

    @Bean
    public Binding deviceManagementBinding() {
        return BindingBuilder
                .bind(deviceManagementQueue())
                .to(synchronizationExchange())
                .with(routingKey);
    }

    @Bean
    public Binding deviceManagementDeleteBinding() {
        return BindingBuilder
                .bind(deviceManagementDeleteQueue())
                .to(synchronizationExchange())
                .with(deleteRoutingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}

