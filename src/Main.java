import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import repository.*;
import service.*;
import ui.MainFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // application logic (6 classes)

                // 1. computer repository - handles saving/loading/deleting computers
                // 2. session repository - handles saving/loading computer sessions
                // 3. rate repository - handles saving/loading the hourly rates
                // (all 3 repositories read their file when created, before the UI opens,
                // and save to the data folder after every change)
                // 4. computer service - executes CRUD operations and throws exceptions
                // (UI classes recieves and displays exceptions error)
                // 5. session service - executes CRUD operations for sessions
                // 6. rate service - manages rates for standard, gaming, and premium computers

                // helper class
                // 1. FileStorage - the only class that reads/writes files 
                // (repository package)
                // 2. StorageException - thrown when a file can't be read or saved 
                // (repository package)
                // 3. ComputerFactory - creates the right computer subclass from a category 
                // (model package)

                // the application has 5 object models
                // 1. Computer - super class (abstract)
                // 2. StandardComputer - subclass
                // 3. GamingComputer - subclass
                // 4. PremiumComputer - subclass
                // (each subclass provides its own getHourlyRate() for giving its own price rate)
                // 5. Session - a class for creating computer sessions

                ComputerRepository computerRepository = new ComputerRepository();
                SessionRepository sessionRepository = new SessionRepository();
                ComputerService computerService = new ComputerService(
                    computerRepository, sessionRepository
                );
                SessionService sessionService = new SessionService(
                    sessionRepository, computerRepository
                );
                RateService rateService = new RateService(new RateRepository());

                // main frame - main class for all the application UI
                new MainFrame(computerService, sessionService, rateService);

            } catch (StorageException e) {
                // a data file could not be read: show why and stop, instead of opening half-loaded
                JOptionPane.showMessageDialog(null, e.getMessage(),
                    "Cannot load data", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}