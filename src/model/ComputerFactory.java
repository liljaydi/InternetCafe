package model;

public final class ComputerFactory {
    private ComputerFactory() {}

    public static Computer create(int id, String name, String category) {
        if (category.equals("Standard")) {
            return new StandardComputer(id, name, category);
        } else if (category.equals("Gaming")) {
            return new GamingComputer(id, name, category);
        } else if (category.equals("Premium")) {
            return new PremiumComputer(id, name, category);
        }
        throw new IllegalArgumentException("Invalid computer category.");
    }
}