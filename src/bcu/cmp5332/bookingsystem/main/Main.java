package bcu.cmp5332.bookingsystem.main;

import bcu.cmp5332.bookingsystem.data.FlightBookingSystemData;
import bcu.cmp5332.bookingsystem.commands.Command;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;
import bcu.cmp5332.bookingsystem.gui.MainWindow;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {

    public static void main(String[] args) {
        try {
            FlightBookingSystem fbs = FlightBookingSystemData.load();

            BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
            System.out.println("Welcome to the Flight Booking System!");
            System.out.println("Type 'loadgui' to load the GUI, or 'help' for a list of commands.");

            while (true) {
                System.out.print("> ");
                String line = br.readLine().trim();

                if (line.equalsIgnoreCase("exit")) {
                    FlightBookingSystemData.store(fbs);
                    System.out.println("Goodbye!");
                    break;
                } else if (line.equalsIgnoreCase("loadgui")) {
                    new MainWindow(fbs);
                    break;
                } else {
                    try {
                        Command command = CommandParser.parse(line, br);
                        command.execute(fbs);
                    } catch (FlightBookingSystemException ex) {
                        System.out.println("Error: " + ex.getMessage());
                    }
                }
            }
        } catch (IOException | FlightBookingSystemException e) {
            System.err.println("Fatal error: " + e.getMessage());
        }
    }
}
