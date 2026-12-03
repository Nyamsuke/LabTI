package util;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.JPanel;

public final class FormUtil {

    private FormUtil() {
    }

    public static void baris(JPanel panel, GridBagConstraints gbc, String label, String nilai) {
        barisKomponen(panel, gbc, label, new JLabel(nilai == null ? "-" : nilai));
    }

    public static void barisKomponen(JPanel panel, GridBagConstraints gbc, String label,
            Component komponen) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("<html><b>" + label + "</b></html>"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(komponen, gbc);
        gbc.gridy++;
    }

    public static void tambahBaris(JPanel panel, GridBagConstraints gbc, String label,
            Component field) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 4, 6, 16);
        panel.add(Theme.label(label, Theme.MUTED, 11, true), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.insets = new Insets(6, 4, 6, 4);
        panel.add(field, gbc);
        gbc.gridy++;
    }
}
