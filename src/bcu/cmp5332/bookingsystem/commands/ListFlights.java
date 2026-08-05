package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

public class ListFlights implements Command {

    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        if (flightBookingSystem.getFlights().isEmpty()) {
            System.out.println("No flights available.");
            return;
        }

        System.out.println("List of Flights:");
        for (Flight flight : flightBookingSystem.getFlights()) {
            if (!flight.isDeleted()) {
                System.out.println(flight.getDetails());
            }
        }
    }
}
