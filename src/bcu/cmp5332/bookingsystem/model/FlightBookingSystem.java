package bcu.cmp5332.bookingsystem.model;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class FlightBookingSystem {

    private final List<Booking> bookings = new ArrayList<>();
    private final List<Flight> flights = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();

    // --- Customer Methods ---
    public List<Customer> getCustomers() {
        return new ArrayList<>(customers); // Return a copy to preserve encapsulation
    }

    public void addCustomer(int id, String name, String phone, String email) throws FlightBookingSystemException {
        if (customers.stream().anyMatch(c -> c.getId() == id)) {
            throw new FlightBookingSystemException("A customer with the same ID already exists.");
        }
        if (id <= 0 || invalidField(name) || invalidField(phone) || invalidField(email)) {
            throw new FlightBookingSystemException("Customer fields must be filled in and cannot contain :: or begin/end with a colon.");
        }
        customers.add(new Customer(id, name, phone, email));
    }

    public Customer getCustomerById(int id) throws FlightBookingSystemException {
        return customers.stream()
                .filter(c -> c.getId() == id && !c.isDeleted())
                .findFirst()
                .orElseThrow(() -> new FlightBookingSystemException("Customer not found."));
    }

    public void removeCustomer(int customerId) throws FlightBookingSystemException {
        Customer customer = getCustomerById(customerId);
        customer.setDeleted(true); // Mark customer as deleted
    }

    // --- Flight Methods ---
    public List<Flight> getFlights() {
        return new ArrayList<>(flights); // Return a copy to preserve encapsulation
    }

    public void addFlight(int id, String flightNumber, String origin, String destination, LocalDateTime departureDateTime, int capacity, double price) throws FlightBookingSystemException {
        if (flights.stream().anyMatch(f -> f.getId() == id || f.getFlightNumber().equalsIgnoreCase(flightNumber))) {
            throw new FlightBookingSystemException("A flight with the same ID or flight number already exists.");
        }
        if (id <= 0 || invalidField(flightNumber) || invalidField(origin) || invalidField(destination)
                || departureDateTime == null || capacity <= 0 || !Double.isFinite(price) || price < 0) {
            throw new FlightBookingSystemException("Enter valid flight fields, a positive capacity and a non-negative price.");
        }
        if (departureDateTime.getSecond() != 0 || departureDateTime.getNano() != 0) {
            throw new FlightBookingSystemException("Departure time must use hours and minutes only.");
        }
        if (BigDecimal.valueOf(price).stripTrailingZeros().scale() > 2) {
            throw new FlightBookingSystemException("Price must have at most two decimal places.");
        }
        flights.add(new Flight(id, flightNumber, origin, destination, departureDateTime, capacity, price));
    }

    public Flight getFlightById(int id) throws FlightBookingSystemException {
        return flights.stream()
                .filter(f -> f.getId() == id && !f.isDeleted())
                .findFirst()
                .orElseThrow(() -> new FlightBookingSystemException("Flight not found."));
    }

    public void removeFlight(int flightId) throws FlightBookingSystemException {
        Flight flight = getFlightById(flightId);
        flight.setDeleted(true); // Mark flight as deleted
    }

    private boolean invalidField(String value) {
        return value == null || value.trim().isEmpty() || value.contains("::")
                || value.contains("\n") || value.contains("\r")
                || value.startsWith(":") || value.endsWith(":");
    }

    // --- Booking Methods ---
    public List<Booking> getBookings() {
        return new ArrayList<>(bookings); // Return a copy to preserve encapsulation
    }

    public void addBooking(Booking booking) throws FlightBookingSystemException {
        if (booking.getId() <= 0) {
            throw new FlightBookingSystemException("Booking ID must be positive.");
        }
        if (bookings.stream().anyMatch(b -> b.getId() == booking.getId())) {
            throw new FlightBookingSystemException("Booking ID already exists.");
        }
        Flight outbound = booking.getOutboundFlight();
        Flight returning = booking.getReturnFlight();
        Customer customer = booking.getCustomer();
        if (outbound == null || customer == null || outbound == returning) {
            throw new FlightBookingSystemException("A booking requires a customer and distinct flight legs.");
        }
        if (!booking.isCanceled()) {
            for (Booking existing : bookings) {
                if (!existing.isCanceled() && existing.getCustomer().getId() == customer.getId()) {
                    if (existing.getOutboundFlight() == outbound || existing.getReturnFlight() == outbound
                            || (returning != null && (existing.getOutboundFlight() == returning
                            || existing.getReturnFlight() == returning))) {
                        throw new FlightBookingSystemException("Customer already has an active booking on this flight.");
                    }
                }
            }
            if (outbound.isFull() || (returning != null && returning.isFull())) {
                throw new FlightBookingSystemException("Cannot book flight: capacity is full.");
            }
            outbound.addPassenger(customer);
            if (returning != null) {
                returning.addPassenger(customer);
            }
        }
        bookings.add(booking);
        booking.getCustomer().addBooking(booking);
    }

    public Booking getBooking(int customerId, int flightId) throws FlightBookingSystemException {
        return bookings.stream()
                .filter(b -> b.getCustomer().getId() == customerId && !b.isCanceled()
                        && (b.getOutboundFlight().getId() == flightId
                        || (b.getReturnFlight() != null && b.getReturnFlight().getId() == flightId)))
                .findFirst()
                .orElseThrow(() -> new FlightBookingSystemException("Booking not found."));
    }

    public void cancelBooking(int bookingId) throws FlightBookingSystemException {
        Booking booking = bookings.stream()
                .filter(b -> b.getId() == bookingId && !b.isCanceled())
                .findFirst()
                .orElseThrow(() -> new FlightBookingSystemException("Booking not found."));
        booking.setCanceled(true);
        booking.getOutboundFlight().removePassenger(booking.getCustomer());

        // If the booking includes a return flight, remove the customer from it as well
        if (booking.getReturnFlight() != null) {
            booking.getReturnFlight().removePassenger(booking.getCustomer());
        }
    }
}
