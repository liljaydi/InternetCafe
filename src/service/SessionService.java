package service;

import model.Computer;
import model.Session;
import repository.ComputerRepository;
import repository.SessionRepository;

import java.time.LocalDateTime;
import java.util.List;

public class SessionService {
    private static final String DEFAULT_CUSTOMER = "Walk-in";

    private final SessionRepository sessionRepository;
    private final ComputerRepository computerRepository;

    public SessionService(SessionRepository sessionRepository, ComputerRepository computerRepository) {
        this.sessionRepository = sessionRepository;
        this.computerRepository = computerRepository;
    }

    /** Active or ended-but-unpaid session of this computer. Null = the computer is idle. */
    public Session getOpenSession(int computerId) {
        return sessionRepository.findOpenByComputerId(computerId);
    }

    // TODO (later): add a customerName parameter instead of always using "Walk-in".
    public void startSession(int computerId) {
        Computer computer = computerRepository.findById(computerId);
        if (computer == null) {
            throw new IllegalArgumentException("Computer not found.");
        }
        if (getOpenSession(computerId) != null) {
            throw new IllegalArgumentException("This computer already has an open session.");
        }
        sessionRepository.add(computerId, DEFAULT_CUSTOMER, LocalDateTime.now(), rateFor(computer));
    }

    public void endSession(int computerId) {
        Session open = getOpenSession(computerId);
        if (open == null || !open.isActive()) {
            throw new IllegalArgumentException("There is no active session to end.");
        }
        sessionRepository.update(open.end(LocalDateTime.now()));
    }

    public void confirmPayment(int computerId) {
        Session open = getOpenSession(computerId);
        if (open == null) {
            throw new IllegalArgumentException("There is no session to pay for.");
        }
        if (open.isActive()) {
            throw new IllegalArgumentException("End the session before confirming payment.");
        }
        sessionRepository.update(open.markPaid());
        // TODO (later, Reports): record the revenue here.
    }

    /** For the Sessions History panel. */
    public List<Session> getAllSessions() {
        return sessionRepository.findAll();
    }

    // TODO (later): move rates to Settings (or give each Computer subclass its own rate).
    private double rateFor(Computer computer) {
        return computer.getHourlyRate();
    }
}