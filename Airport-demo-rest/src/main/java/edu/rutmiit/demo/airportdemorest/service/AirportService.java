package edu.rutmiit.demo.airportdemorest.service;

import edu.rutmiit.demo.airportdemorest.config.RabbitMQConfig;
import edu.rutmiit.demo.airportdemorest.storage.InMemoryStorage;
import edu.rutmiit.demo.flightapicontract.dto.AirportRequest;
import edu.rutmiit.demo.flightapicontract.dto.AirportResponse;
import edu.rutmiit.demo.flightapicontract.dto.PagedResponse;
import edu.rutmiit.demo.flightapicontract.event.AirportCreatedEvent;
import edu.rutmiit.demo.flightapicontract.event.AirportDeletedEvent;
import edu.rutmiit.demo.flightapicontract.event.AirportUpdatedEvent;
import edu.rutmiit.demo.flightapicontract.exception.ResourceNotFoundException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AirportService {
    private final InMemoryStorage storage;
    private final FlightService flightService;
    private final RabbitTemplate rabbitTemplate;

    public AirportService(InMemoryStorage storage, @Lazy FlightService flightService, RabbitTemplate rabbitTemplate) {
        this.storage = storage;
        this.flightService = flightService;
        this.rabbitTemplate = rabbitTemplate;
    }

    public List<AirportResponse> findAll() {
        return storage.airports.values().stream().toList();
    }

    public AirportResponse findById(Long id) {
        return Optional.ofNullable(storage.airports.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Airport", id));
    }

    public AirportResponse create(AirportRequest request) {
        long id = storage.airportSequence.incrementAndGet();
        AirportResponse airport = AirportResponse.of(id, request.name(), request.code());
        storage.airports.put(id, airport);

        AirportCreatedEvent event = new AirportCreatedEvent(
                airport.getId(),
                airport.getName(),
                airport.getCode(),
                LocalDateTime.now()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY_AIRPORT_CREATED,
                event
        );

        sendToWebSocket(Map.of(
                "id", airport.getId(),
                "name", airport.getName(),
                "code", airport.getCode(),
                "type", "AIRPORT_CREATED",
                "timestamp", LocalDateTime.now().toString()
        ));

        System.out.println("✅ Опубликовано событие создания аэропорта: " + airport.getName());
        return airport;
    }

    public AirportResponse update(Long id, AirportRequest request) {
        AirportResponse oldAirport = findById(id);

        AirportResponse updatedAirport = AirportResponse.of(id, request.name(), request.code());
        storage.airports.put(id, updatedAirport);

        AirportUpdatedEvent updateEvent = new AirportUpdatedEvent(
                updatedAirport.getId(),
                updatedAirport.getName(),
                updatedAirport.getCode(),
                LocalDateTime.now()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY_AIRPORT_UPDATED,
                updateEvent
        );

        sendToWebSocket(Map.of(
                "id", id,
                "name", updatedAirport.getName(),
                "code", updatedAirport.getCode(),
                "previousName", oldAirport.getName(),
                "previousCode", oldAirport.getCode(),
                "type", "AIRPORT_UPDATED",
                "timestamp", LocalDateTime.now().toString()
        ));

        System.out.println("✅ Опубликовано событие обновления аэропорта: " +
                oldAirport.getName() + " (" + oldAirport.getCode() + ") → " +
                updatedAirport.getName() + " (" + updatedAirport.getCode() + ")");

        return updatedAirport;
    }

    public void delete(Long id) {
        AirportResponse airport = findById(id);

        flightService.deleteFlightsByAirportId(id);

        AirportDeletedEvent event = new AirportDeletedEvent(
                id,
                LocalDateTime.now()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY_AIRPORT_DELETED,
                event
        );

        sendToWebSocket(Map.of(
                "id", id,
                "name", airport.getName(),
                "code", airport.getCode(),
                "type", "AIRPORT_DELETED",
                "timestamp", LocalDateTime.now().toString()
        ));

        System.out.println("✅ Опубликовано событие удаления аэропорта: " + airport.getName());
        storage.airports.remove(id);
    }

    public List<AirportResponse> findByCode(String code) {
        return storage.airports.values().stream()
                .filter(airport -> airport.getCode().toLowerCase().contains(code.toLowerCase()))
                .toList();
    }

    public PagedResponse<AirportResponse> findAllWithPagination(Pageable pageable) {
        List<AirportResponse> allAirports = findAll();

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allAirports.size());
        List<AirportResponse> pageContent = allAirports.subList(start, end);

        return new PagedResponse<>(
                pageContent,
                pageable.getPageNumber(),
                pageable.getPageSize(),
                allAirports.size(),
                (int) Math.ceil((double) allAirports.size() / pageable.getPageSize()),
                pageable.getPageNumber() >= (int) Math.ceil((double) allAirports.size() / pageable.getPageSize()) - 1
        );
    }

    private void sendToWebSocket(Map<String, Object> data) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.BROADCAST_EXCHANGE,
                    "",
                    data
            );
            System.out.println("✅ Событие отправлено в WebSocket: " + data);
        } catch (Exception e) {
            System.err.println("❌ Ошибка отправки в WebSocket: " + e.getMessage());
        }
    }
}