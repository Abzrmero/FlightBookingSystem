package bcu.cmp5332.bookingsystem.main;

public class FlightBookingSystemException extends Exception {
    private static final long serialVersionUID = 1L; // Added serialVersionUID

    public FlightBookingSystemException(String message) {
        super(message);
    }
}
