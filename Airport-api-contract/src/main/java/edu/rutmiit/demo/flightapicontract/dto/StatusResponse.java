package edu.rutmiit.demo.flightapicontract.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record StatusResponse(String status, String error) {
    public StatusResponse(String status, String error) {
        this.status = status;
        this.error = error;
    }

    public String status() {
        return this.status;
    }

    public String error() {
        return this.error;
    }
}

