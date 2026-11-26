package view.page;

import dao.LayananDAO;
import dao.PesananDAO;
import dao.RiwayatStatusDAO;
import dao.UserDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Layanan;
import model.Pesanan;
import model.RiwayatStatus;
import model.User;
import util.Dialog;
import util.Theme;

/** Panel admin untuk melihat, mencari, dan mengubah status pesanan. */
public class KelolaPesananPanel extends JPanel {

    private static final String[] KOLOM = {
        "ID", "Kode", "User", "Layanan", "Total", "Status", "Tanggal"
    };

    private final PesananDAO pesananDAO;
    private final UserDAO userDAO;
    private final LayananDAO layananDAO;
    private final RiwayatStatusDAO riwayatDAO;

    private final JComboBox<String> cmbFilter = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(tableModel);

    public KelolaPesananPanel(PesananDAO pesananDAO, UserDAO userDAO,
            LayananDAO layananDAO, RiwayatStatusDAO riwayatDAO) {
        this.pesananDAO = pesananDAO;
        this.userDAO = userDAO;
        this.layananDAO = layananDAO;
        this.riwayatDAO = riwayatDAO;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(4, 28, 22, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.label("KELOLA PESANAN", Theme.TEXT, 16, true), BorderLayout.WEST);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);

        cmbFilter.addItem("Semua");
        for (String status : Pesanan.STATUS_LIST) {
            cmbFilter.addItem(status);
        }
        cmbFilter.addActionListener(e -> refresh());
        aksi.add(cmbFilter);

        JButton btnDetail = tombol("DETAIL", false);
        btnDetail.addActionListener(e -> detail());
        aksi.add(btnDetail);

        JButton btnStatus = tombol("UBAH STATUS", true);
        btnStatus.addActionListener(e -> ubahStatus());
        aksi.add(btnStatus);

        JButton btnRefresh = tombol("REFRESH", false);
        btnRefresh.addActionListener(e -> refresh());
        aksi.add(btnRefresh);

        header.add(aksi, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        tabel.setRowHeight(30);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setBackground(Theme.CARD);
        tabel.setForeground(Theme.TEXT);
        tabel.setGridColor(Theme.BORDER);
        tabel.setSelectionBackground(Theme.RED);
        tabel.setSelectionForeground(Theme.TEXT);
        tabel.setFont(Theme.regular(12));
        tabel.getTableHeader().setFont(Theme.bold(11));
        tabel.getTableHeader().setBackground(Theme.SIDEBAR);
        tabel.getTableHeader().setForeground(Theme.TEXT);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(160);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(6).setPreferredWidth(160);

        tabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tabel.getSelectedRow() >= 0) {
                    detail();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBackground(Theme.CARD);
        scroll.getViewport().setBackground(Theme.CARD);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private JButton tombol(String teks, boolean utama) {
        JButton button = Theme.button(teks, utama);
        button.setMaximumSize(new Dimension(160, 40));
        return button;
    }

    public final void refresh() {
        tableModel.setRowCount(0);
        try {
            String filter = String.valueOf(cmbFilter.getSelectedItem());
            List<Pesanan> daftar = "Semua".equals(filter)
                    ? pesananDAO.findAll() : pesananDAO.findByStatus(filter);

            Map<Integer, String> namaUser = new HashMap<>();
            Map<Integer, String> namaLayanan = new HashMap<>();
            for (Pesanan p : daftar) {
                String user = namaUser.computeIfAbsent(p.getIdUser(), id -> {
                    User u = userDAO.findById(id);
                    return u == null ? "-" : u.getUsername();
                });
                String layanan = namaLayanan.computeIfAbsent(p.getIdLayanan(), id -> {
                    Layanan l = layananDAO.findById(id);
                    return l == null ? "-" : l.getNamaLayanan();
                });
                tableModel.addRow(new Object[]{
                    p.getId(), p.getKodePesanan(), user, layanan,
                    p.getTotalFormat(), p.getStatusPesanan(), p.getTanggalFormat()
                });
            }
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal memuat pesanan.\n\n" + ex.getMessage());
        }
    }

    private Pesanan terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            Dialog.warning(this, "Pilih pesanan terlebih dahulu.");
            return null;
        }
        int id = (int) tableModel.getValueAt(baris, 0);
        Pesanan pesanan = pesananDAO.findById(id);
        if (pesanan == null) {
            Dialog.warning(this, "Pesanan tidak ditemukan. Silakan refresh.");
            refresh();
        }
        return pesanan;
    }

    private void ubahStatus() {
        Pesanan pesanan = terpilih();
        if (pesanan == null) {
            return;
        }

        JComboBox<String> cmbStatus = new JComboBox<>(Pesanan.STATUS_LIST);
        cmbStatus.setSelectedItem(pesanan.getStatusPesanan());

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 4, 4, 4);
        panel.add(Theme.label("Pesanan: " + pesanan.getKodePesanan(), Theme.TEXT, 12, true), gbc);
        gbc.gridy++;
        panel.add(Theme.label("Status saat ini: " + pesanan.getStatusPesanan(),
                Theme.MUTED, 11, false), gbc);
        gbc.gridy++;
        panel.add(Theme.label("Status baru", Theme.MUTED, 11, true), gbc);
        gbc.gridx = 1;
        panel.add(cmbStatus, gbc);

        int pilihan = JOptionPane.showConfirmDialog(this, panel, "Ubah Status Pesanan",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        String statusBaru = String.valueOf(cmbStatus.getSelectedItem());
        try {
            pesananDAO.updateStatus(pesanan.getId(), statusBaru);
            Dialog.info(this, "Status pesanan diubah menjadi " + statusBaru
                    + ".\nPerubahan tercatat di riwayat status.");
            refresh();
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal mengubah status.\n\n" + ex.getMessage());
        }
    }

    private void detail() {
        Pesanan p = terpilih();
        if (p == null) {
            return;
        }

        User user = userDAO.findById(p.getIdUser());
        Layanan layanan = layananDAO.findById(p.getIdLayanan());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.CARD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);

        baris(panel, gbc, "Kode Pesanan", p.getKodePesanan());
        baris(panel, gbc, "User", user == null ? "-" : user.getUsername());
        baris(panel, gbc, "Layanan", layanan == null ? "-" : layanan.getNamaLayanan());
        baris(panel, gbc, "Akun Valorant", p.getIdAkunValorant());
        baris(panel, gbc, "Password Valorant", p.getPasswordValorant());
        baris(panel, gbc, "Total", p.getTotalFormat());
        baris(panel, gbc, "Status", p.getStatusPesanan());
        baris(panel, gbc, "Tanggal", p.getTanggalFormat());

        DefaultTableModel riwayatModel = new DefaultTableModel(
                new String[]{"Status Lama", "Status Baru", "Waktu"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (RiwayatStatus r : riwayatDAO.findByPesanan(p.getId())) {
            riwayatModel.addRow(new Object[]{
                r.getStatusLama() == null ? "-" : r.getStatusLama(),
                r.getStatusBaru(), r.getWaktuFormat()
            });
        }
        JTable riwayat = new JTable(riwayatModel);
        riwayat.setRowHeight(24);
        JScrollPane scrollRiwayat = new JScrollPane(riwayat);
        scrollRiwayat.setPreferredSize(new java.awt.Dimension(520, 130));

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.insets = new Insets(12, 4, 4, 4);
        panel.add(Theme.label("RIWAYAT STATUS", Theme.TEXT, 11, true), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(4, 4, 4, 4);
        panel.add(scrollRiwayat, gbc);

        JOptionPane.showMessageDialog(this, panel, "Detail Pesanan",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void baris(JPanel panel, GridBagConstraints gbc, String label, String nilai) {
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(Theme.label(label, Theme.MUTED, 11, true), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(nilai == null ? "-" : nilai), gbc);
        gbc.gridy++;
    }
}
