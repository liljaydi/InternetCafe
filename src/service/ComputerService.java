package service;

import model.*;
import repository.ComputerRepository;
import repository.SessionRepository;

import java.util.List;

public class ComputerService {
    private static final int NO_ID = -1;
    private final ComputerRepository repository;
    private final SessionRepository sessionRepository;

    public ComputerService(ComputerRepository repository, SessionRepository sessionRepository) {
        this.repository = repository;
        this.sessionRepository = sessionRepository;
    }

    public List<Computer> getAllComputers() {
        return repository.findAll();
    }

    public void addComputer(String name, String category) {
        String cleanName = name.trim();
        validateName(cleanName, NO_ID);
        repository.add(createComputer(repository.nextId(), cleanName, category));
    }

    // helper
    private Computer createComputer(int id, String name, String category) {
        if (category.equals("Standard")) {
            return new StandardComputer(id, name, category);
        } else if (category.equals("Gaming")) {
            return new GamingComputer(id, name, category);
        } else if (category.equals("Premium")) {
            return new PremiumComputer(id, name, category);
        }
        throw new IllegalArgumentException("Invalid computer category.");
    }

    public void updateComputer(Computer computer, String name, String category) {
        String cleanName = name.trim();
        validateName(cleanName, computer.getId());
        requireNoOpenSession(computer, "update");
        repository.update(createComputer(computer.getId(), cleanName, category));
    }

    public void deleteComputer(Computer computer) {
        requireNoOpenSession(computer, "delete");
        // TODO (later): decide what happens to the computer's past session history.
        repository.deleteById(computer.getId());
    }

    // helper: "open" = active, or ended but not yet paid
    private void requireNoOpenSession(Computer computer, String action) {
        if (sessionRepository.findOpenByComputerId(computer.getId()) != null) {
            throw new IllegalArgumentException(
                "Cannot " + action + " a computer that has an open session.");
        }
    }

    // helper
    private void validateName(String name, int ignoreId) {
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Computer name is required.");
        }
        if (isDuplicateName(name, ignoreId)) {
            throw new IllegalArgumentException("A computer named \"" + name + "\" already exists.");
        }
    }

    // helper
    private boolean isDuplicateName(String name, int ignoreId) {
        for (Computer c : repository.findAll()) {
            if (c.getId() != ignoreId && c.getName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }
}