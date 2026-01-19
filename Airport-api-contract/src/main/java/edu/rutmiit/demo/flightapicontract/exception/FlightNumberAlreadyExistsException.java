package edu.rutmiit.demo.flightapicontract.exception;

public class FlightNumberAlreadyExistsException extends RuntimeException {
    public FlightNumberAlreadyExistsException(String flightNumber) {
        super("Flight with number=" + flightNumber + " already exists");
    }
}