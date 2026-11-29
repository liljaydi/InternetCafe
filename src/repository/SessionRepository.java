package repository;

import model.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SessionRepository {
    private final List<Session> sessions = new ArrayList<>();
    private int nextId = 1;

    public List<Session> findAll() {
        return new ArrayList<>(sessions);
    }

    // the computer's open session: active, or ended but not yet paid. Null if none
    public Session findOpenByComputerId(int computerId) {
        for (Session s : sessions) {
            if (s.getComputerId() == computerId && (s.isActive() || !s.isPaid())) {
                return s;
            }
        }
        return null;
    }

    public Session add(int computerId, String customerName, LocalDateTime startTime, double ratePerHour) {
        Session session = new Session(nextId++, computerId, customerName, startTime, ratePerHour, null, false);
        sessions.add(session);
        System.out.println("computer added in session");
        System.out.println("computer ID : " + computerId);
        System.out.println("current rate: ");
        System.out.println(StandardComputer.getRate() + " - Standard");
        System.out.println(GamingComputer.getRate() + " - Gaming");
        System.out.println(PremiumComputer.getRate() + " - Premium" + "\n");
        return session;
    }

    // replaces the stored session that has the same id
    public void update(Session session) {
        for (int i = 0; i < sessions.size(); i++) {
            if (sessions.get(i).getId() == session.getId()) {
                sessions.set(i, session);
                return;
            }
        }
    }
}