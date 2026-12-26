package bcu.cmp5332.bookingsystem.data;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

import java.io.*;
import java.util.Locale;

public class CustomerDataManager implements DataManager {

    private static final String RESOURCE = "resources/data/customers.txt";

    @Override
    public void loadData(FlightBookingSystem fbs) throws IOException, FlightBookingSystemException {
        try (BufferedReader reader = new BufferedReader(new FileReader(RESOURCE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("::", -1);
                if (parts.length != 4) {
                    throw new FlightBookingSystemException("Invalid customer data format.");
                }
                int id;
                try {
                    id = Integer.parseInt(parts[0]);
                } catch (NumberFormatException ex) {
                    throw new FlightBookingSystemException("Invalid customer ID in data file.");
                }
                String name = parts[1];
                String phone = parts[2];
                String email = parts[3];
                fbs.addCustomer(id, name, phone, email);
            }
        }
    }

    @Override
    public void storeData(FlightBookingSystem fbs) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RESOURCE))) {
            for (Customer customer : fbs.getCustomers()) {
                writer.write(String.format(Locale.ROOT, "%d::%s::%s::%s\n",
                        customer.getId(), customer.getName(), customer.getPhone(), customer.getEmail()));
            }
        }
    }
}
