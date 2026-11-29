package service;

import model.Computer;
import model.Session;
import repository.ComputerRepository;
import repository.SessionRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SessionService {
    private static final String DEFAULT_CUSTOMER = "Walk-in";

    private final SessionRepository sessionRepository;
    private final ComputerRepository computerRepository;

    public SessionService(SessionRepository sessionRepository, ComputerRepository computerRepository) {
        this.sessionRepository = sessionRepository;
        this.computerRepository = computerRepository;
    }

    // active or ended-but-unpaid session of this computer. Null = the computer is idle
    public Session getOpenSession(int computerId) {
        return sessionRepository.findOpenByComputerId(computerId);
    }

    public void startSession(int computerId) {
        Computer computer = computerRepository.findById(computerId);
        if (computer == null) {
            throw new IllegalArgumentException("Computer not found.");
        }
        if (getOpenSession(computerId) != null) {
            throw new IllegalArgumentException("This computer already has an open session.");
        }
        sessionRepository.add(computerId, computer.getName(), DEFAULT_CUSTOMER,
            LocalDateTime.now(), rateFor(computer));
    }

    private double rateFor(Computer computer) {
        return computer.getHourlyRate();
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
    }

    // for the Sessions History panel
    public List<Session> getAllSessions() {
        return sessionRepository.findAll();
    }

    // finished sessions only (ended and paid), most recently ended first
    public List<Session> getHistory() {
        List<Session> history = new ArrayList<>();
        for (Session s : sessionRepository.findAll()) {
            if (!s.isActive() && s.isPaid()) {
                history.add(s);
            }
        }
        history.sort(Comparator.comparing(Session::getEndTime).reversed());
        return history;
    }
}