package repository;

import model.Computer;

import java.util.ArrayList;
import java.util.List;

public class ComputerRepository {
    private final List<Computer> computers = new ArrayList<>();
    private int nextId = 1;

    public int nextId() {
        return nextId++;
    }

    public List<Computer> findAll() {
        return new ArrayList<>(computers); // copy, so callers can't modify the stored list
    }

    public Computer findById(int id) {
        for (Computer c : computers) {
            if (c.getId() == id) return c;
        }
        return null;
    }

    // creates the computer with the next id, stores it, and returns it
    public Computer add(Computer computer) {
        computers.add(computer);
        return computer;
    }

    // replaces the stored computer that has the same id
    public void update(Computer computer) {
        for (int i = 0; i < computers.size(); i++) {
            if (computers.get(i).getId() == computer.getId()) {
                computers.set(i, computer);
                System.out.println("replaced computer with the updated one\n");
                return;
            }
        }
    }

    public void deleteById(int id) {
        computers.removeIf(c -> c.getId() == id);
        System.out.println("succcesfully removed computer\n");
    }
}