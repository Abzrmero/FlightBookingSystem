package bcu.cmp5332.bookingsystem.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Flight {

    private final int id;
    private final String flightNumber;
    private final String origin;
    private final String destination;
    private final LocalDateTime departureDateTime;
    private final int capacity;
    private final double price;
    private final List<Customer> passengers = new ArrayList<>();
    private boolean deleted = false;

    public Flight(int id, String flightNumber, String origin, String destination, LocalDateTime departureDateTime, int capacity, double price) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departureDateTime = departureDateTime;
        this.capacity = capacity;
        this.price = price;
    }

    public boolean isFull() {
        return passengers.size() >= capacity;
    }

    public void addPassenger(Customer customer) {
        if (!isFull()) {
            passengers.add(customer);
        } else {
            throw new IllegalStateException("Cannot add passenger: flight is full.");
        }
    }

    public void removePassenger(Customer customer) {
        passengers.remove(customer);
    }

    public String getDetails() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format(
            "ID: %d | Flight Number: %s | Origin: %s | Destination: %s | Departure: %s | Capacity: %d/%d | Price: %.2f",
            id, flightNumber, origin, destination, departureDateTime.format(formatter), passengers.size(), capacity, price
        );
    }

    public int getId() {
        return id;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDateTime getDepartureDateTime() {
        return departureDateTime;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getPrice() {
        return price;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }
}
