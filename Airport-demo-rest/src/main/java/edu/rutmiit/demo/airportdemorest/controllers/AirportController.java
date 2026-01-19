package edu.rutmiit.demo.airportdemorest.controllers;

import edu.rutmiit.demo.airportdemorest.assemblers.AirportAssembler;
import edu.rutmiit.demo.airportdemorest.service.AirportService;
import edu.rutmiit.demo.flightapicontract.dto.AirportRequest;
import edu.rutmiit.demo.flightapicontract.dto.AirportResponse;
import edu.rutmiit.demo.flightapicontract.endpoints.AirportApi;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AirportController implements AirportApi {

    private final AirportService airportService;
    private final AirportAssembler airportAssembler;

    public AirportController(AirportService airportService, AirportAssembler airportAssembler) {
        this.airportService = airportService;
        this.airportAssembler = airportAssembler;
    }

    @Override
    public CollectionModel<EntityModel<AirportResponse>> getAllAirports() {
        var airports = airportService.findAll();
        return airportAssembler.toCollectionModel(airports);
    }

    @Override
    public EntityModel<AirportResponse> getAirportById(@PathVariable Long id) {
        AirportResponse airport = airportService.findById(id);
        return airportAssembler.toModel(airport);
    }

    @Override
    public ResponseEntity<EntityModel<AirportResponse>> createAirport(@RequestBody @Valid AirportRequest request) {
        AirportResponse createdAirport = airportService.create(request);
        EntityModel<AirportResponse> entityModel = airportAssembler.toModel(createdAirport);
        return ResponseEntity.status(HttpStatus.CREATED).body(entityModel);
    }

    @Override
    public EntityModel<AirportResponse> updateAirport(@PathVariable Long id, @RequestBody @Valid AirportRequest request) {
        AirportResponse updatedAirport = airportService.update(id, request);
        return airportAssembler.toModel(updatedAirport);
    }

    @Override
    public void deleteAirport(@PathVariable Long id) {
        airportService.delete(id);
    }
}