package bcu.cmp5332.bookingsystem.data;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Booking;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

import java.io.*;
import java.util.Locale;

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
                    String[] parts = line.split("::", -1);
                    if (parts.length < 4 || parts.length > 5) {
                        throw new FlightBookingSystemException("Invalid booking data format.");
                    }
                    int bookingId = Integer.parseInt(parts[0].trim());
                    int customerId = Integer.parseInt(parts[1].trim());
                    int outboundFlightId = Integer.parseInt(parts[2].trim());
                    int returnFlightId = !parts[3].trim().isEmpty() ? Integer.parseInt(parts[3].trim()) : -1;
                    boolean isCanceled = false;
                    if (parts.length == 5) {
                        String status = parts[4].trim();
                        if (!status.equalsIgnoreCase("true") && !status.equalsIgnoreCase("false")) {
                            throw new FlightBookingSystemException("Invalid booking cancellation status.");
                        }
                        isCanceled = Boolean.parseBoolean(status);
                    }

                    Customer customer = fbs.getCustomerById(customerId);
                    Flight outboundFlight = fbs.getFlightById(outboundFlightId);
                    Flight returnFlight = returnFlightId != -1 ? fbs.getFlightById(returnFlightId) : null;

                    Booking booking = new Booking(bookingId, customer, outboundFlight, returnFlight);
                    booking.setCanceled(isCanceled);
                    fbs.addBooking(booking);
                } catch (NumberFormatException ex) {
                    throw new FlightBookingSystemException("Invalid booking ID in data file.");
                }
            }
        }
    }


    @Override
    public void storeData(FlightBookingSystem fbs) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RESOURCE))) {
            for (Booking booking : fbs.getBookings()) {
                writer.write(String.format(Locale.ROOT, "%d::%d::%d::%s::%b\n",
                        booking.getId(),
                        booking.getCustomer().getId(),
                        booking.getOutboundFlight().getId(),
                        booking.getReturnFlight() != null ? booking.getReturnFlight().getId() : "",
                        booking.isCanceled()));
            }
        }
    }
}
