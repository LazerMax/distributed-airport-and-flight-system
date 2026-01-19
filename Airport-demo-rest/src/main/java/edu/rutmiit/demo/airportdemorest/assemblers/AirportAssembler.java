package edu.rutmiit.demo.airportdemorest.assemblers;

import edu.rutmiit.demo.airportdemorest.controllers.AirportController;

import edu.rutmiit.demo.flightapicontract.dto.AirportResponse;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class AirportAssembler implements RepresentationModelAssembler<AirportResponse, EntityModel<AirportResponse>> {

    @Override
    public EntityModel<AirportResponse> toModel(AirportResponse airport) {
        return EntityModel.of(airport,
                linkTo(methodOn(AirportController.class).getAirportById(airport.getId())).withSelfRel(),
                linkTo(methodOn(AirportController.class).getAllAirports()).withRel("airports"),
                linkTo(methodOn(AirportController.class).updateAirport(airport.getId(), null)).withRel("update")
        );
    }

    @Override
    public CollectionModel<EntityModel<AirportResponse>> toCollectionModel(Iterable<? extends AirportResponse> entities) {
        CollectionModel<EntityModel<AirportResponse>> collectionModel =
                RepresentationModelAssembler.super.toCollectionModel(entities);
        collectionModel.add(linkTo(methodOn(AirportController.class).getAllAirports()).withSelfRel());
        return collectionModel;
    }
}