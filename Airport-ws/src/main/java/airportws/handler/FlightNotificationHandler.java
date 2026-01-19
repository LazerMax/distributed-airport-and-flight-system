package airportws.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class FlightNotificationHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(FlightNotificationHandler.class);
    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        log.info("Новое WebSocket подключение к аэропорту: id={}, всего активных: {}",
                session.getId(), sessions.size());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        log.info("Отключение WebSocket: id={}, причина={}, осталось подключений: {}",
                session.getId(), status.getReason(), sessions.size());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("Ошибка транспорта для сессии {}: {}",
                session.getId(), exception.getMessage());
        sessions.remove(session);
    }

    public int broadcast(String jsonMessage) {
        TextMessage textMessage = new TextMessage(jsonMessage);
        int sent = 0;

        for (WebSocketSession session : sessions) {
            if (sendMessage(session, textMessage)) {
                sent++;
            }
        }

        log.info("Broadcast: отправлено {}/{} клиентам", sent, sessions.size());
        return sent;
    }

    public int broadcastFlightUpdate(String flightId, String status, String message) {
        String notification = String.format(
                "{\"type\":\"FLIGHT_UPDATE\",\"flightId\":\"%s\",\"status\":\"%s\",\"message\":\"%s\",\"timestamp\":\"%s\"}",
                flightId, status, message, LocalDateTime.now()
        );

        TextMessage textMessage = new TextMessage(notification);
        int sent = 0;

        for (WebSocketSession session : sessions) {
            String subscribedFlight = (String) session.getAttributes().get("subscribedFlight");
            if (subscribedFlight == null || subscribedFlight.equals(flightId)) {
                if (sendMessage(session, textMessage)) {
                    sent++;
                }
            }
        }

        log.info("Уведомление о рейсе {} отправлено {}/{} клиентам", flightId, sent, sessions.size());
        return sent;
    }

    private boolean sendMessage(WebSocketSession session, TextMessage message) {
        if (!session.isOpen()) {
            sessions.remove(session);
            return false;
        }
        try {
            session.sendMessage(message);
            return true;
        } catch (IOException e) {
            log.warn("Ошибка отправки в сессию {}: {}", session.getId(), e.getMessage());
            sessions.remove(session);
            return false;
        }
    }

    public int getActiveConnections() {
        return sessions.size();
    }
}