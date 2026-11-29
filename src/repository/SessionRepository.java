package repository;

import model.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// holds data for the sessions

public class SessionRepository {
    // lines: id|computerId|computerName|customer|start|rate|end|paid  (end is empty while active)
    private static final String FILE = "sessions.txt";

    private final List<Session> sessions = new ArrayList<>();
    private int nextId = 1;

    // loads the saved sessions before the UI exists
    public SessionRepository() {
        for (String line : FileStorage.readLines(FILE)) {
            if (line.isBlank()) continue;
            try {
                String[] p = line.split("\\|", -1);
                int id = Integer.parseInt(p[0]);
                sessions.add(new Session(id, Integer.parseInt(p[1]), p[2], p[3],
                    LocalDateTime.parse(p[4]), Double.parseDouble(p[5]),
                    p[6].isEmpty() ? null : LocalDateTime.parse(p[6]),
                    Boolean.parseBoolean(p[7])));
                nextId = Math.max(nextId, id + 1);
            } catch (RuntimeException e) {
                throw new StorageException("Bad line in " + FILE + ": " + line, e);
            }
        }
    }

    public List<Session> findAll() {
        return new ArrayList<>(sessions);
    }

    // return the computer that is in session or pending (unpaid)
    // return null if not
    public Session findOpenByComputerId(int computerId) {
        for (Session s : sessions) {
            if (s.getComputerId() == computerId && (s.isActive() || !s.isPaid())) {
                return s;
            }
        }
        return null;
    }

    public Session add(int computerId, String computerName, String customerName,
        LocalDateTime startTime, double ratePerHour) {
        Session session = new Session(nextId++, computerId, computerName, customerName,
            startTime, ratePerHour, null, false);
        sessions.add(session);
        saveToFile();
        return session;
    }

    // replaces the stored session that has the same id
    public void update(Session session) {
        for (int i = 0; i < sessions.size(); i++) {
            if (sessions.get(i).getId() == session.getId()) {
                sessions.set(i, session);
                saveToFile();
                return;
            }
        }
    }

    private void saveToFile() {
        List<String> lines = new ArrayList<>();
        for (Session s : sessions) {
            lines.add(s.getId() + "|" + s.getComputerId() + "|" + s.getComputerName() + "|"
                + s.getCustomerName() + "|" + s.getStartTime() + "|" + s.getRatePerHour() + "|"
                + (s.getEndTime() == null ? "" : s.getEndTime()) + "|" + s.isPaid());
        }
        FileStorage.writeLines(FILE, lines);
    }
}