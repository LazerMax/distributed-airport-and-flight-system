package edu.rutmiit.demo.airportdemorest.controllers;

import edu.rutmiit.demo.airportdemorest.assemblers.FlightAssembler;
import edu.rutmiit.demo.airportdemorest.config.RabbitMQConfig;
import edu.rutmiit.demo.airportdemorest.service.FlightService;
import edu.rutmiit.demo.flightapicontract.dto.FlightReliabilityResponse;
import edu.rutmiit.demo.flightapicontract.dto.FlightRequest;
import edu.rutmiit.demo.flightapicontract.dto.FlightResponse;
import edu.rutmiit.demo.flightapicontract.dto.UpdateFlightRequest;
import edu.rutmiit.demo.flightapicontract.endpoints.FlightApi;
import edu.rutmiit.demo.flightapicontract.event.FlightRatedEvent;
import grpc.demo.FlightAnalyticsServiceGrpc;
import grpc.demo.FlightReliabilityRequest;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/flights")
public class FlightController implements FlightApi {

    private final FlightService flightService;
    private final FlightAssembler flightAssembler;

    @GrpcClient("flight-analytics-service")
    private FlightAnalyticsServiceGrpc.FlightAnalyticsServiceBlockingStub analyticsStub;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public FlightController(FlightService flightService, FlightAssembler flightAssembler) {
        this.flightService = flightService;
        this.flightAssembler = flightAssembler;
    }

    @Override
    @GetMapping("/{id}")
    public EntityModel<FlightResponse> getFlightById(@PathVariable("id") Long id) {
        FlightResponse flight = flightService.findById(id);
        return flightAssembler.toModel(flight);
    }

    @Override
    @GetMapping
    public PagedModel<EntityModel<FlightResponse>> getAllFlights(
            @RequestParam(required = false) Long departureAirportId,
            @RequestParam(required = false) Long arrivalAirportId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PageRequest pageRequest = PageRequest.of(page, size);
        var flightsPage = flightService.findAllWithFilters(departureAirportId, arrivalAirportId, pageRequest);
        return flightAssembler.toPagedModel(flightsPage);
    }

    @Override
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<EntityModel<FlightResponse>> createFlight(
            @RequestBody @Valid FlightRequest request) {

        FlightResponse createdFlight = flightService.create(request);
        EntityModel<FlightResponse> entityModel = flightAssembler.toModel(createdFlight);
        return ResponseEntity.status(HttpStatus.CREATED).body(entityModel);
    }

    @Override
    @PutMapping("/{id}")
    public EntityModel<FlightResponse> updateFlight(
            @PathVariable Long id,
            @RequestBody @Valid UpdateFlightRequest request) {

        FlightResponse updatedFlight = flightService.update(id, request);
        return flightAssembler.toModel(updatedFlight);
    }

    @Override
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFlight(@PathVariable Long id) {
        flightService.delete(id);
    }

    @Override
    @PostMapping("/{flightId}/calculate-reliability")
    public ResponseEntity<FlightReliabilityResponse> calculateFlightReliability(
            @PathVariable("flightId") Long flightId,
            @RequestParam("airlineCode") String airlineCode,
            @RequestParam(value = "aircraftType", required = false) String aircraftType) {

        System.out.println("=== РАСЧЕТ НАДЕЖНОСТИ РЕЙСА ===");
        System.out.println("Flight ID: " + flightId + ", Airline: " + airlineCode + ", Aircraft: " + aircraftType);

        try {
            FlightResponse flight = flightService.findById(flightId);
            if (flight == null) {
                FlightReliabilityResponse errorResponse = new FlightReliabilityResponse();
                errorResponse.setFlightId(flightId);
                errorResponse.setAirlineCode(airlineCode);
                errorResponse.setAircraftType(aircraftType != null ? aircraftType : "");
                errorResponse.setReliabilityScore(0);
                errorResponse.setVerdict("ERROR");
                errorResponse.setDetails("Рейс с ID " + flightId + " не найден");
                errorResponse.setRecommendation("Проверьте правильность ID рейса");
                errorResponse.setDataSource("NOT_FOUND");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
        } catch (Exception e) {
            FlightReliabilityResponse errorResponse = new FlightReliabilityResponse();
            errorResponse.setFlightId(flightId);
            errorResponse.setVerdict("ERROR");
            errorResponse.setDetails("Ошибка при поиске рейса: " + e.getMessage());
            errorResponse.setDataSource("ERROR");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }

        try {
            FlightReliabilityRequest request = FlightReliabilityRequest.newBuilder()
                    .setFlightId(flightId)
                    .setAirlineCode(airlineCode)
                    .setAircraftType(aircraftType != null ? aircraftType : "")
                    .build();

            grpc.demo.FlightReliabilityResponse grpcResponse = analyticsStub.calculateFlightReliability(request);

            FlightReliabilityResponse response = new FlightReliabilityResponse();
            response.setFlightId(grpcResponse.getFlightId());
            response.setAirlineCode(airlineCode);
            response.setAircraftType(aircraftType);
            response.setReliabilityScore(grpcResponse.getReliabilityScore());
            response.setVerdict(grpcResponse.getVerdict());
            response.setDetails(grpcResponse.getDetails());
            response.setRecommendation(grpcResponse.getRecommendation());
            response.setDataSource("gRPC_SERVICE");

            FlightRatedEvent event = new FlightRatedEvent(
                    response.getFlightId(),
                    response.getReliabilityScore(),
                    response.getVerdict()
            );
            rabbitTemplate.convertAndSend("flight-analytics-fanout", "", event);

            sendToWebSocket(Map.of(
                    "flightId", response.getFlightId(),
                    "reliabilityScore", response.getReliabilityScore(),
                    "verdict", response.getVerdict(),
                    "airlineCode", airlineCode,
                    "aircraftType", aircraftType != null ? aircraftType : "",
                    "details", response.getDetails(),
                    "recommendation", response.getRecommendation(),
                    "type", "FLIGHT_RATED",
                    "timestamp", LocalDateTime.now().toString()
            ));

            System.out.println("✅ Successfully calculated reliability via gRPC: " + response.getReliabilityScore() + "%");
            System.out.println("✅ Event FLIGHT_RATED sent to WebSocket");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("❌ gRPC error: " + e.getMessage());
            e.printStackTrace();

            return handleFallbackCalculation(flightId, airlineCode, aircraftType, e);
        }
    }

    private ResponseEntity<FlightReliabilityResponse> handleFallbackCalculation(
            Long flightId, String airlineCode, String aircraftType, Exception originalException) {

        System.out.println("🔄 Using fallback calculation for flight " + flightId);

        int reliabilityScore = calculateMockReliability(airlineCode, aircraftType);
        String verdict = getVerdict(reliabilityScore);
        String details = generateMockDetails(airlineCode, aircraftType, reliabilityScore);
        String recommendation = getRecommendation(verdict);

        FlightReliabilityResponse response = new FlightReliabilityResponse();
        response.setFlightId(flightId);
        response.setAirlineCode(airlineCode);
        response.setAircraftType(aircraftType);
        response.setReliabilityScore(reliabilityScore);
        response.setVerdict(verdict);
        response.setDetails(details);
        response.setRecommendation(recommendation);
        response.setDataSource("FALLBACK_CALCULATION");

        FlightRatedEvent event = new FlightRatedEvent(flightId, reliabilityScore, verdict);
        rabbitTemplate.convertAndSend("flight-analytics-fanout", "", event);

        sendToWebSocket(Map.of(
                "flightId", flightId,
                "reliabilityScore", reliabilityScore,
                "verdict", verdict,
                "airlineCode", airlineCode,
                "aircraftType", aircraftType != null ? aircraftType : "",
                "details", details,
                "recommendation", recommendation,
                "type", "FLIGHT_RATED",
                "timestamp", LocalDateTime.now().toString()
        ));

        System.out.println("⚠️  Fallback calculation result: " + reliabilityScore + "%");
        System.out.println("✅ Event FLIGHT_RATED sent to WebSocket (fallback)");
        return ResponseEntity.ok(response);
    }

    private int calculateMockReliability(String airlineCode, String aircraftType) {
        int baseScore = 70;

        if (airlineCode.equalsIgnoreCase("SU") || airlineCode.equalsIgnoreCase("AFL")) {
            baseScore += 15;
        } else if (airlineCode.equalsIgnoreCase("S7")) {
            baseScore += 10;
        }

        if (aircraftType != null) {
            if (aircraftType.equalsIgnoreCase("A350") || aircraftType.equalsIgnoreCase("B787")) {
                baseScore += 10;
            } else if (aircraftType.equalsIgnoreCase("A320") || aircraftType.equalsIgnoreCase("B737")) {
                baseScore += 5;
            }
        }

        return Math.min(100, baseScore);
    }

    private String getVerdict(int score) {
        if (score >= 80) return "RELIABLE";
        else if (score <= 50) return "UNRELIABLE";
        else return "NEUTRAL";
    }

    private String getRecommendation(String verdict) {
        switch (verdict) {
            case "RELIABLE":
                return "Высокая надежность. Рекомендуется к выбору. Низкая вероятность задержек и отмен.";
            case "NEUTRAL":
                return "Средняя надежность. Можно рассмотреть этот рейс, но проверьте альтернативные варианты. Вероятность задержек: средняя.";
            case "UNRELIABLE":
                return "Низкая надежность. Рекомендуется рассмотреть другие рейсы. Высокая вероятность задержек или отмен.";
            default:
                return "Недостаточно данных для точной рекомендации.";
        }
    }

    private String generateMockDetails(String airlineCode, String aircraftType, int score) {
        int baseScore = 70;
        int bonus = 0;

        if (airlineCode.equalsIgnoreCase("SU") || airlineCode.equalsIgnoreCase("AFL")) {
            bonus += 15;
        } else if (airlineCode.equalsIgnoreCase("S7")) {
            bonus += 10;
        }

        if (aircraftType != null) {
            if (aircraftType.equalsIgnoreCase("A350") || aircraftType.equalsIgnoreCase("B787")) {
                bonus += 10;
            } else if (aircraftType.equalsIgnoreCase("A320") || aircraftType.equalsIgnoreCase("B737")) {
                bonus += 5;
            }
        }

        return String.format(
                "Fallback calculation: Base score %d, Airline '%s' bonus: %d, " +
                        "Aircraft '%s' bonus: %d, Total: %d",
                baseScore, airlineCode,
                (airlineCode.equalsIgnoreCase("SU") || airlineCode.equalsIgnoreCase("AFL")) ? 15 :
                        airlineCode.equalsIgnoreCase("S7") ? 10 : 0,
                aircraftType != null ? aircraftType : "N/A",
                (aircraftType != null &&
                        (aircraftType.equalsIgnoreCase("A350") || aircraftType.equalsIgnoreCase("B787"))) ? 10 :
                        (aircraftType != null &&
                                (aircraftType.equalsIgnoreCase("A320") || aircraftType.equalsIgnoreCase("B737"))) ? 5 : 0,
                score
        );
    }

    private void sendToWebSocket(Map<String, Object> data) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.BROADCAST_EXCHANGE,
                    "",
                    data
            );
            System.out.println("✅ [FlightController] Отправлено в WebSocket: " +
                    data.get("type") + " - " + data);
        } catch (Exception e) {
            System.err.println("❌ [FlightController] Ошибка отправки в WebSocket: " + e.getMessage());
            e.printStackTrace();
        }
    }
}