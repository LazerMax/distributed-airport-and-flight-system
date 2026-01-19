package edu.rutmiit.demo.flightapicontract.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateFlightRequest(
        @NotBlank(message = "Номер рейса не может быть пустым")
        String flightNumber,

        @NotNull(message = "ID аэропорта вылета не может быть пустым")
        Long departureAirportId,

        @NotNull(message = "ID аэропорта прилёта не может быть пустым")
        Long arrivalAirportId
) {

    @JsonCreator
    public UpdateFlightRequest(
            @JsonProperty("flightNumber")
            @NotBlank(message = "Номер рейса не может быть пустым")
            String flightNumber,

            @JsonProperty("departureAirportId")
            @NotNull(message = "ID аэропорта вылета не может быть пустым")
            Long departureAirportId,

            @JsonProperty("arrivalAirportId")
            @NotNull(message = "ID аэропорта прилёта не может быть пустым")
            Long arrivalAirportId
    ) {
        this.flightNumber = flightNumber;
        this.departureAirportId = departureAirportId;
        this.arrivalAirportId = arrivalAirportId;
    }
}