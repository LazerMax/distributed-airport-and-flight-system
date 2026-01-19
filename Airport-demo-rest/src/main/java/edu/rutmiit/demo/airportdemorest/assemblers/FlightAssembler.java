package edu.rutmiit.demo.airportdemorest.assemblers;

import edu.rutmiit.demo.airportdemorest.controllers.FlightController;
import edu.rutmiit.demo.flightapicontract.dto.FlightResponse;
import org.springframework.data.domain.Page;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class FlightAssembler implements RepresentationModelAssembler<FlightResponse, EntityModel<FlightResponse>> {

    @Override
    public EntityModel<FlightResponse> toModel(FlightResponse flight) {
        return EntityModel.of(flight,
                linkTo(methodOn(FlightController.class).getFlightById(flight.getId())).withSelfRel(),
                linkTo(methodOn(FlightController.class).getAllFlights(null, null, 0, 10)).withRel("flights"),
                linkTo(methodOn(FlightController.class).updateFlight(flight.getId(), null)).withRel("update"),
                linkTo(methodOn(FlightController.class).getAllFlights(flight.getDepartureAirport().getId(), null, 0, 10)).withRel("departure-flights"),
                linkTo(methodOn(FlightController.class).getAllFlights(null, flight.getArrivalAirport().getId(), 0, 10)).withRel("arrival-flights")
        );
    }

    public PagedModel<EntityModel<FlightResponse>> toPagedModel(Page<FlightResponse> flightsPage) {
        var pageMetadata = new PagedModel.PageMetadata(
                flightsPage.getSize(),
                flightsPage.getNumber(),
                flightsPage.getTotalElements(),
                flightsPage.getTotalPages()
        );

        var content = flightsPage.getContent().stream()
                .map(this::toModel)
                .toList();

        return PagedModel.of(content, pageMetadata,
                linkTo(methodOn(FlightController.class).getAllFlights(null, null, 0, 10)).withSelfRel()
        );
    }
}