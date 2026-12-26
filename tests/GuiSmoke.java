import bcu.cmp5332.bookingsystem.data.FlightBookingSystemData;
import bcu.cmp5332.bookingsystem.gui.AddFlightWindow;
import bcu.cmp5332.bookingsystem.gui.MainWindow;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;
import bcu.cmp5332.bookingsystem.main.Main;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class GuiSmoke {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static <T extends Component> List<T> find(Container parent, Class<T> type) {
        List<T> matches = new ArrayList<>();
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) matches.add(type.cast(child));
            if (child instanceof Container) matches.addAll(find((Container) child, type));
        }
        return matches;
    }

    // Click the real Add button and dismiss its modal feedback on the EDT.
    private static String submit(AddFlightWindow form) {
        JButton add = find(form, JButton.class).stream()
                .filter(button -> button.getText().equals("Add")).findFirst().orElseThrow();
        String[] message = {null};
        Timer timer = new Timer(50, event -> {
            for (Window window : Window.getWindows()) {
                if (window instanceof JDialog && window.isVisible()) {
                    List<JOptionPane> panes = find((Container) window, JOptionPane.class);
                    if (!panes.isEmpty()) {
                        message[0] = String.valueOf(panes.get(0).getMessage());
                        panes.get(0).setValue(JOptionPane.OK_OPTION);
                    }
                }
            }
        });
        timer.start();
        try {
            add.doClick();
        } finally {
            timer.stop();
        }
        check(message[0] != null, "Expected feedback dialog");
        return message[0];
    }

    public static void main(String[] args) throws Exception {
        FlightBookingSystem fbs = FlightBookingSystemData.load();
        int originalCount = fbs.getFlights().size();
        try {
            // Launch from the real console command; then click the Swing controls.
            System.setIn(new ByteArrayInputStream("loadgui\n".getBytes(StandardCharsets.UTF_8)));
            Main.main(new String[0]);
            SwingUtilities.invokeAndWait(() -> {
                MainWindow main = null;
                for (Window window : Window.getWindows()) {
                    if (window instanceof MainWindow && window.isVisible()) {
                        main = (MainWindow) window;
                    }
                }
                check(main != null, "loadgui command opens the main window");
                JMenu flights = main.getJMenuBar().getMenu(1);
                flights.getItem(0).doClick();
                JTable table = find(main, JTable.class).get(0);
                check(table.getRowCount() == originalCount, "Initial flight table");
                check(!table.isCellEditable(0, 1), "Flight table is read-only");
                check(table.getColumnModel().getColumn(4).getWidth() >= 150, "Departure column is not clipped");

                flights.getItem(1).doClick();
                AddFlightWindow form = null;
                for (Window window : Window.getWindows()) {
                    if (window instanceof AddFlightWindow && window.isVisible()) {
                        form = (AddFlightWindow) window;
                    }
                }
                check(form != null, "Add Flight menu opens a form");
                flights.getItem(1).doClick();
                check(java.util.Arrays.stream(Window.getWindows()).filter(w -> w instanceof AddFlightWindow
                        && w.isVisible()).count() == 1, "Only one add form can be open");
                JButton cancel = find(form, JButton.class).stream()
                        .filter(button -> button.getText().equals("Cancel")).findFirst().orElseThrow();
                cancel.doClick();
                check(!form.isDisplayable(), "Cancel disposes the form");
                flights.getItem(1).doClick();
                form = null;
                for (Window window : Window.getWindows()) {
                    if (window instanceof AddFlightWindow && window.isVisible()) {
                        form = (AddFlightWindow) window;
                    }
                }
                check(form != null, "Add Flight form opens after cancel");
                List<JTextField> fields = find(form, JTextField.class);
                check(fields.size() == 6, "Six input fields expected");
                String[] values = {"GUITEST", "Birmingham", "London", "2030-02-30T10:30", "2", "15.50"};
                for (int i = 0; i < values.length; i++) fields.get(i).setText(values[i]);
                check(submit(form).contains("format"), "Invalid date rejected");
                fields.get(3).setText("2030-02-28T10:30");
                fields.get(4).setText("0");
                check(submit(form).contains("positive capacity"), "Invalid capacity rejected");
                fields.get(4).setText("2");
                fields.get(5).setText("15.555");
                check(submit(form).contains("two decimal"), "Invalid price precision rejected");
                fields.get(5).setText("15.50");
                check(submit(form).contains("successfully"), "Valid flight added");
                check(find(main, JTable.class).get(0).getRowCount() == originalCount + 1,
                        "Flight table refreshed after adding");
                check(!form.isDisplayable(), "Successful form submission disposes the form");
                flights.getItem(1).doClick();
                main.dispatchEvent(new WindowEvent(main, WindowEvent.WINDOW_CLOSING));
                check(!main.isDisplayable(), "Window closed after saving");
                check(java.util.Arrays.stream(Window.getWindows()).noneMatch(w -> w instanceof AddFlightWindow
                        && w.isDisplayable()), "Closing main disposes all open forms");
            });
            FlightBookingSystem reloaded = FlightBookingSystemData.load();
            check(reloaded.getFlights().size() == originalCount + 1, "Flight persisted after closing");
            check(reloaded.getFlights().stream().anyMatch(f -> f.getFlightNumber().equals("GUITEST")
                    && f.getPrice() == 15.50 && f.getCapacity() == 2), "Saved flight details");
            System.out.println("PASS: loadgui launcher, Swing read-only table, form lifecycle, invalid inputs, add flight, refresh, close and reload.");
        } finally {
            SwingUtilities.invokeAndWait(() -> {
                for (Window window : Window.getWindows()) window.dispose();
            });
        }
    }
}
