package edu.rutmiit.demo.airportdemorest.service;

import edu.rutmiit.demo.airportdemorest.storage.InMemoryStorage;
import edu.rutmiit.demo.flightapicontract.dto.*;
import edu.rutmiit.demo.flightapicontract.event.*;
import edu.rutmiit.demo.flightapicontract.exception.FlightNumberAlreadyExistsException;
import edu.rutmiit.demo.flightapicontract.exception.ResourceNotFoundException;
import edu.rutmiit.demo.airportdemorest.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class FlightService {
    private final InMemoryStorage storage;
    private final AirportService airportService;
    private final RabbitTemplate rabbitTemplate;

    public FlightService(InMemoryStorage storage,
                         @Lazy AirportService airportService,
                         RabbitTemplate rabbitTemplate) {
        this.storage = storage;
        this.airportService = airportService;
        this.rabbitTemplate = rabbitTemplate;
    }

    public FlightResponse findById(Long id) {
        return Optional.ofNullable(storage.flights.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Flight", id));
    }

    public List<FlightResponse> findAll() {
        return storage.flights.values().stream().toList();
    }

    public Page<FlightResponse> findAllWithFilters(Long departureAirportId, Long arrivalAirportId, Pageable pageable) {
        Stream<FlightResponse> flightsStream = storage.flights.values().stream()
                .sorted((f1, f2) -> f1.getId().compareTo(f2.getId()));

        if (departureAirportId != null) {
            flightsStream = flightsStream.filter(flight ->
                    flight.getDepartureAirport().getId().equals(departureAirportId));
        }
        if (arrivalAirportId != null) {
            flightsStream = flightsStream.filter(flight ->
                    flight.getArrivalAirport().getId().equals(arrivalAirportId));
        }

        List<FlightResponse> allFlights = flightsStream.toList();

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allFlights.size());
        List<FlightResponse> pageContent = allFlights.subList(start, end);

        return new PageImpl<>(pageContent, pageable, allFlights.size());
    }

    public PagedResponse<FlightResponse> findAllWithFiltersPaginated(
            Long departureAirportId, Long arrivalAirportId, Pageable pageable) {

        Page<FlightResponse> page = findAllWithFilters(departureAirportId, arrivalAirportId, pageable);

        return new PagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    public FlightResponse create(FlightRequest request) {
        validateFlightNumber(request.flightNumber(), null);

        AirportResponse departureAirport = airportService.findById(request.departureAirportId());
        AirportResponse arrivalAirport = airportService.findById(request.arrivalAirportId());

        long id = storage.flightSequence.incrementAndGet();
        FlightResponse flight = FlightResponse.of(
                id,
                request.flightNumber(),
                departureAirport,
                arrivalAirport,
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2)
        );
        storage.flights.put(id, flight);

        FlightCreatedEvent event = new FlightCreatedEvent(
                flight.getId(),
                flight.getFlightNumber(),
                flight.getDepartureAirport().getId(),
                flight.getArrivalAirport().getId(),
                flight.getDepartureTime(),
                flight.getArrivalTime(),
                LocalDateTime.now()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY_FLIGHT_CREATED,
                event
        );

        sendToWebSocket(Map.of(
                "id", flight.getId(),
                "flightNumber", flight.getFlightNumber(),
                "departureAirportId", flight.getDepartureAirport().getId(),
                "arrivalAirportId", flight.getArrivalAirport().getId(),
                "departureAirportName", flight.getDepartureAirport().getName(),
                "arrivalAirportName", flight.getArrivalAirport().getName(),
                "departureTime", flight.getDepartureTime().toString(),
                "arrivalTime", flight.getArrivalTime().toString(),
                "type", "FLIGHT_CREATED",
                "timestamp", LocalDateTime.now().toString()
        ));

        System.out.println("✅ Опубликовано событие создания рейса: " + flight.getFlightNumber());
        return flight;
    }

    public FlightResponse update(Long id, UpdateFlightRequest request) {
        FlightResponse existingFlight = findById(id);
        validateFlightNumber(request.flightNumber(), id);

        AirportResponse departureAirport = airportService.findById(request.departureAirportId());
        AirportResponse arrivalAirport = airportService.findById(request.arrivalAirportId());

        FlightResponse updatedFlight = FlightResponse.of(
                id,
                request.flightNumber(),
                departureAirport,
                arrivalAirport,
                existingFlight.getDepartureTime(),
                existingFlight.getArrivalTime()
        );
        storage.flights.put(id, updatedFlight);

        FlightUpdatedEvent event = new FlightUpdatedEvent(
                updatedFlight.getId(),
                updatedFlight.getFlightNumber(),
                LocalDateTime.now()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY_FLIGHT_UPDATED,
                event
        );

        sendToWebSocket(Map.of(
                "id", updatedFlight.getId(),
                "flightNumber", updatedFlight.getFlightNumber(),
                "departureAirportId", updatedFlight.getDepartureAirport().getId(),
                "arrivalAirportId", updatedFlight.getArrivalAirport().getId(),
                "previousFlightNumber", existingFlight.getFlightNumber(),
                "departureAirportName", updatedFlight.getDepartureAirport().getName(),
                "arrivalAirportName", updatedFlight.getArrivalAirport().getName(),
                "type", "FLIGHT_UPDATED",
                "timestamp", LocalDateTime.now().toString()
        ));

        System.out.println("✅ Опубликовано событие обновления рейса: " + updatedFlight.getFlightNumber());
        return updatedFlight;
    }

    public void delete(Long id) {
        FlightResponse flight = findById(id);
        storage.flights.remove(id);

        FlightDeletedEvent event = new FlightDeletedEvent(
                flight.getId(),
                flight.getFlightNumber(),
                LocalDateTime.now()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY_FLIGHT_DELETED,
                event
        );

        sendToWebSocket(Map.of(
                "id", id,
                "flightNumber", flight.getFlightNumber(),
                "departureAirportId", flight.getDepartureAirport().getId(),
                "arrivalAirportId", flight.getArrivalAirport().getId(),
                "departureAirportName", flight.getDepartureAirport().getName(),
                "arrivalAirportName", flight.getArrivalAirport().getName(),
                "type", "FLIGHT_DELETED",
                "timestamp", LocalDateTime.now().toString()
        ));

        System.out.println("✅ Опубликовано событие удаления рейса: ID=" + id + ", номер=" + flight.getFlightNumber());
    }

    public void deleteFlightsByAirportId(Long airportId) {
        List<Long> flightIdsToDelete = storage.flights.values().stream()
                .filter(flight -> flight.getDepartureAirport().getId().equals(airportId) ||
                        flight.getArrivalAirport().getId().equals(airportId))
                .map(FlightResponse::getId)
                .toList();

        flightIdsToDelete.forEach(flightId -> {
            FlightResponse flight = storage.flights.get(flightId);
            if (flight != null) {
                FlightDeletedEvent event = new FlightDeletedEvent(
                        flight.getId(),
                        flight.getFlightNumber(),
                        LocalDateTime.now()
                );

                rabbitTemplate.convertAndSend(
                        RabbitMQConfig.EXCHANGE_NAME,
                        RabbitMQConfig.ROUTING_KEY_FLIGHT_DELETED,
                        event
                );

                sendToWebSocket(Map.of(
                        "id", flightId,
                        "flightNumber", flight.getFlightNumber(),
                        "departureAirportId", flight.getDepartureAirport().getId(),
                        "arrivalAirportId", flight.getArrivalAirport().getId(),
                        "reason", "AIRPORT_DELETED",
                        "type", "FLIGHT_DELETED",
                        "timestamp", LocalDateTime.now().toString()
                ));
            }
        });

        flightIdsToDelete.forEach(storage.flights::remove);
    }

    public List<FlightResponse> findByDepartureAirportId(Long departureAirportId) {
        return storage.flights.values().stream()
                .filter(flight -> flight.getDepartureAirport().getId().equals(departureAirportId))
                .toList();
    }

    public List<FlightResponse> findByArrivalAirportId(Long arrivalAirportId) {
        return storage.flights.values().stream()
                .filter(flight -> flight.getArrivalAirport().getId().equals(arrivalAirportId))
                .toList();
    }

    public void rateFlight(Long flightId, Integer reliabilityScore, String verdict) {
        FlightResponse flight = findById(flightId);

        FlightRatedEvent ratedEvent = new FlightRatedEvent(
                flightId,
                reliabilityScore,
                verdict
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                "flight.rated",
                ratedEvent
        );

        System.out.println("✅ Рейс оценен: " + flight.getFlightNumber() +
                ", оценка: " + reliabilityScore + ", вердикт: " + verdict);
    }

    private void validateFlightNumber(String flightNumber, Long currentFlightId) {
        storage.flights.values().stream()
                .filter(flight -> flight.getFlightNumber().equalsIgnoreCase(flightNumber))
                .filter(flight -> !flight.getId().equals(currentFlightId))
                .findAny()
                .ifPresent(flight -> {
                    throw new FlightNumberAlreadyExistsException(flightNumber);
                });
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