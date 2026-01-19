package edu.rutmiit.demo.flightapicontract.dto;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;
import java.time.LocalDateTime;
import java.util.Objects;

@Relation(collectionRelation = "flights", itemRelation = "flight")
public class FlightResponse extends RepresentationModel<FlightResponse> {
    private final Long id;
    private final String flightNumber;
    private final AirportResponse departureAirport;
    private final AirportResponse arrivalAirport;
    private final LocalDateTime departureTime;
    private final LocalDateTime arrivalTime;

    public FlightResponse(Long id, String flightNumber, AirportResponse departureAirport,
                          AirportResponse arrivalAirport, LocalDateTime departureTime,
                          LocalDateTime arrivalTime) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.departureAirport = departureAirport;
        this.arrivalAirport = arrivalAirport;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
    }

    public Long getId() {
        return id;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public AirportResponse getDepartureAirport() {
        return departureAirport;
    }

    public AirportResponse getArrivalAirport() {
        return arrivalAirport;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public static FlightResponse of(Long id, String flightNumber, AirportResponse departureAirport,
                                    AirportResponse arrivalAirport, LocalDateTime departureTime,
                                    LocalDateTime arrivalTime) {
        return new FlightResponse(id, flightNumber, departureAirport, arrivalAirport, departureTime, arrivalTime);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FlightResponse that = (FlightResponse) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(flightNumber, that.flightNumber) &&
                Objects.equals(departureAirport, that.departureAirport) &&
                Objects.equals(arrivalAirport, that.arrivalAirport) &&
                Objects.equals(departureTime, that.departureTime) &&
                Objects.equals(arrivalTime, that.arrivalTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id, flightNumber, departureAirport,
                arrivalAirport, departureTime, arrivalTime);
    }

    @Override
    public String toString() {
        return "FlightResponse{" +
                "id=" + id +
                ", flightNumber='" + flightNumber + '\'' +
                ", departureAirport=" + departureAirport +
                ", arrivalAirport=" + arrivalAirport +
                ", departureTime=" + departureTime +
                ", arrivalTime=" + arrivalTime +
                '}';
    }
}