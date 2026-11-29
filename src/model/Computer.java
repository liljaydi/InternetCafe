package model;

public abstract class Computer {
    private final int id;
    private final String name;
    private final String category;

    public Computer(int id, String name, String category) {
        this.id = id;
        this.name = name;
        this.category = category;
        System.out.println(category + " computer added");
        System.out.println("name : " + name);
        System.out.println("id   : " + id + "\n");
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }

    public abstract double getHourlyRate();
}