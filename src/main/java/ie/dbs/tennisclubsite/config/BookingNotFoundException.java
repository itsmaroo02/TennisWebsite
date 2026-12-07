package ie.dbs.tennisclubsite.config;

// Custom exception handler for when a booking cannot be found

public class BookingNotFoundException extends RuntimeException {

    public BookingNotFoundException(Long id) {
        super("Booking not found with ID: " + id);
    }

}
