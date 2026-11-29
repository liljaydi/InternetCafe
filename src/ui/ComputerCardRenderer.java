package ui;

import model.Computer;
import model.Session;
import service.SessionService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;

// this class is for rendering each boxes (computers) seen in the dashboard
// configures boxes colors: green (available), red (occupied), and yellow (pending payment)

public class ComputerCardRenderer extends JPanel implements ListCellRenderer<Computer> {
    private static final Color AVAILABLE = new Color(46, 160, 90);
    private static final Color IN_USE = new Color(200, 60, 60);
    private static final Color PENDING_PAYMENT = new Color(230, 180, 50);
    private static final Color SELECTED_OUTLINE = new Color(40, 40, 40);

    private final SessionService sessionService;
    private final JLabel categoryLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel statusLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel nameLabel = new JLabel("", SwingConstants.CENTER);

    public ComputerCardRenderer(SessionService sessionService) {
        this.sessionService = sessionService;

        setLayout(new BorderLayout(0, 4));
        setOpaque(true);

        categoryLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        categoryLabel.setForeground(Color.WHITE);
        statusLabel.setForeground(Color.WHITE);
        nameLabel.setForeground(Color.WHITE);

        add(categoryLabel, BorderLayout.NORTH);
        add(statusLabel, BorderLayout.CENTER);
        add(nameLabel, BorderLayout.SOUTH);
    }

    @Override
    public Component getListCellRendererComponent(
        JList<? extends Computer> list, Computer computer,
        int index, boolean isSelected, boolean cellHasFocus
    ) {
        Session open = sessionService.getOpenSession(computer.getId());
        boolean inUse = open != null && open.isActive();
        boolean pendingPayment = open != null && !open.isActive() && !open.isPaid();
        
        setBackground(
            inUse ? IN_USE 
            : pendingPayment ? PENDING_PAYMENT 
            : AVAILABLE
        );

        categoryLabel.setText(computer.getCategory());

        statusLabel.setText(
            inUse ? Formats.duration(open.getElapsed(LocalDateTime.now()))
            : pendingPayment ? "Pending"
            : "Available"
        );

        nameLabel.setText(computer.getName());

        // the outer border makes the gap between boxes; it turns dark when selected
        Color outline = isSelected ? SELECTED_OUTLINE : list.getBackground();
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(outline, 3),
            new EmptyBorder(6, 6, 6, 6)));
        return this;
    }
}
