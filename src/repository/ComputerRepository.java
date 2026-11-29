package repository;

import model.Computer;
import model.ComputerFactory;

import java.util.ArrayList;
import java.util.List;

// holds data for all computers saved

public class ComputerRepository {
    private static final String FILE = "computers.txt";   // lines: id|name|category
    private final List<Computer> computers = new ArrayList<>();
    private int nextId = 1;

    // loads the saved computers before the UI exists
    public ComputerRepository() {
        for (String line : FileStorage.readLines(FILE)) {
            if (line.isBlank()) continue;
            try {
                String[] parts = line.split("\\|", -1);
                int id = Integer.parseInt(parts[0]);
                computers.add(ComputerFactory.create(id, parts[1], parts[2]));
                nextId = Math.max(nextId, id + 1);
            } catch (RuntimeException e) {
                throw new StorageException("Bad line in " + FILE + ": " + line, e);
            }
        }
    }

    public int nextId() {
        return nextId++;
    }

    public List<Computer> findAll() {
        // send a copy of the data so list will not be modified
        // outside the class
        return new ArrayList<>(computers);
    }

    public Computer findById(int id) {
        for (Computer c : computers) {
            if (c.getId() == id) return c;
        }
        return null;
    }

    // add new computer in the list
    public Computer add(Computer computer) {
        computers.add(computer);
        saveToFile();
        return computer;
    }

    // replaces the stored computer that has the same id
    public void update(Computer computer) {
        for (int i = 0; i < computers.size(); i++) {
            if (computers.get(i).getId() == computer.getId()) {
                computers.set(i, computer);
                saveToFile();
                return;
            }
        }
    }

    public void deleteById(int id) {
        computers.removeIf(c -> c.getId() == id);
        saveToFile();
    }

    private void saveToFile() {
        List<String> lines = new ArrayList<>();
        for (Computer c : computers) {
            lines.add(c.getId() + "|" + c.getName() + "|" + c.getCategory());
        }
        FileStorage.writeLines(FILE, lines);
    }
}