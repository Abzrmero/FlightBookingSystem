package bcu.cmp5332.bookingsystem.model;

public class Booking {

    private final int id;
    private final Customer customer;
    private final Flight outboundFlight;
    private final Flight returnFlight;
    private boolean canceled = false;

    public Booking(int id, Customer customer, Flight outboundFlight, Flight returnFlight) {
        this.id = id;
        this.customer = customer;
        this.outboundFlight = outboundFlight;
        this.returnFlight = returnFlight;
    }

    public int getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Flight getOutboundFlight() {
        return outboundFlight;
    }

    public Flight getReturnFlight() {
        return returnFlight;
    }

    public boolean isCanceled() {
        return canceled;
    }

    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }
}
