import javax.swing.SwingUtilities;

import repository.ComputerRepository;
import repository.SessionRepository;
import service.ComputerService;
import service.RateService;
import service.SessionService;
import ui.MainFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            // application logic (5 classes)

            // 1. computer repository - handles saving/deleting computers
            // 2. session repository - handles saving/deleting computer sessions
            // 3. computer service - executes CRUD operations and throws exceptions
            // (UI classes recieves and displays exceptions error)
            // 4. session service - executes CRUD operations for sessions
            // 5. rate service - manages rates for standard, gaming, and premium computers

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
            RateService rateService = new RateService();

            // main frame - main class for all the application UI
            new MainFrame(computerService, sessionService, rateService);
        });
    }
}