package util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

public final class Theme {

    public static final Color BG = new Color(0x16, 0x16, 0x1A);
    public static final Color SIDEBAR = new Color(0x1B, 0x1B, 0x21);
    public static final Color CARD = new Color(0x1F, 0x1F, 0x26);
    public static final Color FIELD = new Color(0x1D, 0x1D, 0x24);
    public static final Color BORDER = new Color(0x3B, 0x3B, 0x45);
    public static final Color TEXT = new Color(0xF2, 0xF2, 0xF4);
    public static final Color MUTED = new Color(0x9A, 0x9A, 0xA6);
    public static final Color RED = new Color(0xA8, 0x1C, 0x25);
    public static final Color GREEN = new Color(0x22, 0x8B, 0x57);
    public static final Color AMBER = new Color(0xC9, 0x8A, 0x1E);

    private Theme() {
    }

    public static Font regular(int ukuran) {
        return new Font("Segoe UI", Font.PLAIN, ukuran);
    }

    public static Font bold(int ukuran) {
        return new Font("Segoe UI", Font.BOLD, ukuran);
    }

    public static JLabel label(String teks, Color warna, int ukuran, boolean tebal) {
        JLabel label = new JLabel(teks);
        label.setFont(tebal ? bold(ukuran) : regular(ukuran));
        label.setForeground(warna);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    public static <T extends JTextField> T field(T field) {
        field.setBackground(FIELD);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setFont(regular(13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    public static JTextArea textArea(JTextArea area) {
        area.setBackground(FIELD);
        area.setForeground(TEXT);
        area.setCaretColor(TEXT);
        area.setFont(regular(13));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        return area;
    }

    public static <E> JComboBox<E> comboBox(JComboBox<E> combo) {
        combo.setBackground(FIELD);
        combo.setForeground(TEXT);
        combo.setFont(regular(12));
        combo.setPreferredSize(new Dimension(170, 38));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return combo;
    }

    public static JCheckBox checkBox(String teks) {
        JCheckBox cb = new JCheckBox(teks);
        cb.setOpaque(false);
        cb.setForeground(MUTED);
        cb.setFont(regular(11));
        cb.setFocusPainted(false);
        cb.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return cb;
    }

    public static JButton button(String teks, boolean utama) {
        JButton button = new JButton(teks);
        button.setFont(bold(12));
        button.setForeground(TEXT);
        button.setBackground(utama ? RED : CARD);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(utama ? RED : BORDER),
                BorderFactory.createEmptyBorder(9, 14, 9, 14)));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    public static void styleTable(JTable tabel) {
        tabel.setRowHeight(30);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setBackground(CARD);
        tabel.setForeground(TEXT);
        tabel.setGridColor(BORDER);
        tabel.setSelectionBackground(RED);
        tabel.setSelectionForeground(TEXT);
        tabel.setFont(regular(12));
        tabel.setFillsViewportHeight(true);
        tabel.getTableHeader().setFont(bold(11));
        tabel.getTableHeader().setBackground(SIDEBAR);
        tabel.getTableHeader().setForeground(TEXT);
        tabel.getTableHeader().setReorderingAllowed(false);
    }

    public static JScrollPane scrollTable(JTable tabel) {
        styleTable(tabel);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBackground(CARD);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        return scroll;
    }

    public static String formatRupiah(BigDecimal nilai) {
        if (nilai == null) {
            return "Rp0,00";
        }
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).format(nilai);
    }
}
