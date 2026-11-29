package model;

import java.time.Duration;
import java.time.LocalDateTime;

public class Session {
    private final int id;
    private final int computerId;
    private final String customerName;
    private final LocalDateTime startTime;
    private final double ratePerHour;      // saved at start, so later rate changes don't affect it
    private final LocalDateTime endTime;   // null = still active
    private final boolean paid;

    public Session(int id, int computerId, String customerName, LocalDateTime startTime,
                   double ratePerHour, LocalDateTime endTime, boolean paid) {
        this.id = id;
        this.computerId = computerId;
        this.customerName = customerName;
        this.startTime = startTime;
        this.ratePerHour = ratePerHour;
        this.endTime = endTime;
        this.paid = paid;
    }

    public int getId() { return id; }
    public int getComputerId() { return computerId; }
    public String getCustomerName() { return customerName; }
    public LocalDateTime getStartTime() { return startTime; }
    public double getRatePerHour() { return ratePerHour; }
    public LocalDateTime getEndTime() { return endTime; }
    public boolean isPaid() { return paid; }

    public boolean isActive() { return endTime == null; }

    // Immutable like Computer: these return a new Session, and the repository replaces the old one.
    public Session end(LocalDateTime when) {
        return new Session(id, computerId, customerName, startTime, ratePerHour, when, paid);
    }

    public Session markPaid() {
        return new Session(id, computerId, customerName, startTime, ratePerHour, endTime, true);
    }

    /** Active session: time until `now`. Ended session: the final duration. */
    public Duration getElapsed(LocalDateTime now) {
        LocalDateTime until = (endTime != null) ? endTime : now;
        return Duration.between(startTime, until);
    }

    /** Billed per second. */
    public double getCost(LocalDateTime now) {
        return getElapsed(now).getSeconds() * ratePerHour / 3600.0;
    }

    // TODO (optional): store a computerName snapshot so history still shows the name
    //   after a computer is renamed or deleted.
    // TODO (optional): use BigDecimal for money.
}
