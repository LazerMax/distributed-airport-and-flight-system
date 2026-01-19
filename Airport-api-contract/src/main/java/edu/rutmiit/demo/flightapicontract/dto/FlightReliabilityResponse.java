package edu.rutmiit.demo.flightapicontract.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ответ с оценкой надежности рейса")
public class FlightReliabilityResponse {

    @Schema(description = "ID рейса", example = "123")
    private Long flightId;

    @Schema(description = "Код авиакомпании", example = "SU")
    private String airlineCode;

    @Schema(description = "Тип самолета", example = "A350")
    private String aircraftType;

    @Schema(description = "Сообщение об ошибке (если есть)")
    private String errorMessage;

    @Schema(
            description = "Оценка надежности в процентах",
            example = "95",
            minimum = "0",
            maximum = "100"
    )
    private Integer reliabilityScore;

    @Schema(
            description = "Вердикт надежности",
            example = "RELIABLE",
            allowableValues = {"RELIABLE", "NEUTRAL", "UNRELIABLE"}
    )
    private String verdict;

    @Schema(
            description = "Детали расчета",
            example = "Airline 'SU' base score: 85, Aircraft 'A350' bonus: 10, Total: 95"
    )
    private String details;

    @Schema(
            description = "Рекомендация для пассажиров",
            example = "Высокая надежность. Рекомендуется к выбору. Низкая вероятность задержек и отмен."
    )
    private String recommendation;

    @Schema(
            description = "Источник данных",
            example = "gRPC_SERVICE",
            allowableValues = {"gRPC_SERVICE", "FALLBACK_CALCULATION"}
    )
    private String dataSource;

    public FlightReliabilityResponse() {
    }

    public FlightReliabilityResponse(Long flightId, String airlineCode, String aircraftType,
                                     Integer reliabilityScore, String verdict, String details,
                                     String recommendation, String dataSource) {
        this.flightId = flightId;
        this.airlineCode = airlineCode;
        this.aircraftType = aircraftType;
        this.reliabilityScore = reliabilityScore;
        this.verdict = verdict;
        this.details = details;
        this.recommendation = recommendation;
        this.dataSource = dataSource;
    }

    // Геттеры и сеттеры
    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public String getAirlineCode() {
        return airlineCode;
    }

    public void setAirlineCode(String airlineCode) {
        this.airlineCode = airlineCode;
    }

    public String getAircraftType() {
        return aircraftType;
    }

    public void setAircraftType(String aircraftType) {
        this.aircraftType = aircraftType;
    }

    public Integer getReliabilityScore() {
        return reliabilityScore;
    }

    public void setReliabilityScore(Integer reliabilityScore) {
        this.reliabilityScore = reliabilityScore;
    }

    public String getVerdict() {
        return verdict;
    }

    public void setVerdict(String verdict) {
        this.verdict = verdict;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    // equals, hashCode, toString (опционально)
    @Override
    public String toString() {
        return "FlightReliabilityResponse{" +
                "flightId=" + flightId +
                ", airlineCode='" + airlineCode + '\'' +
                ", aircraftType='" + aircraftType + '\'' +
                ", reliabilityScore=" + reliabilityScore +
                ", verdict='" + verdict + '\'' +
                ", details='" + details + '\'' +
                ", recommendation='" + recommendation + '\'' +
                ", dataSource='" + dataSource + '\'' +
                '}';
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}