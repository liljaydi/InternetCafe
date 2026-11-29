package repository;

import model.Session;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SessionRepository {

    // Responsibility: store and load sessions. No rules, no Swing.
    private final List<Session> sessions = new ArrayList<>();
    private int nextId = 1;

    public SessionRepository() {
        // TODO (optional, file storage): load data/sessions.txt into `sessions` here,
        //   and set nextId to (highest id found) + 1.
    }

    public List<Session> findAll() {
        return new ArrayList<>(sessions);
    }

    /** The computer's open session: active, or ended but not yet paid. Null if none. */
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
        // TODO (optional, file storage): call saveToFile() here.
        return session;
    }

    /** Replaces the stored session that has the same id. */
    public void update(Session session) {
        for (int i = 0; i < sessions.size(); i++) {
            if (sessions.get(i).getId() == session.getId()) {
                sessions.set(i, session);
                // TODO (optional, file storage): call saveToFile() here.
                return;
            }
        }
    }

    // TODO (optional, file storage): private void saveToFile()
    //   - rewrite data/sessions.txt, one line per session
    //   - wrap IOException in a RuntimeException so the panel can show a message
}