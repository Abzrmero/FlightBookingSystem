package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

public class ListCustomers implements Command {

    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        if (flightBookingSystem.getCustomers().isEmpty()) {
            System.out.println("No customers available.");
        } else {
            System.out.println("Customer List:");
            for (Customer customer : flightBookingSystem.getCustomers()) {
                System.out.println(customer.getId() + "::" + customer.getName() + "::" + customer.getPhone() + "::" + customer.getEmail());
            }
        }
    }
}
