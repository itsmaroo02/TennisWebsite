package ie.dbs.tennisclubsite.config;

// Custom exception handler for when a coach cannot be found

public class CoachNotFoundException extends RuntimeException {

    public CoachNotFoundException(Long id) {
        super("Coach not found with ID: " + id);
    }

}
