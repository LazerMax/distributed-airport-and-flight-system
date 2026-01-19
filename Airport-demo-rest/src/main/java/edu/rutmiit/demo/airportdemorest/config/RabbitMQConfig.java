package edu.rutmiit.demo.airportdemorest.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import edu.rutmiit.demo.flightapicontract.event.*;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMQConfig {
    public static final String EXCHANGE_NAME = "airports-exchange";
    public static final String ROUTING_KEY_AIRPORT_CREATED = "airport.created";
    public static final String ROUTING_KEY_AIRPORT_UPDATED = "airport.updated";
    public static final String ROUTING_KEY_AIRPORT_DELETED = "airport.deleted";
    public static final String ROUTING_KEY_FLIGHT_CREATED = "flight.created";
    public static final String ROUTING_KEY_FLIGHT_UPDATED = "flight.updated";
    public static final String ROUTING_KEY_FLIGHT_DELETED = "flight.deleted";
    public static final String BROADCAST_EXCHANGE = "airport-fanout";
    public static final String FLIGHT_ANALYTICS_EXCHANGE = "flight-analytics-fanout";

    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        converter.setClassMapper(classMapper());
        return converter;
    }

    @Bean
    public DefaultClassMapper classMapper() {
        DefaultClassMapper classMapper = new DefaultClassMapper();
        Map<String, Class<?>> idClassMapping = new HashMap<>();

        idClassMapping.put(
                "edu.rutmiit.demo.flightapicontract.event.AirportCreatedEvent",
                AirportCreatedEvent.class
        );
        idClassMapping.put(
                "edu.rutmiit.demo.flightapicontract.event.AirportUpdatedEvent",
                AirportUpdatedEvent.class
        );
        idClassMapping.put(
                "edu.rutmiit.demo.flightapicontract.event.AirportDeletedEvent",
                AirportDeletedEvent.class
        );
        idClassMapping.put(
                "edu.rutmiit.demo.flightapicontract.event.FlightCreatedEvent",
                FlightCreatedEvent.class
        );
        idClassMapping.put(
                "edu.rutmiit.demo.flightapicontract.event.FlightUpdatedEvent",
                FlightUpdatedEvent.class
        );
        idClassMapping.put(
                "edu.rutmiit.demo.flightapicontract.event.FlightDeletedEvent",
                FlightDeletedEvent.class
        );

        classMapper.setIdClassMapping(idClassMapping);
        classMapper.setTrustedPackages(
                "edu.rutmiit.demo.flightapicontract.event.*",
                "edu.rutmiit.demo.flightapicontract.dto.*"
        );

        return classMapper;
    }

    @Bean
    public TopicExchange airportsExchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public FanoutExchange broadcastExchange() {
        return new FanoutExchange(BROADCAST_EXCHANGE, true, false);
    }

    @Bean
    public FanoutExchange flightAnalyticsExchange() {
        return new FanoutExchange(FLIGHT_ANALYTICS_EXCHANGE, true, false);
    }
}