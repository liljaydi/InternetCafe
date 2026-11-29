package ui;

import model.Session;
import service.SessionService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;

// this class is for session history UI (displays all computer sessions information)
// computer name, customer (Walk-in by default), start time, end time, duration, rate/hr, and total

public class SessionHistoryPanel extends JPanel {
    private final SessionService sessionService;
    private final DefaultTableModel tableModel;

    public SessionHistoryPanel(SessionService sessionService) {
        this.sessionService = sessionService;

        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 0, 20, 20));

        JLabel title = new JLabel("Sessions History");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{
            "Computer", "Customer", "Start", "End", "Duration", "Rate/hr", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.getTableHeader().setReorderingAllowed(false);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Finished sessions"));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(panel, BorderLayout.CENTER);

        refresh();
    }

    // reloads the table. MainFrame calls this when the history page is shown.
    public void refresh() {
        LocalDateTime now = LocalDateTime.now();
        tableModel.setRowCount(0);
        for (Session s : sessionService.getHistory()) {
            tableModel.addRow(new String[]{
                s.getComputerName(),
                s.getCustomerName(),
                Formats.dateTime(s.getStartTime()),
                Formats.dateTime(s.getEndTime()),
                Formats.duration(s.getElapsed(now)),
                Formats.money(s.getRatePerHour()),
                Formats.money(s.getCost(now))
            });
        }
    }
}