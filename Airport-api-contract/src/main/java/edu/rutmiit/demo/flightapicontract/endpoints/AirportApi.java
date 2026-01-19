package edu.rutmiit.demo.flightapicontract.endpoints;

import edu.rutmiit.demo.flightapicontract.dto.AirportRequest;
import edu.rutmiit.demo.flightapicontract.dto.AirportResponse;
import edu.rutmiit.demo.flightapicontract.dto.StatusResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "airports", description = "API для работы с аэропортами")
@RequestMapping("/api/airports")
public interface AirportApi {

    @Operation(summary = "Получить все аэропорты")
    @ApiResponse(responseCode = "200", description = "Список аэропортов")
    @GetMapping
    CollectionModel<EntityModel<AirportResponse>> getAllAirports();


    @Operation(summary = "Получить аэропорт по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Аэропорт найден"),
            @ApiResponse(responseCode = "404", description = "Аэропорт не найден",
                    content = @Content(schema = @Schema(implementation = StatusResponse.class)))
    })
    @GetMapping("/{id}")
    EntityModel<AirportResponse> getAirportById(@PathVariable Long id);

    @Operation(summary = "Создать новый аэропорт")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Аэропорт успешно создан"),
            @ApiResponse(responseCode = "400", description = "Невалидный запрос",
                    content = @Content(schema = @Schema(implementation = StatusResponse.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<AirportResponse>> createAirport(@RequestBody @Valid AirportRequest request);

    @Operation(summary = "Обновить аэропорт")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Аэропорт обновлен"),
            @ApiResponse(responseCode = "404", description = "Аэропорт не найден",
                    content = @Content(schema = @Schema(implementation = StatusResponse.class)))
    })
    @PutMapping("/{id}")
    EntityModel<AirportResponse> updateAirport(@PathVariable Long id, @RequestBody @Valid AirportRequest request);

    @Operation(summary = "Удалить аэропорт")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Аэропорт удален"),
            @ApiResponse(responseCode = "404", description = "Аэропорт не найден")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteAirport(@PathVariable Long id);
}