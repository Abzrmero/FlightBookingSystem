package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.data.FlightBookingSystemData;
import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.List;

public class MainWindow extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private final FlightBookingSystem fbs;
    private final JMenuBar menuBar;
    private final JMenu adminMenu, flightsMenu;
    private final JMenuItem adminExit, flightsView, flightsAdd;
    private AddFlightWindow addFlightWindow;

    public MainWindow(FlightBookingSystem fbs) {
        this.fbs = fbs;
        menuBar = new JMenuBar();
        adminMenu = new JMenu("Admin");
        flightsMenu = new JMenu("Flights");
        adminExit = new JMenuItem("Exit");
        flightsView = new JMenuItem("View Flights");
        flightsAdd = new JMenuItem("Add Flight");
        initialize();
    }

    private void initialize() {
        setTitle("Flight Booking Management System");
        setSize(800, 500);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                saveAndExit();
            }
        });

        setJMenuBar(menuBar);
        menuBar.add(adminMenu);
        menuBar.add(flightsMenu);

        adminMenu.add(adminExit);
        flightsMenu.add(flightsView);
        flightsMenu.add(flightsAdd);

        adminExit.addActionListener(this);
        flightsView.addActionListener(this);
        flightsAdd.addActionListener(this);

        displayFlights();
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == adminExit) {
            saveAndExit();
        } else if (ae.getSource() == flightsView) {
            displayFlights();
        } else if (ae.getSource() == flightsAdd) {
            if (addFlightWindow == null || !addFlightWindow.isDisplayable()) {
                addFlightWindow = new AddFlightWindow(this);
            } else {
                addFlightWindow.toFront();
            }
        }
    }

    private void saveAndExit() {
        try {
            FlightBookingSystemData.store(fbs);
            if (addFlightWindow != null) addFlightWindow.dispose();
            dispose();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public FlightBookingSystem getFlightBookingSystem() {
        return fbs;
    }

    public void displayFlights() {
        List<Flight> flights = fbs.getFlights();
        String[] columns = {"ID", "Flight No", "Origin", "Destination", "Departure Date/Time", "Capacity", "Price"};
        Object[][] data = new Object[flights.size()][columns.length];

        for (int i = 0; i < flights.size(); i++) {
            Flight flight = flights.get(i);
            data[i][0] = flight.getId();
            data[i][1] = flight.getFlightNumber();
            data[i][2] = flight.getOrigin();
            data[i][3] = flight.getDestination();
            data[i][4] = flight.getDepartureDateTime().format(DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm"));
            data[i][5] = flight.getCapacity();
            data[i][6] = String.format(Locale.ROOT, "%.2f", flight.getPrice());
        }

        JTable table = new JTable(new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        // Reserve space for the date header and full values on the initial window size.
        table.getColumnModel().getColumn(4).setMinWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(180);
        getContentPane().removeAll();
        getContentPane().add(new JScrollPane(table));
        revalidate();
        repaint();
    }
}
