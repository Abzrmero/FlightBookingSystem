package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.commands.AddFlight;
import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class AddFlightWindow extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private final MainWindow mw;
    private final JTextField flightNoText = new JTextField();
    private final JTextField originText = new JTextField();
    private final JTextField destinationText = new JTextField();
    private final JTextField depDateTimeText = new JTextField();
    private final JTextField capacityText = new JTextField();
    private final JTextField priceText = new JTextField();

    private final JButton addBtn = new JButton("Add");
    private final JButton cancelBtn = new JButton("Cancel");

    public AddFlightWindow(MainWindow mw) {
        this.mw = mw;
        initialize();
    }

    private void initialize() {
        setTitle("Add a New Flight");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(600, 300);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new GridLayout(6, 2));
        topPanel.add(new JLabel("Flight No: "));
        topPanel.add(flightNoText);
        topPanel.add(new JLabel("Origin: "));
        topPanel.add(originText);
        topPanel.add(new JLabel("Destination: "));
        topPanel.add(destinationText);
        topPanel.add(new JLabel("Departure Date/Time (yyyy-MM-ddTHH:mm): "));
        topPanel.add(depDateTimeText);
        topPanel.add(new JLabel("Capacity: "));
        topPanel.add(capacityText);
        topPanel.add(new JLabel("Price: "));
        topPanel.add(priceText);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridLayout(1, 3));
        bottomPanel.add(new JLabel(""));
        bottomPanel.add(addBtn);
        bottomPanel.add(cancelBtn);

        addBtn.addActionListener(this);
        cancelBtn.addActionListener(this);

        this.getContentPane().add(topPanel, BorderLayout.CENTER);
        this.getContentPane().add(bottomPanel, BorderLayout.SOUTH);
        setLocationRelativeTo(mw);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == addBtn) {
            addFlight();
        } else if (ae.getSource() == cancelBtn) {
            dispose();
        }
    }

    private void addFlight() {
        try {
            String flightNumber = flightNoText.getText().trim();
            String origin = originText.getText().trim();
            String destination = destinationText.getText().trim();
            LocalDateTime departureDateTime;
            int capacity;
            double price;

            if (flightNumber.isEmpty() || origin.isEmpty() || destination.isEmpty()) {
                throw new FlightBookingSystemException("All fields must be filled out.");
            }

            try {
                departureDateTime = LocalDateTime.parse(depDateTimeText.getText().trim());
            } catch (DateTimeParseException dtpe) {
                throw new FlightBookingSystemException("Date/Time must be in the format yyyy-MM-ddTHH:mm.");
            }

            try {
                capacity = Integer.parseInt(capacityText.getText().trim());
                price = Double.parseDouble(priceText.getText().trim());
            } catch (NumberFormatException nfe) {
                throw new FlightBookingSystemException("Capacity and Price must be numeric.");
            }

            AddFlight addFlight = new AddFlight(flightNumber, origin, destination, departureDateTime, capacity, price);
            addFlight.execute(mw.getFlightBookingSystem());

            JOptionPane.showMessageDialog(this, "Flight added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            mw.displayFlights(); // Refresh flight list in the main window
            dispose();
        } catch (FlightBookingSystemException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
