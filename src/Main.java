import repository.ComputerRepository;
import repository.SessionRepository;
import service.ComputerService;
import service.RateService;
import service.SessionService;
import ui.MainFrame;

public class Main {
    public static void main(String[] args) {
        ComputerRepository computerRepository = new ComputerRepository();
        SessionRepository sessionRepository = new SessionRepository();
        ComputerService computerService = new ComputerService(computerRepository, sessionRepository);
        SessionService sessionService = new SessionService(sessionRepository, computerRepository);
        RateService rateService = new RateService();

        new MainFrame(computerService, sessionService, rateService);
    }
}