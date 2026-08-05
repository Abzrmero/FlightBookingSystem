package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

import java.time.LocalDateTime;

public class AddFlight implements Command {

    private final String flightNumber;
    private final String origin;
    private final String destination;
    private final LocalDateTime departureDateTime;
    private final int capacity;
    private final double price;

    public AddFlight(String flightNumber, String origin, String destination, LocalDateTime departureDateTime, int capacity, double price) {
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departureDateTime = departureDateTime;
        this.capacity = capacity;
        this.price = price;
    }

    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        int id = flightBookingSystem.getFlights().size() + 1; // Generate a unique ID
        flightBookingSystem.addFlight(id, flightNumber, origin, destination, departureDateTime, capacity, price);
        System.out.println("Flight added: " + flightNumber + " from " + origin + " to " + destination);
    }
}
