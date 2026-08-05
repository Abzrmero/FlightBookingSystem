package bcu.cmp5332.bookingsystem.data;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Booking;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

import java.io.*;

public class BookingDataManager implements DataManager {

    private static final String RESOURCE = "resources/data/bookings.txt";

    @Override
    public void loadData(FlightBookingSystem fbs) throws IOException, FlightBookingSystemException {
        try (BufferedReader reader = new BufferedReader(new FileReader(RESOURCE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue; // Skip empty lines
                }
                try {
                    String[] parts = line.split("::");
                    if (parts.length < 4) {
                        throw new ArrayIndexOutOfBoundsException("Insufficient fields in booking entry.");
                    }
                    int bookingId = Integer.parseInt(parts[0].trim());
                    int customerId = Integer.parseInt(parts[1].trim());
                    int outboundFlightId = Integer.parseInt(parts[2].trim());
                    int returnFlightId = parts.length > 3 && !parts[3].isEmpty() ? Integer.parseInt(parts[3].trim()) : -1;
                    boolean isCanceled = parts.length > 4 && Boolean.parseBoolean(parts[4].trim());

                    // Get customer and flights
                    Customer customer;
                    try {
                        customer = fbs.getCustomerById(customerId);
                    } catch (FlightBookingSystemException ex) {
                        System.err.println("Skipping booking due to missing customer ID: " + customerId);
                        continue;
                    }
                    Flight outboundFlight = fbs.getFlightById(outboundFlightId);
                    Flight returnFlight = returnFlightId != -1 ? fbs.getFlightById(returnFlightId) : null;

                    Booking booking = new Booking(bookingId, customer, outboundFlight, returnFlight);
                    booking.setCanceled(isCanceled);
                    fbs.addBooking(booking);
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException ex) {
                    System.err.println("Skipping malformed booking entry: " + line);
                }
            }
        }
    }


    @Override
    public void storeData(FlightBookingSystem fbs) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RESOURCE))) {
            for (Booking booking : fbs.getBookings()) {
                writer.write(String.format("%d::%d::%d::%s::%b\n",
                        booking.getId(),
                        booking.getCustomer().getId(),
                        booking.getOutboundFlight().getId(),
                        booking.getReturnFlight() != null ? booking.getReturnFlight().getId() : "",
                        booking.isCanceled()));
            }
        }
    }
}
