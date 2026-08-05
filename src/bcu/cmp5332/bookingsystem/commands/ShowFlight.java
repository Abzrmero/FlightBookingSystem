package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

public class ShowFlight implements Command {

    private final int flightId;

    public ShowFlight(int flightId) {
        this.flightId = flightId;
    }

    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        Flight flight = flightBookingSystem.getFlightById(flightId);

        // Print flight details
        System.out.println("=== Flight Details ===");
        System.out.printf("ID: %d%n", flight.getId());
        System.out.printf("Flight Number: %s%n", flight.getFlightNumber());
        System.out.printf("Origin: %s%n", flight.getOrigin());
        System.out.printf("Destination: %s%n", flight.getDestination());
        System.out.printf("Departure Date/Time: %s%n", flight.getDepartureDateTime());
        System.out.printf("Capacity: %d%n", flight.getCapacity());
        System.out.printf("Price: %.2f%n", flight.getPrice());
        System.out.println("=======================");
    }
}
