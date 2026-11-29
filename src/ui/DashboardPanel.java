package ui;

import model.Computer;
import model.Session;
import service.ComputerService;
import service.SessionService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;

public class DashboardPanel extends JPanel {
    // constants
    private static final int FORM_WIDTH = 320;
    private static final int BOX_WIDTH = 130;
    private static final int BOX_HEIGHT = 90;
    private enum ViewState { NO_SELECTION, IDLE, ACTIVE, PENDING_PAYMENT }
    private final ComputerService computerService;
    private final SessionService sessionService;

    // components
    private final DefaultListModel<Computer> listModel = new DefaultListModel<>();
    private JList<Computer> list;
    private final JLabel nameLabel = new JLabel(" ");
    private final JLabel categoryLabel = new JLabel(" ");
    private final JLabel statusLabel = new JLabel(" ");
    private final JPanel infoPanel = new JPanel(new GridBagLayout());
    private final InfoRow customerRow = new InfoRow();
    private final InfoRow startRow = new InfoRow();
    private final InfoRow endRow = new InfoRow();
    private final InfoRow durationRow = new InfoRow();
    private final InfoRow costRow = new InfoRow();
    private JButton actionButton;

    public DashboardPanel(ComputerService computerService, SessionService sessionService) {
        this.computerService = computerService;
        this.sessionService = sessionService;

        // creates a panel for computers state (computers are displayes as boxes in dashboard)
        // and for starting/ending session, as well as payment summary 
        
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 0, 20, 20));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(15, 15));

        // createBoxPanel() creates the panel for displaying computers
        // createFormPanel() creates the form for making sessions

        content.add(createBoxesPanel(), BorderLayout.CENTER);
        content.add(createFormPanel(), BorderLayout.EAST);
        add(content, BorderLayout.CENTER);
        refresh();

        // once per second: redraw the boxes, update elapsed time, and calculate cost
        new Timer(1000, e -> tick()).start();
    }

    // computer boxes (left side)
    private JPanel createBoxesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Computers"));

        list = new JList<>(listModel);
        list.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        list.setVisibleRowCount(-1);
        list.setFixedCellWidth(BOX_WIDTH);
        list.setFixedCellHeight(BOX_HEIGHT);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new ComputerCardRenderer(sessionService));
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) refreshForm();
        });

        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        return panel;
    }

    // session form (right side)
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Session"), new EmptyBorder(5, 10, 10, 10)));
        panel.setPreferredSize(new Dimension(FORM_WIDTH, 0));
        panel.setMinimumSize(new Dimension(FORM_WIDTH, 0));

        // header: name, category, status
        nameLabel.setFont(new Font("Arial", Font.BOLD, 18));
        JPanel header = new JPanel(new GridLayout(0, 1, 0, 2));
        header.add(nameLabel);
        header.add(categoryLabel);
        header.add(statusLabel);
        panel.add(header, BorderLayout.NORTH);

        // center: session info rows (empty when there is no session)
        addInfoRow(customerRow, 0);
        addInfoRow(startRow, 1);
        addInfoRow(endRow, 2);
        addInfoRow(durationRow, 3);
        addInfoRow(costRow, 4);
        JPanel center = new JPanel(new BorderLayout());
        center.add(infoPanel, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);

        // one button whose meaning depends on the state
        actionButton = new JButton("Start Session");
        actionButton.addActionListener(e -> onAction());
        panel.add(actionButton, BorderLayout.SOUTH);
        return panel;
    }

    // helper
    private void addInfoRow(InfoRow row, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = y;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 0, 4, 10);

        gbc.gridx = 0;
        infoPanel.add(row.caption, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        infoPanel.add(row.value, gbc);
    }

    // reloads the boxes and the form, keeping the selected computer.
    // mainFrame calls this when the Dashboard is shown (computers may have changed).
    public void refresh() {
        Computer selected = list.getSelectedValue();
        int selectedId = (selected == null) ? -1 : selected.getId();

        listModel.clear();
        for (Computer c : computerService.getAllComputers()) {
            listModel.addElement(c);
        }

        for (int i = 0; i < listModel.size(); i++) {
            if (listModel.get(i).getId() == selectedId) {
                list.setSelectedIndex(i);
                break;
            }
        }
        refreshForm();
    }

    // The state comes from the session service, never stored in the UI.
    private ViewState currentState() {
        Computer computer = list.getSelectedValue();
        if (computer == null) return ViewState.NO_SELECTION;

        Session open = sessionService.getOpenSession(computer.getId());
        if (open == null) return ViewState.IDLE;
        return open.isActive() ? ViewState.ACTIVE : ViewState.PENDING_PAYMENT;
    }

    private void refreshForm() {
        Computer computer = list.getSelectedValue();
        ViewState state = currentState();

        if (computer == null) {
            nameLabel.setText("No computer selected");
            categoryLabel.setText(" ");
            statusLabel.setText(" ");
        } else {
            nameLabel.setText(computer.getName());
            categoryLabel.setText(computer.getCategory());
        }

        customerRow.hide();
        startRow.hide();
        endRow.hide();
        durationRow.hide();
        costRow.hide();

        switch (state) {
            case NO_SELECTION:
                actionButton.setText("Start Session");
                actionButton.setEnabled(false);
                break;
            case IDLE:
                statusLabel.setText("Available");
                actionButton.setText("Start Session");
                actionButton.setEnabled(true);
                break;
            case ACTIVE:
                statusLabel.setText("In use");
                actionButton.setText("End Session");
                actionButton.setEnabled(true);
                showSessionRows(sessionService.getOpenSession(computer.getId()), state);
                break;
            case PENDING_PAYMENT:
                statusLabel.setText("Payment pending");
                actionButton.setText("Confirm Payment");
                actionButton.setEnabled(true);
                showSessionRows(sessionService.getOpenSession(computer.getId()), state);
                break;
        }

        infoPanel.revalidate();
        infoPanel.repaint();
    }

    private void showSessionRows(Session s, ViewState state) {
        LocalDateTime now = LocalDateTime.now();
        customerRow.show("Customer", s.getCustomerName());
        startRow.show("Start time", Formats.dateTime(s.getStartTime()));

        if (state == ViewState.ACTIVE) {
            durationRow.show("Elapsed", Formats.duration(s.getElapsed(now)));
            costRow.show("Current cost", Formats.money(s.getCost(now)));
        } else {
            endRow.show("End time", Formats.dateTime(s.getEndTime()));
            durationRow.show("Duration", Formats.duration(s.getElapsed(now)));
            costRow.show("Total cost", Formats.money(s.getCost(now)));
        }
    }

    // button click: the service does the work, the panel only reacts
    private void onAction() {
        Computer computer = list.getSelectedValue();
        if (computer == null) return;

        try {
            switch (currentState()) {
                case IDLE:
                    sessionService.startSession(computer.getId());
                    break;
                case ACTIVE:
                    sessionService.endSession(computer.getId());
                    break;
                case PENDING_PAYMENT:
                    sessionService.confirmPayment(computer.getId());
                    break;
                default:
                    break;
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                "Session", JOptionPane.WARNING_MESSAGE);
        }

        list.repaint();
        refreshForm();
    }

    // runs every second
    private void tick() {
        // box colors and live timers
        list.repaint();

        if (currentState() == ViewState.ACTIVE) {
            Session s = sessionService.getOpenSession(list.getSelectedValue().getId());
            LocalDateTime now = LocalDateTime.now();
            durationRow.value.setText(Formats.duration(s.getElapsed(now)));
            costRow.value.setText(Formats.money(s.getCost(now)));
        }
    }

    // one "caption: value" line in the form
    private static class InfoRow {
        final JLabel caption = new JLabel();
        final JLabel value = new JLabel();

        void show(String captionText, String valueText) {
            caption.setText(captionText);
            value.setText(valueText);
            caption.setVisible(true);
            value.setVisible(true);
        }

        void hide() {
            caption.setVisible(false);
            value.setVisible(false);
        }
    }
}