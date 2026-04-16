package mk.earthquake.api.exception;

public class InvalidEarthquakePayloadException extends RuntimeException {

    public InvalidEarthquakePayloadException(String message) {
        super(message);
    }
}

