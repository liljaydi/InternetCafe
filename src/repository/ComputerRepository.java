package repository;

import model.Computer;

import java.util.ArrayList;
import java.util.List;

// holds data for all computers saved

public class ComputerRepository {
    private final List<Computer> computers = new ArrayList<>();
    private int nextId = 1;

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
        return computer;
    }

    // replaces the stored computer that has the same id
    public void update(Computer computer) {
        for (int i = 0; i < computers.size(); i++) {
            if (computers.get(i).getId() == computer.getId()) {
                computers.set(i, computer);
                return;
            }
        }
    }

    public void deleteById(int id) {
        computers.removeIf(c -> c.getId() == id);
    }
}