package edu.rutmiit.demo.airportdemorest.graphql;

import com.netflix.graphql.dgs.*;
import edu.rutmiit.demo.airportdemorest.service.FlightService;
import edu.rutmiit.demo.flightapicontract.dto.*;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Map;

@DgsComponent
public class FlightDataFetcher {

    private final FlightService flightService;

    public FlightDataFetcher(FlightService flightService) {
        this.flightService = flightService;
    }

    @DgsMutation
    public Map<String, Object> rateFlightReliability(
            @InputArgument Long flightId,
            @InputArgument String airlineCode,
            @InputArgument String aircraftType) {

        return Map.of(
                "flightId", flightId,
                "airlineCode", airlineCode,
                "aircraftType", aircraftType != null ? aircraftType : "UNKNOWN",
                "reliabilityScore", 85,
                "verdict", "RELIABLE",
                "message", "Flight reliability calculation requested (simulated)",
                "details", "Для реального расчета используйте REST endpoint /api/flights/{id}/rate"
        );
    }

    @DgsQuery
    public List<FlightResponse> flights() {
        return flightService.findAll();
    }

    @DgsQuery
    public FlightResponse flightById(@InputArgument String id) {
        return flightService.findById(Long.parseLong(id));
    }

    @DgsQuery
    public List<FlightResponse> flightsByDepartureAirport(@InputArgument String departureAirportId) {
        return flightService.findByDepartureAirportId(Long.parseLong(departureAirportId));
    }

    @DgsQuery
    public List<FlightResponse> flightsByArrivalAirport(@InputArgument String arrivalAirportId) {
        return flightService.findByArrivalAirportId(Long.parseLong(arrivalAirportId));
    }

    @DgsQuery
    public PagedResponse<FlightResponse> flightsPage(
            @InputArgument String departureAirportId,
            @InputArgument String arrivalAirportId,
            @InputArgument Integer page,
            @InputArgument Integer size) {

        Long depId = departureAirportId != null ? Long.parseLong(departureAirportId) : null;
        Long arrId = arrivalAirportId != null ? Long.parseLong(arrivalAirportId) : null;

        return flightService.findAllWithFiltersPaginated(
                depId,
                arrId,
                PageRequest.of(page != null ? page : 0, size != null ? size : 10)
        );
    }

    @DgsMutation
    public FlightResponse createFlight(@InputArgument("input") Map<String, Object> input) {
        FlightRequest request = new FlightRequest(
                (String) input.get("flightNumber"),
                Long.parseLong(input.get("departureAirportId").toString()),
                Long.parseLong(input.get("arrivalAirportId").toString())
        );
        return flightService.create(request);
    }

    @DgsMutation
    public FlightResponse updateFlight(
            @InputArgument String id,
            @InputArgument("input") Map<String, Object> input) {
        UpdateFlightRequest request = new UpdateFlightRequest(
                (String) input.get("flightNumber"),
                Long.parseLong(input.get("departureAirportId").toString()),
                Long.parseLong(input.get("arrivalAirportId").toString())
        );
        return flightService.update(Long.parseLong(id), request);
    }

    @DgsMutation
    public Boolean deleteFlight(@InputArgument String id) {
        flightService.delete(Long.parseLong(id));
        return true;
    }

    @DgsData(parentType = "Flight", field = "departureAirport")
    public AirportResponse departureAirport(DataFetchingEnvironment dfe) {
        FlightResponse flight = dfe.getSource();
        return flight.getDepartureAirport();
    }

    @DgsData(parentType = "Flight", field = "arrivalAirport")
    public AirportResponse arrivalAirport(DataFetchingEnvironment dfe) {
        FlightResponse flight = dfe.getSource();
        return flight.getArrivalAirport();
    }
}