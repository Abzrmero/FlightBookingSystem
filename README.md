# Flight Booking System

A Java console and GUI application for managing flights, customers and bookings. Data is stored in plain text files under `resources/data/`.

Supports adding and cancelling bookings, listing flights and customers, and loading/saving state between runs.

## Tech
- Java (no external libraries)
- Swing for the GUI parts

## Running it
Compile and run from the `src` folder:

    javac -d out $(find src -name "*.java")
    java -cp out bcu.cmp5332.bookingsystem.main.Main

Or import the folder into any Java IDE as a project and run the `Main` class.
