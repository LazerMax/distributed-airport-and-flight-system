package edu.rutmiit.demo.flightapicontract.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record AirportRequest(
        @NotBlank(message = "Название аэропорта не может быть пустым")
        String name,

        @NotBlank(message = "Код аэропорта не может быть пустым")
        String code
) {

    @JsonCreator
    public AirportRequest(
            @JsonProperty("name")
            @NotBlank(message = "Название аэропорта не может быть пустым")
            String name,

            @JsonProperty("code")
            @NotBlank(message = "Код аэропорта не может быть пустым")
            String code
    ) {
        this.name = name;
        this.code = code;
    }
}