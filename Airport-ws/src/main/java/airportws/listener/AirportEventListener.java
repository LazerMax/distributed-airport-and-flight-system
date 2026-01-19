package airportws.listener;

import airportws.handler.FlightNotificationHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
public class AirportEventListener {

    private static final Logger log = LoggerFactory.getLogger(AirportEventListener.class);
    private final FlightNotificationHandler handler;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AirportEventListener(FlightNotificationHandler handler) {
        this.handler = handler;
    }

    @RabbitListener(
            bindings = @QueueBinding(
                    value = @Queue(name = "q.airport.browser", durable = "true"),
                    exchange = @Exchange(name = "airport-fanout", type = "fanout")
            )
    )
    public void handleBroadcastEvent(Map<String, Object> event) {
        log.info("📥 Получено broadcast событие из RabbitMQ: {}", event);

        try {
            String type = extractString(event, "type");
            if (type == null) {
                log.warn("⚠️ Событие без типа: {}", event);
                // Отправляем как есть
                sendToWebSocket(event);
                return;
            }

            switch (type) {
                case "AIRPORT_CREATED":
                    handleAirportCreated(event);
                    break;
                case "AIRPORT_UPDATED":  // ✅ ДОБАВЛЕНО
                    handleAirportUpdated(event);
                    break;
                case "AIRPORT_DELETED":
                    handleAirportDeleted(event);
                    break;
                case "FLIGHT_CREATED":
                    handleFlightCreated(event);
                    break;
                case "FLIGHT_UPDATED":
                    handleFlightUpdated(event);
                    break;
                case "FLIGHT_DELETED":
                    handleFlightDeleted(event);
                    break;
                case "FLIGHT_RATED":
                    handleFlightRated(event);
                    break;
                default:
                    log.info("Неизвестный тип события: {}", type);
                    // Отправляем как есть
                    sendToWebSocket(event);
            }
        } catch (Exception e) {
            log.error("❌ Ошибка обработки broadcast события: {}", e.getMessage(), e);
        }
    }

    private void handleAirportCreated(Map<String, Object> event) {
        String airportName = extractString(event, "name");
        String airportCode = extractString(event, "code");
        Long airportId = extractLong(event, "id");
        String timestamp = extractString(event, "timestamp");

        try {
            String message = objectMapper.writeValueAsString(Map.of(
                    "type", "AIRPORT_CREATED",
                    "id", airportId,
                    "name", airportName,
                    "code", airportCode,
                    "timestamp", timestamp != null ? timestamp : LocalDateTime.now().toString(),
                    "message", String.format("Создан аэропорт %s (%s)", airportName, airportCode)
            ));

            handler.broadcast(message);
            log.info("✅ Отправлено событие создания аэропорта: {} ({})", airportName, airportCode);
        } catch (Exception e) {
            log.error("Ошибка формирования сообщения: {}", e.getMessage());
            sendSimpleMessage("AIRPORT_CREATED",
                    String.format("Создан аэропорт %s (%s)", airportName, airportCode));
        }
    }

    private void handleAirportUpdated(Map<String, Object> event) {
        String airportName = extractString(event, "name");
        String airportCode = extractString(event, "code");
        Long airportId = extractLong(event, "id");
        String previousName = extractString(event, "previousName");
        String previousCode = extractString(event, "previousCode");
        String timestamp = extractString(event, "timestamp");

        try {
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("type", "AIRPORT_UPDATED");
            responseData.put("id", airportId);
            responseData.put("name", airportName);
            responseData.put("code", airportCode);

            if (previousName != null) {
                responseData.put("previousName", previousName);
            }
            if (previousCode != null) {
                responseData.put("previousCode", previousCode);
            }

            String finalTimestamp = timestamp != null ? timestamp : LocalDateTime.now().toString();
            responseData.put("timestamp", finalTimestamp);

            String messageText;
            if (previousName != null && previousCode != null) {
                messageText = String.format("Обновлен аэропорт: %s (%s) → %s (%s)",
                        previousName, previousCode, airportName, airportCode);
            } else {
                messageText = String.format("Обновлен аэропорт: %s (%s)", airportName, airportCode);
            }
            responseData.put("message", messageText);

            String message = objectMapper.writeValueAsString(responseData);
            handler.broadcast(message);

            log.info("✅ Отправлено событие обновления аэропорта: {} ({}) → {} ({})",
                    previousName, previousCode, airportName, airportCode);
        } catch (Exception e) {
            log.error("Ошибка формирования сообщения для AIRPORT_UPDATED: {}", e.getMessage());
            sendSimpleMessage("AIRPORT_UPDATED",
                    String.format("Обновлен аэропорт %s (%s)", airportName, airportCode));
        }
    }

    private void handleAirportDeleted(Map<String, Object> event) {
        String airportName = extractString(event, "name");
        String airportCode = extractString(event, "code");
        Long airportId = extractLong(event, "id");
        String timestamp = extractString(event, "timestamp");

        try {
            String message = objectMapper.writeValueAsString(Map.of(
                    "type", "AIRPORT_DELETED",
                    "id", airportId,
                    "name", airportName,
                    "code", airportCode,
                    "timestamp", timestamp != null ? timestamp : LocalDateTime.now().toString(),
                    "message", String.format("Удален аэропорт %s (%s)", airportName, airportCode)
            ));

            handler.broadcast(message);
            log.info("✅ Отправлено событие удаления аэропорта: {} ({})", airportName, airportCode);
        } catch (Exception e) {
            log.error("Ошибка формирования сообщения: {}", e.getMessage());
            sendSimpleMessage("AIRPORT_DELETED",
                    String.format("Удален аэропорт %s (%s)", airportName, airportCode));
        }
    }

    private void handleFlightCreated(Map<String, Object> event) {
        String flightNumber = extractString(event, "flightNumber");
        Long flightId = extractLong(event, "id");
        String departureAirportName = extractString(event, "departureAirportName");
        String arrivalAirportName = extractString(event, "arrivalAirportName");
        String departureTime = extractString(event, "departureTime");
        String arrivalTime = extractString(event, "arrivalTime");
        String timestamp = extractString(event, "timestamp");

        try {
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("type", "FLIGHT_CREATED");
            responseData.put("id", flightId);
            responseData.put("flightNumber", flightNumber);

            if (departureAirportName != null) {
                responseData.put("departureAirportName", departureAirportName);
            }
            if (arrivalAirportName != null) {
                responseData.put("arrivalAirportName", arrivalAirportName);
            }
            if (departureTime != null) {
                responseData.put("departureTime", departureTime);
            }
            if (arrivalTime != null) {
                responseData.put("arrivalTime", arrivalTime);
            }

            String finalTimestamp = timestamp != null ? timestamp : LocalDateTime.now().toString();
            responseData.put("timestamp", finalTimestamp);
            responseData.put("message", String.format("Создан рейс %s: %s → %s",
                    flightNumber, departureAirportName, arrivalAirportName));

            String message = objectMapper.writeValueAsString(responseData);
            handler.broadcast(message);

            log.info("✅ Отправлено событие создания рейса: {} ({} → {})",
                    flightNumber, departureAirportName, arrivalAirportName);
        } catch (Exception e) {
            log.error("Ошибка формирования сообщения: {}", e.getMessage());
            sendSimpleMessage("FLIGHT_CREATED",
                    String.format("Создан рейс %s", flightNumber));
        }
    }

    private void handleFlightUpdated(Map<String, Object> event) {
        String flightNumber = extractString(event, "flightNumber");
        Long flightId = extractLong(event, "id");
        String previousFlightNumber = extractString(event, "previousFlightNumber");
        String departureAirportName = extractString(event, "departureAirportName");
        String arrivalAirportName = extractString(event, "arrivalAirportName");
        String timestamp = extractString(event, "timestamp");

        try {
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("type", "FLIGHT_UPDATED");
            responseData.put("id", flightId);
            responseData.put("flightNumber", flightNumber);

            if (previousFlightNumber != null) {
                responseData.put("previousFlightNumber", previousFlightNumber);
            }
            if (departureAirportName != null) {
                responseData.put("departureAirportName", departureAirportName);
            }
            if (arrivalAirportName != null) {
                responseData.put("arrivalAirportName", arrivalAirportName);
            }

            String finalTimestamp = timestamp != null ? timestamp : LocalDateTime.now().toString();
            responseData.put("timestamp", finalTimestamp);

            String messageText = previousFlightNumber != null ?
                    String.format("Обновлен рейс: %s → %s", previousFlightNumber, flightNumber) :
                    String.format("Обновлен рейс: %s", flightNumber);
            responseData.put("message", messageText);

            String message = objectMapper.writeValueAsString(responseData);
            handler.broadcast(message);

            log.info("✅ Отправлено событие обновления рейса: {} (было: {})",
                    flightNumber, previousFlightNumber);
        } catch (Exception e) {
            log.error("Ошибка формирования сообщения: {}", e.getMessage());
            sendSimpleMessage("FLIGHT_UPDATED",
                    String.format("Обновлен рейс %s", flightNumber));
        }
    }

    private void handleFlightDeleted(Map<String, Object> event) {
        String flightNumber = extractString(event, "flightNumber");
        Long flightId = extractLong(event, "id");
        String departureAirportName = extractString(event, "departureAirportName");
        String arrivalAirportName = extractString(event, "arrivalAirportName");
        String reason = extractString(event, "reason");
        String timestamp = extractString(event, "timestamp");

        try {
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("type", "FLIGHT_DELETED");
            responseData.put("id", flightId != null ? flightId : "N/A");
            responseData.put("flightNumber", flightNumber != null ? flightNumber : "N/A");

            if (departureAirportName != null) {
                responseData.put("departureAirportName", departureAirportName);
            }
            if (arrivalAirportName != null) {
                responseData.put("arrivalAirportName", arrivalAirportName);
            }
            if (reason != null) {
                responseData.put("reason", reason);
            }

            String finalTimestamp = timestamp != null ? timestamp : LocalDateTime.now().toString();
            responseData.put("timestamp", finalTimestamp);
            responseData.put("message", String.format("Удален рейс %s: %s → %s",
                    flightNumber != null ? flightNumber : "N/A",
                    departureAirportName != null ? departureAirportName : "N/A",
                    arrivalAirportName != null ? arrivalAirportName : "N/A"));

            String message = objectMapper.writeValueAsString(responseData);
            handler.broadcast(message);

            log.info("✅ Отправлено событие удаления рейса: {} ({} → {})",
                    flightNumber, departureAirportName, arrivalAirportName);
        } catch (Exception e) {
            log.error("Ошибка формирования сообщения для FLIGHT_DELETED: {}", e.getMessage());
            sendSimpleMessage("FLIGHT_DELETED",
                    String.format("Рейс %s удален", flightNumber != null ? flightNumber : "ID:" + flightId));
        }
    }

    private void handleFlightRated(Map<String, Object> event) {
        Long flightId = extractLong(event, "flightId");
        Integer reliabilityScore = extractInteger(event, "reliabilityScore");
        String verdict = extractString(event, "verdict");
        String airlineCode = extractString(event, "airlineCode");
        String aircraftType = extractString(event, "aircraftType");
        String details = extractString(event, "details");
        String recommendation = extractString(event, "recommendation");
        String timestamp = extractString(event, "timestamp");

        try {
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("type", "FLIGHT_RATED");
            responseData.put("flightId", flightId);
            responseData.put("reliabilityScore", reliabilityScore != null ? reliabilityScore : 0);

            if (verdict != null) {
                responseData.put("verdict", verdict);
            }
            if (airlineCode != null) {
                responseData.put("airlineCode", airlineCode);
            }
            if (aircraftType != null) {
                responseData.put("aircraftType", aircraftType);
            }
            if (details != null) {
                responseData.put("details", details);
            }
            if (recommendation != null) {
                responseData.put("recommendation", recommendation);
            }

            String finalTimestamp = timestamp != null ? timestamp : LocalDateTime.now().toString();
            responseData.put("timestamp", finalTimestamp);
            responseData.put("message", String.format("Рейс %d оценен: %d%% (%s)",
                    flightId, reliabilityScore != null ? reliabilityScore : 0, verdict != null ? verdict : "N/A"));

            String message = objectMapper.writeValueAsString(responseData);
            handler.broadcast(message);

            log.info("✅ Отправлено событие оценки рейса: ID={}, оценка={}%",
                    flightId, reliabilityScore);
        } catch (Exception e) {
            log.error("Ошибка формирования сообщения: {}", e.getMessage());
            sendSimpleMessage("FLIGHT_RATED",
                    String.format("Рейс %d оценен на %d%%", flightId, reliabilityScore != null ? reliabilityScore : 0));
        }
    }

    private void sendSimpleMessage(String type, String messageText) {
        try {
            Map<String, Object> simpleMessage = new HashMap<>();
            simpleMessage.put("type", type);
            simpleMessage.put("message", messageText);
            simpleMessage.put("timestamp", LocalDateTime.now().toString());

            String json = objectMapper.writeValueAsString(simpleMessage);
            handler.broadcast(json);
        } catch (Exception e) {
            log.error("Не удалось отправить простое сообщение: {}", e.getMessage());
        }
    }

    private void sendToWebSocket(Map<String, Object> event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            handler.broadcast(json);
        } catch (Exception e) {
            log.error("Ошибка преобразования в JSON: {}", e.getMessage());
        }
    }

    private Long extractLong(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;

        if (value instanceof Number) {
            return ((Number) value).longValue();
        } else if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private Integer extractInteger(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;

        if (value instanceof Number) {
            return ((Number) value).intValue();
        } else if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private String extractString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
}