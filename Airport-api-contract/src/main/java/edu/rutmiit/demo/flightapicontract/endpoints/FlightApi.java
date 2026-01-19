package edu.rutmiit.demo.flightapicontract.endpoints;

import edu.rutmiit.demo.flightapicontract.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "flights", description = "API для работы с рейсами")
@RequestMapping("/api/flights")
public interface FlightApi {

    @Operation(summary = "Получить рейс по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Рейс найден"),
            @ApiResponse(responseCode = "404", description = "Рейс не найден",
                    content = @Content(schema = @Schema(implementation = StatusResponse.class)))
    })
    @GetMapping("/{id}")
    EntityModel<FlightResponse> getFlightById(@PathVariable("id") Long id);

    @Operation(summary = "Получить список всех рейсов с фильтрацией и пагинацией")
    @ApiResponse(responseCode = "200", description = "Список рейсов")
    @GetMapping
    PagedModel<EntityModel<FlightResponse>> getAllFlights(
            @Parameter(description = "Фильтр по ID аэропорта вылета") @RequestParam(required = false) Long departureAirportId,
            @Parameter(description = "Фильтр по ID аэропорта прилёта") @RequestParam(required = false) Long arrivalAirportId,
            @Parameter(description = "Номер страницы (0..N)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы") @RequestParam(defaultValue = "10") int size);

    @Operation(summary = "Создать новый рейс")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Рейс успешно создан"),
            @ApiResponse(responseCode = "400", description = "Невалидный запрос",
                    content = @Content(schema = @Schema(implementation = StatusResponse.class))),
            @ApiResponse(responseCode = "409", description = "Рейс с таким номером уже существует",
                    content = @Content(schema = @Schema(implementation = StatusResponse.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<FlightResponse>> createFlight(@RequestBody @Valid FlightRequest request);

    @Operation(summary = "Обновить рейс по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Рейс успешно обновлен"),
            @ApiResponse(responseCode = "404", description = "Рейс не найден",
                    content = @Content(schema = @Schema(implementation = StatusResponse.class))),
            @ApiResponse(responseCode = "409", description = "Рейс с таким номером уже существует",
                    content = @Content(schema = @Schema(implementation = StatusResponse.class)))
    })
    @PutMapping("/{id}")
    EntityModel<FlightResponse> updateFlight(@PathVariable Long id, @RequestBody @Valid UpdateFlightRequest request);

    @Operation(summary = "Удалить рейс по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Рейс успешно удален"),
            @ApiResponse(responseCode = "404", description = "Рейс не найден")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteFlight(@PathVariable Long id);

    @Operation(
            summary = "Рассчитать надежность рейса",
            description = """
            ## Вычисляет оценку надежности рейса на основе:
            
            ### 1. **Авиакомпании**
            - Аэрофлот (SU/AFL): 85 баллов
            - S7 Airlines: 80 баллов  
            - UTair: 75 баллов
            - И другие российские авиакомпании
            
            ### 2. **Типа самолета**
            - Современные (A350, B787): +10 баллов
            - Новое поколение (A320NEO, B737MAX): +8 баллов
            - Стандартные (A320, B737): +5 баллов
            - Старые советские (AN24, TU154): -5 баллов
            
            ### 3. **Шкала оценки:**
            - 80-100%: RELIABLE (Высокая надежность)
            - 60-79%: NEUTRAL (Средняя надежность)  
            - 0-59%: UNRELIABLE (Низкая надежность)
            
            ### 4. **Особенности:**
            - Если gRPC сервис недоступен, используется локальный расчет (fallback)
            - Результаты публикуются в RabbitMQ для других сервисов
            - Для расчета используются реальные статистические данные
            """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Успешный расчет через gRPC сервис",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = FlightReliabilityResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Рейс не найден",
                    content = @Content(schema = @Schema(implementation = StatusResponse.class))
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Сервис аналитики недоступен. Выполнен fallback расчет.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = FlightReliabilityResponse.class),
                            examples = @ExampleObject(
                                    value = """
                    {
                      "flight_id": 1,
                      "airline_code": "SU",
                      "aircraft_type": "A350",
                      "reliability_score": 95,
                      "verdict": "RELIABLE",
                      "details": "Fallback calculation: Base score 70, Airline 'SU' bonus: 15, Aircraft 'A350' bonus: 10, Total: 95",
                      "recommendation": "Высокая надежность. Рекомендуется к выбору. Низкая вероятность задержек и отмен.",
                      "data_source": "FALLBACK_CALCULATION"
                    }
                    """
                            )
                    )
            )
    })
    @PostMapping("/{id}/calculate-reliability")
    ResponseEntity<FlightReliabilityResponse> calculateFlightReliability(
            @Parameter(description = "ID рейса", required = true, example = "123")
            @PathVariable("id") Long flightId,

            @Parameter(
                    description = "Код авиакомпании (IATA код 2-3 символа)",
                    required = true,
                    example = "SU",
                    schema = @Schema(
                            type = "string",
                            minLength = 2,
                            maxLength = 3,
                            pattern = "^[A-Z0-9]{2,3}$",
                            examples = {"SU", "S7", "U6", "AFL"}
                    )
            )
            @RequestParam("airlineCode") String airlineCode,

            @Parameter(
                    description = "Тип самолета (опционально)",
                    required = false,
                    example = "A350",
                    schema = @Schema(
                            type = "string",
                            examples = {"A350", "B787", "A320", "B737", "SSJ100", "UNKNOWN"}
                    )
            )
            @RequestParam(value = "aircraftType", required = false) String aircraftType
    );
}