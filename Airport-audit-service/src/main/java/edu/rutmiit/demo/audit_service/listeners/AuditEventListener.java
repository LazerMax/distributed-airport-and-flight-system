package edu.rutmiit.demo.audit_service.listeners;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import java.lang.reflect.Field;


@Component
public class AuditEventListener {

    private static final Logger log = LoggerFactory.getLogger(AuditEventListener.class);

    @Autowired
    private ObjectMapper objectMapper;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "audit-airports-queue", durable = "true"),
            exchange = @Exchange(name = "airports-exchange", type = "topic"),
            key = "airport.*"
    ))
    public void handleAllAirportEvents(@Payload Message message,
                                       @Header("amqp_receivedRoutingKey") String routingKey) {
        try {
            log.info("📝 [AIRPORT] Event type: {}", routingKey);

            String jsonBody = new String(message.getBody());

        } catch (Exception e) {
            log.error("❌ Ошибка обработки события: {}", e.getMessage());
        }
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "audit-flights-queue", durable = "true"),
            exchange = @Exchange(name = "airports-exchange", type = "topic"),
            key = "flight.*"
    ))
    public void handleAllFlightEvents(@Payload Message message,
                                      @Header("amqp_receivedRoutingKey") String routingKey) {
        try {
            log.info("✈️ [FLIGHT] Event type: {}", routingKey);

            String jsonBody = new String(message.getBody());

        } catch (Exception e) {
            log.error("❌ Ошибка обработки события: {}", e.getMessage());
        }
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "audit-debug-queue", durable = "true"),
            exchange = @Exchange(name = "airports-exchange", type = "topic"),
            key = "#"
    ))
    public void handleAllEvents(@Payload Message message,
                                @Header("amqp_receivedRoutingKey") String routingKey) {

        String typeId = (String) message.getMessageProperties()
                .getHeaders().get("__TypeId__");

        String bodyAsString = new String(message.getBody());
        log.info("   Body: {}", bodyAsString);
    }

    private void printObjectFields(Object obj) {
        try {
            Class<?> clazz = obj.getClass();
            log.info("   Class: {}", clazz.getSimpleName());

            for (Field field : clazz.getDeclaredFields()) {
                field.setAccessible(true);
                log.info("   - {}: {}", field.getName(), field.get(obj));
            }
        } catch (Exception e) {
            log.error("   Ошибка при чтении полей: {}", e.getMessage());
        }
    }
}