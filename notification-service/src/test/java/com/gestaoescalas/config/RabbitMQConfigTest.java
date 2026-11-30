package com.gestaoescalas.config;

import com.gestaoescalas.notification.config.RabbitMQConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.test.util.ReflectionTestUtils;


import static org.junit.jupiter.api.Assertions.*;

public class RabbitMQConfigTest {

    private RabbitMQConfig rabbitMQConfig;

    @BeforeEach
    void setUp(){

        rabbitMQConfig = new RabbitMQConfig();

        ReflectionTestUtils.setField(
                rabbitMQConfig,
                "shiftQueueName",
                "shift.events"
        );
    }

    @Test
    void shouldCreateDurableShiftQueue(){

        Queue queue = rabbitMQConfig.shiftQueue();

        assertNotNull(queue);
        assertEquals("shift.events", queue.getName());
        assertTrue(queue.isDurable());
        assertFalse(queue.isExclusive());
        assertFalse(queue.isAutoDelete());
    }

    @Test
    void shouldCreateDurableTopicExchange(){

        TopicExchange exchange = rabbitMQConfig.shiftExchange();

        assertNotNull(exchange);
        assertEquals("shift.exchange", exchange.getName());
        assertEquals("topic", exchange.getType());
        assertTrue(exchange.isDurable());
        assertFalse(exchange.isAutoDelete());
    }

    @Test
    void shouldCreateBindingBetweenQueueAndExchange() {

        // Arrange & Act
        Binding binding = rabbitMQConfig.shiftBinding();

        // Assert
        assertNotNull(binding);
        assertEquals("shift.events", binding.getDestination());
        assertEquals(Binding.DestinationType.QUEUE,
                binding.getDestinationType());
        assertEquals("shift.exchange", binding.getExchange());
        assertEquals("shift.#", binding.getRoutingKey());
    }

    @Test
    void shouldCreateJacksonJsonMessageConverter() {

        // Arrange & Act
        MessageConverter converter =
                rabbitMQConfig.jacksonJsonMessageConverter();

        // Assert
        assertNotNull(converter);
        assertInstanceOf(
                JacksonJsonMessageConverter.class,
                converter
        );
    }

}
