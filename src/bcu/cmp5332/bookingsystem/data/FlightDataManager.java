package bcu.cmp5332.bookingsystem.data;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Locale;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class FlightDataManager implements DataManager {

    private static final String RESOURCE = "resources/data/flights.txt";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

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
                    if (parts.length < 7) { // Ensure all fields are present
                        throw new ArrayIndexOutOfBoundsException("Insufficient fields in flight entry.");
                    }
                    int id = Integer.parseInt(parts[0].trim());
                    String flightNumber = parts[1].trim();
                    String origin = parts[2].trim();
                    String destination = parts[3].trim();
                    String dateTimeStr = parts[4].trim();
                    int capacity = Integer.parseInt(parts[5].trim());
                    double price = Double.parseDouble(parts[6].trim());

                    // Parse departure date-time
                    LocalDateTime departureDateTime = LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER);

                    // Use addFlight with parameters (not with a Flight object)
                    fbs.addFlight(id, flightNumber, origin, destination, departureDateTime, capacity, price);
                } catch (NumberFormatException ex) {
                    System.err.println("Skipping flight entry due to invalid number format: " + line);
                } catch (DateTimeParseException ex) {
                    System.err.println("Skipping flight entry due to invalid date format: " + line);
                } catch (ArrayIndexOutOfBoundsException ex) {
                    System.err.println("Skipping flight entry due to insufficient fields: " + line);
                } catch (FlightBookingSystemException ex) {
                    System.err.println("Skipping invalid or duplicate flight entry: " + line);
                }
            }
        }
    }

    @Override
    public void storeData(FlightBookingSystem fbs) throws IOException {
        try (FileWriter writer = new FileWriter(RESOURCE)) {
            for (Flight flight : fbs.getFlights()) {
                writer.write(String.format(Locale.ROOT, "%d::%s::%s::%s::%s::%d::%.2f\n",
                        flight.getId(),
                        flight.getFlightNumber(),
                        flight.getOrigin(),
                        flight.getDestination(),
                        flight.getDepartureDateTime().format(DATE_TIME_FORMATTER),
                        flight.getCapacity(),
                        flight.getPrice()));
            }
        }
    }
}
