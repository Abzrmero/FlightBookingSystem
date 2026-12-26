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

        int id = flightBookingSystem.getBookings().stream().mapToInt(Booking::getId).max().orElse(0) + 1;
        Booking booking = new Booking(id, customer, flight, null);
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
