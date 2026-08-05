package bcu.cmp5332.bookingsystem.main;

import bcu.cmp5332.bookingsystem.commands.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDateTime;

public class CommandParser {

    public static Command parse(String line, BufferedReader reader) throws IOException, FlightBookingSystemException {
        String[] parts = line.split(" ", 2);
        String cmd = parts[0].toLowerCase();

        switch (cmd) {
            case "addflight":
                System.out.print("Enter flight number: ");
                String flightNumber = reader.readLine().trim();
                System.out.print("Enter origin: ");
                String origin = reader.readLine().trim();
                System.out.print("Enter destination: ");
                String destination = reader.readLine().trim();
                System.out.print("Enter departure date and time (yyyy-MM-ddTHH:mm): ");
                LocalDateTime departureDateTime = LocalDateTime.parse(reader.readLine().trim());
                System.out.print("Enter capacity: ");
                int capacity = Integer.parseInt(reader.readLine().trim());
                System.out.print("Enter price: ");
                double price = Double.parseDouble(reader.readLine().trim());
                return new AddFlight(flightNumber, origin, destination, departureDateTime, capacity, price);

            case "addcustomer":
                System.out.print("Enter customer name: ");
                String name = reader.readLine().trim();
                System.out.print("Enter customer phone: ");
                String phone = reader.readLine().trim();
                System.out.print("Enter customer email: ");
                String email = reader.readLine().trim();
                return new AddCustomer(name, phone, email);

            case "listflights":
                return new ListFlights();

            case "listcustomers":
                return new ListCustomers();

            case "showflight":
                int flightId = Integer.parseInt(parts[1]);
                return new ShowFlight(flightId);

            case "showcustomer":
                int customerId = Integer.parseInt(parts[1]);
                return new ShowCustomer(customerId);

            case "addbooking":
                String[] bookingParts = parts[1].split(" ");
                int bookingCustomerId = Integer.parseInt(bookingParts[0]);
                int bookingFlightId = Integer.parseInt(bookingParts[1]);
                return new AddBooking(bookingCustomerId, bookingFlightId);

            case "cancelbooking":
                String[] cancelParts = parts[1].split(" ");
                int cancelCustomerId = Integer.parseInt(cancelParts[0]);
                int cancelFlightId = Integer.parseInt(cancelParts[1]);
                return new CancelBooking(cancelCustomerId, cancelFlightId);

            case "help":
                return new Help();

            default:
                throw new FlightBookingSystemException("Unknown command: " + cmd);
        }
    }
}
