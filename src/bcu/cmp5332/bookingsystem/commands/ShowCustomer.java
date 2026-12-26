package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

public class ShowCustomer implements Command {

    private final int customerId;

    public ShowCustomer(int customerId) {
        this.customerId = customerId;
    }

    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        Customer customer = flightBookingSystem.getCustomerById(customerId);

        System.out.println("Customer Details:");
        System.out.println("ID: " + customer.getId());
        System.out.println("Name: " + customer.getName());
        System.out.println("Phone: " + customer.getPhone());
        System.out.println("Email: " + customer.getEmail());

        if (customer.getBookings().isEmpty()) {
            System.out.println("No bookings available for this customer.");
        } else {
            System.out.println("Bookings:");
            customer.getBookings().forEach(booking -> {
                System.out.println("- Booking ID: " + booking.getId() + " | Flight: " + booking.getOutboundFlight().getFlightNumber()
                        + (booking.getReturnFlight() == null ? "" : " | Return: " + booking.getReturnFlight().getFlightNumber())
                        + " | Status: " + (booking.isCanceled() ? "Canceled" : "Active"));
            });
        }
    }
}
