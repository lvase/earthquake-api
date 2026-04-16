package mk.earthquake.api.exception;

public class EarthquakeNotFoundException extends RuntimeException {

    public EarthquakeNotFoundException(Long id) {
        super("Earthquake with id %d was not found".formatted(id));
    }
}

