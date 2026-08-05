package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Booking;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;
import bcu.cmp5332.bookingsystem.data.FlightBookingSystemData;

public class AddBooking implements Command {

    private final int customerId;
    private final int flightId;

    public AddBooking(int customerId, int flightId) {
        this.customerId = customerId;
        this.flightId = flightId;
    }

    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        Customer customer = flightBookingSystem.getCustomerById(customerId);
        Flight flight = flightBookingSystem.getFlightById(flightId);

        if (flight.isFull()) {
            throw new FlightBookingSystemException("Cannot book flight: capacity is full.");
        }

        Booking booking = new Booking(flightBookingSystem.getBookings().size() + 1, customer, flight, null);
        flight.addPassenger(customer);
        flightBookingSystem.addBooking(booking);

        // Persist changes
        try {
            FlightBookingSystemData.store(flightBookingSystem);
        } catch (Exception e) {
            throw new FlightBookingSystemException("Error saving data: " + e.getMessage());
        }

        System.out.println("Booking added successfully for customer: " + customer.getName() + " on flight: " + flight.getFlightNumber());
    }
}
