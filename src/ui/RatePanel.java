package ui;

import service.RateService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.ParseException;
import java.util.LinkedHashMap;
import java.util.Map;

// displays the UI for configuring computer rates (standard, gaming, premium)

public class RatePanel extends JPanel {
    private final RateService rateService;
    private final Map<String, JSpinner> spinners = new LinkedHashMap<>();

    public RatePanel(RateService rateService) {
        this.rateService = rateService;

        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Hourly Rates"), new EmptyBorder(5, 10, 10, 10)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;
        for (String category : RateService.CATEGORIES) {
            JSpinner spinner = new JSpinner(
                new SpinnerNumberModel(rateService.getRate(category), 0.01, 100000.0, 1.0));
            spinner.setEditor(new JSpinner.NumberEditor(spinner, "0.00"));
            spinners.put(category, spinner);

            gbc.gridy = row++;
            gbc.gridx = 0; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
            add(new JLabel(category), gbc);
            gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
            add(spinner, gbc);
            gbc.gridx = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
            add(new JLabel("/hr"), gbc);
        }

        JLabel note = new JLabel("New rates apply to sessions started later.");
        gbc.gridy = row++;
        gbc.gridx = 0; gbc.gridwidth = 3; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 4, 0);
        add(note, gbc);

        JButton saveButton = new JButton("Save Rates");
        saveButton.addActionListener(e -> saveRates());
        gbc.gridy = row;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(saveButton, gbc);
    }

    private void saveRates() {
        Map<String, Double> rates = new LinkedHashMap<>();
        try {
            for (Map.Entry<String, JSpinner> entry : spinners.entrySet()) {
                entry.getValue().commitEdit();   // makes sure typed text is read
                rates.put(entry.getKey(), ((Number) entry.getValue().getValue()).doubleValue());
            }
            rateService.setRates(rates);
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Enter valid numbers for the rates.",
                "Validation", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                "Validation", JOptionPane.WARNING_MESSAGE);
        }
    }
}