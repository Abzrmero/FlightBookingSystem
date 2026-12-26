# Flight Booking System

A university Java project for managing flight records, customers and bookings. It uses a console menu and a smaller Swing interface for adding and viewing flights. Records are saved in plain text files.

## Run

Install a JDK (tested with Java 17). From the repository root on Linux or macOS:

```sh
mkdir -p out
javac -d out $(find src -name '*.java')
java -cp out bcu.cmp5332.bookingsystem.main.Main
```

On Windows, import the project into a Java IDE, set the working directory to the repository root and run `bcu.cmp5332.bookingsystem.main.Main`. No external Java libraries are needed.

The sample customer records are fictional. Use fictional data only: the files are unencrypted and are not suitable for storing passenger information.

## Console commands

| Command | Purpose |
| --- | --- |
| `help` | Show available commands |
| `listflights` / `listcustomers` | List records and their IDs |
| `addflight` / `addcustomer` | Add a record using prompts |
| `showflight 2` / `showcustomer 101` | Show a record by ID |
| `addbooking 101 2` | Book flight 2 for customer 101 |
| `cancelbooking 101 2` | Cancel that customer's booking |
| `loadgui` | Open the Swing flight list and add-flight window |
| `exit` | Save records and quit |

The system prevents duplicate active bookings and bookings beyond flight capacity. Cancellations free seats while preserving the booking record. Canceling either leg of a saved return booking releases both seats. The console creates single-flight bookings; it can display and cancel saved return bookings. Bookings are restored after restarting. Flight departure times use hours and minutes; prices accept up to two decimal places. If a data file contains malformed or inconsistent records, the program stops without rewriting the files.

## Test

```sh
sh tests/smoke.sh
sh tests/persistence-smoke.sh
```

These tests compile the application and run the real console in temporary data directories. They check customer and flight creation, validation, duplicate bookings, capacity, saved return bookings, cancellation, rebooking and persistence without changing the repository's demo files. They also verify that invalid data files are preserved rather than silently discarded.

The optional Swing smoke test requires a graphical display. On Linux it can use a private virtual X display:

```sh
xvfb-run -a sh tests/gui-smoke.sh
```

It launches the GUI through the console command and exercises the read-only flight list, add-flight and cancel forms, validation messages, table refresh and save-on-close.

## Code layout

* `model/`: flight, customer, booking and system state
* `commands/`: console actions
* `data/`: load and save text records
* `gui/`: Swing flight list and add-flight form
* `main/`: command parsing and application entry point

This is a local learning project, not a live airline booking service. It has no user accounts, authentication, payments, external flight integration or encrypted storage. Booking operations are available through the console; the Swing interface is limited to flight management.

The existing coursework was retained. An AI-assisted maintenance pass corrected validation and booking persistence and added repeatable console and Swing smoke tests.
