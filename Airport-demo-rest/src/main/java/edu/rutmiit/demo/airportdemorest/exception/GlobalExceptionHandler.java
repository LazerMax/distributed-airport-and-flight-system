package edu.rutmiit.demo.airportdemorest.exception;

import edu.rutmiit.demo.flightapicontract.dto.StatusResponse;
import edu.rutmiit.demo.flightapicontract.exception.FlightNumberAlreadyExistsException;
import edu.rutmiit.demo.flightapicontract.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {
    public GlobalExceptionHandler() {
    }

    @ExceptionHandler({ResourceNotFoundException.class})
    public ResponseEntity<StatusResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new StatusResponse("error", ex.getMessage()));
    }

    @ExceptionHandler({FlightNumberAlreadyExistsException.class})
    public ResponseEntity<StatusResponse> handleFlightNumberAlreadyExists(FlightNumberAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new StatusResponse("error", ex.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class})
    public ResponseEntity<StatusResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        String errorMessage = (String)ex.getBindingResult().getFieldErrors().stream().map((fieldError) -> {
            String var10000 = fieldError.getField();
            return var10000 + ": " + fieldError.getDefaultMessage();
        }).collect(Collectors.joining("; "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new StatusResponse("error", errorMessage));
    }

    @ExceptionHandler({Exception.class})
    public ResponseEntity<StatusResponse> handleAllExceptions(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new StatusResponse("error", "An unexpected error occurred: " + ex.getMessage()));
    }
}