package model;

import java.time.Duration;
import java.time.LocalDateTime;

// this class is for sessions
// creating a sessions should provide all needed informations
// session is used for dashboard UI (displaying the current state of the session)
// and in session history (ended and paid sessions)

public class Session {
    private final int id;
    private final int computerId;
    private final String computerName;
    private final String customerName;
    private final LocalDateTime startTime;
    private final double ratePerHour;
    private final LocalDateTime endTime;
    private final boolean paid;

    public Session(int id, int computerId, String computerName, String customerName,
        LocalDateTime startTime, double ratePerHour, LocalDateTime endTime, boolean paid) {
        this.id = id;
        this.computerId = computerId;
        this.computerName = computerName;
        this.customerName = customerName;
        this.startTime = startTime;
        this.ratePerHour = ratePerHour;
        this.endTime = endTime;
        this.paid = paid;
    }

    public int getId() { return id; }
    public int getComputerId() { return computerId; }
    public String getComputerName() { return computerName; }
    public String getCustomerName() { return customerName; }
    public LocalDateTime getStartTime() { return startTime; }
    public double getRatePerHour() { return ratePerHour; }
    public LocalDateTime getEndTime() { return endTime; }
    public boolean isPaid() { return paid; }

    public boolean isActive() { return endTime == null; }

    public Session end(LocalDateTime when) {
        return new Session(id, computerId, computerName, customerName, startTime, ratePerHour, when, paid);
    }

    public Session markPaid() {
        return new Session(id, computerId, computerName, customerName, startTime, ratePerHour, endTime, true);
    }

    // returns the current duration of the session
    // and ended session duration
    public Duration getElapsed(LocalDateTime now) {
        LocalDateTime until = (endTime != null) ? endTime : now;
        return Duration.between(startTime, until);
    }

    // billed per second
    public double getCost(LocalDateTime now) {
        return getElapsed(now).getSeconds() * ratePerHour / 3600.0;
    }
}