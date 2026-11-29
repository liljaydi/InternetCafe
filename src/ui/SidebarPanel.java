package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.util.function.Consumer;

public class SidebarPanel extends JPanel {
    public static final String PAGE_DASHBOARD = "dashboard";
    public static final String PAGE_COMPUTERS = "computers";
    public static final String PAGE_SESSIONS = "sessions";

    public SidebarPanel(Consumer<String> onNavigate) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setPreferredSize(new Dimension(220, 0));

        // sidebar buttons
        JButton dashboard = new JButton("Dashboard");
        JButton computers = new JButton("Computer Manager");
        JButton sessions = new JButton("Sessions History");

        dashboard.setMaximumSize(new Dimension(180, 30));
        computers.setMaximumSize(new Dimension(180, 30));
        sessions.setMaximumSize(new Dimension(180, 30));

        // give each buttons functions to execute (displaying the corresponding panel)
        dashboard.addActionListener(e -> onNavigate.accept(PAGE_DASHBOARD));
        computers.addActionListener(e -> onNavigate.accept(PAGE_COMPUTERS));
        sessions.addActionListener(e -> onNavigate.accept(PAGE_SESSIONS));

        add(dashboard);
        add(Box.createVerticalStrut(5));
        add(computers);
        add(Box.createVerticalStrut(5));
        add(sessions);
    }
}