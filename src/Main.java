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

            // computer repository - handles saving/deleting computers
            // session repository - handles saving/deleting computer sessions
            // computer service - executes CRUD operations and throws exceptions
            // (UI classes recieves and displays exceptions error)
            // session service - executes CRUD operations for sessions
            // rate service - manages rates for standard, gaming, and premium computers

            // the application has 5 object models
            // Computer - super class (abstract)
            // StandardComputer - subclass
            // GamingComputer - subclass
            // PremiumComputer - subclass
            // (each subclass provides its own getHourlyRate() for giving its own rate)
            // Session - a class for creating computer sessions
            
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