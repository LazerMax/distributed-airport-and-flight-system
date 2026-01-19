package edu.rutmiit.demo.airportdemorest.graphql;

import com.netflix.graphql.dgs.*;
import edu.rutmiit.demo.airportdemorest.service.AirportService;
import edu.rutmiit.demo.flightapicontract.dto.AirportRequest;
import edu.rutmiit.demo.flightapicontract.dto.AirportResponse;
import edu.rutmiit.demo.flightapicontract.dto.PagedResponse;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Map;

@DgsComponent
public class AirportDataFetcher {

    private final AirportService airportService;

    public AirportDataFetcher(AirportService airportService) {
        this.airportService = airportService;
    }

    @DgsQuery
    public List<AirportResponse> airports() {
        return airportService.findAll();
    }

    @DgsQuery
    public AirportResponse airportById(@InputArgument String id) {
        return airportService.findById(Long.parseLong(id));
    }

    @DgsQuery
    public List<AirportResponse> airportsByCode(@InputArgument String code) {
        return airportService.findByCode(code);
    }

    @DgsQuery
    public PagedResponse<AirportResponse> airportsPage(
            @InputArgument Integer page,
            @InputArgument Integer size) {
        return airportService.findAllWithPagination(
                PageRequest.of(page != null ? page : 0, size != null ? size : 10)
        );
    }

    @DgsMutation
    public AirportResponse createAirport(@InputArgument("input") Map<String, String> input) {
        AirportRequest request = new AirportRequest(
                input.get("name"),
                input.get("code")
        );
        return airportService.create(request);
    }

    @DgsMutation
    public AirportResponse updateAirport(
            @InputArgument String id,
            @InputArgument("input") Map<String, String> input) {
        AirportRequest request = new AirportRequest(
                input.get("name"),
                input.get("code")
        );
        return airportService.update(Long.parseLong(id), request);
    }

    @DgsMutation
    public Boolean deleteAirport(@InputArgument String id) {
        airportService.delete(Long.parseLong(id));
        return true;
    }

    @DgsData(parentType = "Airport", field = "departureFlights")
    public List<Object> departureFlights(DgsDataFetchingEnvironment dfe) {
        AirportResponse airport = dfe.getSource();
        return List.of();
    }

    @DgsData(parentType = "Airport", field = "arrivalFlights")
    public List<Object> arrivalFlights(DgsDataFetchingEnvironment dfe) {
        AirportResponse airport = dfe.getSource();
        return List.of();
    }
}