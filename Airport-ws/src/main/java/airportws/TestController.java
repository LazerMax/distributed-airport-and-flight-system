package airportws;

import airportws.handler.FlightNotificationHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private static final Logger log = LoggerFactory.getLogger(TestController.class);
    private final FlightNotificationHandler handler;

    public TestController(FlightNotificationHandler handler) {
        this.handler = handler;
    }

    @GetMapping("/websocket")
    public ResponseEntity<Map<String, Object>> testWebSocket() {
        log.info("🧪 Тестирование WebSocket соединения");

        int sent = handler.broadcastFlightUpdate(
                "999",
                "TEST",
                "Тестовое сообщение от сервера в " + LocalDateTime.now()
        );

        Map<String, Object> response = new HashMap<>();
        response.put("status", "ok");
        response.put("message", "Тестовое сообщение отправлено");
        response.put("sentTo", sent);
        response.put("activeConnections", handler.getActiveConnections());
        response.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/connections")
    public ResponseEntity<Map<String, Object>> getConnections() {
        Map<String, Object> response = new HashMap<>();
        response.put("activeConnections", handler.getActiveConnections());
        response.put("timestamp", LocalDateTime.now().toString());
        return ResponseEntity.ok(response);
    }
}