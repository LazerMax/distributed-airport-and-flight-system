package grpc.demo;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class FlightAnalyticsServiceImpl
        extends FlightAnalyticsServiceGrpc.FlightAnalyticsServiceImplBase {

    @Override
    public void calculateFlightReliability(
            FlightReliabilityRequest request,
            StreamObserver<FlightReliabilityResponse> responseObserver) {

        String airlineCode = request.getAirlineCode();

        String aircraftType = !request.getAircraftType().isEmpty()
                ? request.getAircraftType()
                : "UNKNOWN";

        System.out.println("Processing flight reliability for: " +
                request.getFlightId() +
                ", airline: " + airlineCode +
                ", aircraft: " + aircraftType);

        int score = calculateReliabilityScore(airlineCode, aircraftType);
        String verdict = getVerdict(score);
        String details = generateDetails(airlineCode, aircraftType, score);
        String recommendation = getRecommendation(verdict);

        FlightReliabilityResponse response = FlightReliabilityResponse.newBuilder()
                .setFlightId(request.getFlightId())
                .setReliabilityScore(score)
                .setVerdict(verdict)
                .setDetails(details)
                .setRecommendation(recommendation)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    private int calculateReliabilityScore(String airlineCode, String aircraftType) {
        int baseScore = getAirlineBaseScore(airlineCode);
        int equipmentBonus = getAircraftBonus(aircraftType);

        int totalScore = baseScore + equipmentBonus;
        return Math.max(0, Math.min(100, totalScore));
    }

    private int getAirlineBaseScore(String airlineCode) {
        String code = airlineCode.toUpperCase();

        switch (code) {
            case "SU":
            case "AFL":
                return 85;
            case "S7":
                return 80;
            case "UT":
                return 75;
            case "U6":
                return 70;
            case "5N":
                return 68;
            case "DP":
                return 65;
            case "FV":
                return 72;
            case "N4":
                return 60;
            default:
                int hash = code.hashCode();
                return 60 + Math.abs(hash % 25);
        }
    }

    private int getAircraftBonus(String aircraftType) {
        String type = aircraftType.toUpperCase();

        switch (type) {
            case "A350":
            case "B787":
                return 10;
            case "A320NEO":
            case "B737MAX":
                return 8;
            case "A330":
            case "B777":
            case "B767":
                return 7;
            case "A320":
            case "B737":
                return 5;
            case "SSJ100":
            case "CRJ900":
                return 3;
            case "AN24":
            case "TU154":
                return -5;
            case "UNKNOWN":
            case "":
                return 0;
            default:
                return 2;
        }
    }

    private String getVerdict(int score) {
        if (score >= 80) {
            return "RELIABLE";
        } else if (score >= 60) {
            return "NEUTRAL";
        } else {
            return "UNRELIABLE";
        }
    }

    private String generateDetails(String airlineCode, String aircraftType, int score) {
        int baseScore = getAirlineBaseScore(airlineCode);
        int bonus = getAircraftBonus(aircraftType);

        return String.format(
                "Airline '%s' base score: %d, " +
                        "Aircraft '%s' bonus: %d, " +
                        "Total: %d",
                airlineCode, baseScore,
                aircraftType, bonus,
                score
        );
    }

    private String getRecommendation(String verdict) {
        switch (verdict) {
            case "RELIABLE":
                return "Высокая надежность. Рекомендуется к выбору. Низкая вероятность задержек и отмен.";
            case "NEUTRAL":
                return "Средняя надежность. Можно рассмотреть этот рейс, но проверьте альтернативные варианты. Вероятность задержек: средняя.";
            case "UNRELIABLE":
                return "Низкая надежность. Рекомендуется рассмотреть другие рейсы. Высокая вероятность задержек или отмен.";
            default:
                return "Недостаточно данных для точной рекомендации.";
        }
    }
}