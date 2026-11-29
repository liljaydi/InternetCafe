package ui;

import service.*;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame(
        ComputerService computerService, 
        SessionService sessionService, 
        RateService rateService
    ) {
        setTitle("Internet Cafe Management System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        CardLayout cardLayout = new CardLayout();
        JPanel contentPanel = new JPanel(cardLayout);

        DashboardPanel dashboard = new DashboardPanel(computerService, sessionService);
        ComputerManagerPanel computers = new ComputerManagerPanel(computerService, rateService);

        contentPanel.add(dashboard, SidebarPanel.PAGE_DASHBOARD);
        contentPanel.add(computers, SidebarPanel.PAGE_COMPUTERS);

        SidebarPanel sidebar = new SidebarPanel(page -> {
            // this updates the dashboard UI everytime we navigate to dashboard
            if (page.equals(SidebarPanel.PAGE_DASHBOARD)) {
                dashboard.refresh();
            }
            // handles the actual switching
            cardLayout.show(contentPanel, page);
        });

        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}