package bcu.cmp5332.bookingsystem.data;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FlightBookingSystemData {

    private static final List<DataManager> dataManagers = new ArrayList<>();

    static {
        dataManagers.add(new BookingDataManager());
        dataManagers.add(new CustomerDataManager());
        dataManagers.add(new FlightDataManager());
    }

    public static FlightBookingSystem load() throws FlightBookingSystemException, IOException {
        FlightBookingSystem fbs = new FlightBookingSystem();
        for (DataManager dataManager : dataManagers) {
            dataManager.loadData(fbs);
        }
        return fbs;
    }

    public static void store(FlightBookingSystem fbs) throws IOException {
        for (DataManager dataManager : dataManagers) {
            dataManager.storeData(fbs);
        }
    }
}
