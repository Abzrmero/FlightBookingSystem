package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Booking;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;
import bcu.cmp5332.bookingsystem.data.FlightBookingSystemData;

public class CancelBooking implements Command {

    private final int customerId;
    private final int flightId;

    public CancelBooking(int customerId, int flightId) {
        this.customerId = customerId;
        this.flightId = flightId;
    }

    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        Customer customer = flightBookingSystem.getCustomerById(customerId);
        Booking booking = flightBookingSystem.getBooking(customerId, flightId);

        if (booking == null || booking.isCanceled()) {
            throw new FlightBookingSystemException("No active booking found for cancellation.");
        }

        booking.setCanceled(true);
        booking.getOutboundFlight().removePassenger(customer);

        // Persist changes
        try {
            FlightBookingSystemData.store(flightBookingSystem);
        } catch (Exception e) {
            throw new FlightBookingSystemException("Error saving data: " + e.getMessage());
        }

        System.out.println("Booking canceled successfully for customer: " + customer.getName());
    }
}
