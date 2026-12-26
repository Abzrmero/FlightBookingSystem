package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;
import bcu.cmp5332.bookingsystem.model.Customer;

import java.io.BufferedReader;
import java.io.IOException;

public class AddCustomer implements Command {

    private final String name;
    private final String phone;
    private final String email;

    public AddCustomer(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        int id = flightBookingSystem.getCustomers().stream().mapToInt(Customer::getId).max().orElse(0) + 1;
        flightBookingSystem.addCustomer(id, name, phone, email);
        System.out.println("Customer added: " + name);
    }

    public static AddCustomer createFromInput(BufferedReader reader) throws IOException {
        System.out.print("Enter customer name: ");
        String name = reader.readLine();
        System.out.print("Enter customer phone: ");
        String phone = reader.readLine();
        System.out.print("Enter customer email: ");
        String email = reader.readLine();
        return new AddCustomer(name, phone, email);
    }
}
