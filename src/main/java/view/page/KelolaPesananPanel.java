package view.page;

import dao.LayananDAO;
import dao.PembayaranDAO;
import dao.PesananDAO;
import dao.RiwayatStatusDAO;
import dao.UserDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Layanan;
import model.Pembayaran;
import model.Pesanan;
import model.RiwayatStatus;
import model.User;
import util.CryptoUtil;
import util.Dialog;
import util.Theme;

public class KelolaPesananPanel extends JPanel {

    private static final String FILTER_SEMUA = "Semua Status";
    private static final String FILTER_TINDAKAN = "Perlu Tindakan";

    private static final String[] KOLOM = {
        "ID", "Kode", "Pelanggan", "Akun Valorant", "Layanan",
        "Total", "Status Bayar", "Status Pesanan", "Tanggal"
    };
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ISO_LOCAL_DATE;

    private final PesananDAO pesananDAO;
    private final UserDAO userDAO;
    private final LayananDAO layananDAO;
    private final RiwayatStatusDAO riwayatDAO;
    private final PembayaranDAO pembayaranDAO;

    private final JComboBox<String> cmbFilter = Theme.comboBox(new JComboBox<>());
    private final JTextField txtCari = Theme.field(new JTextField(15));
    private final JTextField txtDari = Theme.field(new JTextField(10));
    private final JTextField txtSampai = Theme.field(new JTextField(10));
    private final DefaultTableModel tableModel = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(tableModel);

    public KelolaPesananPanel(PesananDAO pesananDAO, UserDAO userDAO,
            LayananDAO layananDAO, RiwayatStatusDAO riwayatDAO,
            PembayaranDAO pembayaranDAO) {
        this.pesananDAO = pesananDAO;
        this.userDAO = userDAO;
        this.layananDAO = layananDAO;
        this.riwayatDAO = riwayatDAO;
        this.pembayaranDAO = pembayaranDAO;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(4, 28, 22, 28));

        JPanel utara = new JPanel(new BorderLayout(0, 10));
        utara.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel judulBox = new JPanel();
        judulBox.setOpaque(false);
        judulBox.setLayout(new javax.swing.BoxLayout(judulBox, javax.swing.BoxLayout.Y_AXIS));
        judulBox.add(Theme.label("MANAJEMEN & IDENTIFIKASI PESANAN", Theme.TEXT, 16, true));
        JLabel sub = Theme.label(
                "Identifikasi akun Valorant pelanggan, proses pengerjaan joki, dan lakukan penyelesaian pesanan.",
                Theme.MUTED, 11, false);
        sub.setBorder(new EmptyBorder(4, 0, 0, 0));
        judulBox.add(sub);
        header.add(judulBox, BorderLayout.WEST);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);

        JButton btnDetail = tombol("IDENTIFIKASI / DETAIL", false);
        btnDetail.addActionListener(e -> detail());
        aksi.add(btnDetail);

        JButton btnProses = tombol("PROSES JOKI", false);
        btnProses.addActionListener(e -> prosesPesanan());
        aksi.add(btnProses);

        JButton btnStatus = tombol("UBAH STATUS", false);
        btnStatus.addActionListener(e -> ubahStatus());
        aksi.add(btnStatus);

        JButton btnSelesai = tombol("SELESAIKAN", true);
        btnSelesai.addActionListener(e -> selesaikan());
        aksi.add(btnSelesai);

        JButton btnRefresh = tombol("REFRESH", false);
        btnRefresh.addActionListener(e -> refresh());
        aksi.add(btnRefresh);

        header.add(aksi, BorderLayout.EAST);
        utara.add(header, BorderLayout.NORTH);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filter.setOpaque(false);

        filter.add(Theme.label("Cari:", Theme.MUTED, 11, true));
        txtCari.setMaximumSize(new Dimension(190, 38));
        txtCari.setPreferredSize(new Dimension(190, 38));
        txtCari.setToolTipText("Cari kode pesanan, username, nama pelanggan, akun Valorant, atau layanan");
        txtCari.addActionListener(e -> refresh());
        filter.add(txtCari);

        filter.add(Theme.label("Dari (yyyy-MM-dd):", Theme.MUTED, 11, true));
        txtDari.setMaximumSize(new Dimension(115, 38));
        txtDari.setPreferredSize(new Dimension(115, 38));
        txtDari.addActionListener(e -> refresh());
        filter.add(txtDari);

        filter.add(Theme.label("Sampai:", Theme.MUTED, 11, true));
        txtSampai.setMaximumSize(new Dimension(115, 38));
        txtSampai.setPreferredSize(new Dimension(115, 38));
        txtSampai.addActionListener(e -> refresh());
        filter.add(txtSampai);

        filter.add(Theme.label("Status:", Theme.MUTED, 11, true));
        cmbFilter.setPreferredSize(new Dimension(175, 38));
        cmbFilter.addItem(FILTER_SEMUA);
        cmbFilter.addItem(FILTER_TINDAKAN);
        for (String status : Pesanan.STATUS_LIST) {
            cmbFilter.addItem(status);
        }
        cmbFilter.addActionListener(e -> refresh());
        filter.add(cmbFilter);

        JButton btnCari = tombol("FILTER", false);
        btnCari.addActionListener(e -> refresh());
        filter.add(btnCari);

        JButton btnReset = tombol("RESET", false);
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            txtDari.setText("");
            txtSampai.setText("");
            cmbFilter.setSelectedIndex(0);
            refresh();
        });
        filter.add(btnReset);

        utara.add(filter, BorderLayout.SOUTH);
        add(utara, BorderLayout.NORTH);

        JScrollPane scroll = Theme.scrollTable(tabel);
        int[] lebar = {42, 135, 115, 135, 145, 110, 130, 135, 145};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        tabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tabel.getSelectedRow() >= 0) {
                    detail();
                }
            }
        });

        add(scroll, BorderLayout.CENTER);
        refresh();
    }

    private JButton tombol(String teks, boolean utama) {
        JButton button = Theme.button(teks, utama);
        button.setMaximumSize(new Dimension(175, 38));
        return button;
    }

    private LocalDate parseTanggal(String teks, String label) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(teks.trim(), FORMAT_TANGGAL);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Format tanggal " + label + " tidak valid. Gunakan format yyyy-MM-dd.");
        }
    }

    public final void refresh() {
        tableModel.setRowCount(0);
        try {
            LocalDate dari = parseTanggal(txtDari.getText(), "Dari");
            LocalDate sampai = parseTanggal(txtSampai.getText(), "Sampai");
            if (dari != null && sampai != null && dari.isAfter(sampai)) {
                Dialog.warning(this, "Tanggal 'Dari' tidak boleh melebihi tanggal 'Sampai'.");
                return;
            }

            String filter = String.valueOf(cmbFilter.getSelectedItem());
            List<Pesanan> daftar;
            if (FILTER_SEMUA.equals(filter) || FILTER_TINDAKAN.equals(filter)) {
                daftar = pesananDAO.findAll();
            } else {
                daftar = pesananDAO.findByStatus(filter);
            }

            String cari = txtCari.getText().trim().toLowerCase();

            Map<Integer, User> userCache = new HashMap<>();
            Map<Integer, Layanan> layananCache = new HashMap<>();
            Map<Integer, String> statusBayarMap = new HashMap<>();
            for (Pembayaran b : pembayaranDAO.findAll()) {
                statusBayarMap.putIfAbsent(b.getIdPesanan(), b.getStatusPembayaran());
            }

            for (Pesanan p : daftar) {
                if (FILTER_TINDAKAN.equals(filter)
                        && !Pesanan.MENUNGGU_KONFIRMASI.equals(p.getStatusPesanan())
                        && !Pesanan.DIPROSES.equals(p.getStatusPesanan())) {
                    continue;
                }

                LocalDate tanggal = p.getTanggalPesanan() == null
                        ? null : p.getTanggalPesanan().toLocalDate();
                if (dari != null && (tanggal == null || tanggal.isBefore(dari))) {
                    continue;
                }
                if (sampai != null && (tanggal == null || tanggal.isAfter(sampai))) {
                    continue;
                }

                User u = userCache.computeIfAbsent(p.getIdUser(), userDAO::findById);
                String tampilUser = u == null ? "-" : u.getUsername();
                String namaLengkap = u == null ? "" : u.getNama();

                Layanan l = layananCache.computeIfAbsent(p.getIdLayanan(), layananDAO::findById);
                String layanan = l == null ? "-" : l.getNamaLayanan();
                String statusBayar = statusBayarMap.getOrDefault(p.getId(), "Belum Bayar");

                String gabungan = (p.getKodePesanan() + " " + tampilUser + " " + namaLengkap + " "
                        + p.getIdAkunValorant() + " " + layanan + " "
                        + statusBayar + " " + p.getStatusPesanan()).toLowerCase();
                if (!cari.isEmpty() && !gabungan.contains(cari)) {
                    continue;
                }

                tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getKodePesanan(),
                    tampilUser,
                    p.getIdAkunValorant(),
                    layanan,
                    p.getTotalFormat(),
                    statusBayar,
                    p.getStatusPesanan(),
                    p.getTanggalFormat()
                });
            }
        } catch (IllegalArgumentException ex) {
            Dialog.warning(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal memuat pesanan.\n\n" + ex.getMessage());
        }
    }

    private Pesanan terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            Dialog.warning(this, "Pilih salah satu pesanan terlebih dahulu.");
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

    private boolean pembayaranDikonfirmasi(Pesanan pesanan) {
        return pembayaranDAO.hasConfirmed(pesanan.getId());
    }

    private void prosesPesanan() {
        Pesanan pesanan = terpilih();
        if (pesanan == null) {
            return;
        }
        if (Pesanan.DIPROSES.equals(pesanan.getStatusPesanan())) {
            Dialog.info(this, "Pesanan ini sudah berstatus Diproses.");
            return;
        }
        if (Pesanan.SELESAI.equals(pesanan.getStatusPesanan())
                || Pesanan.DIBATALKAN.equals(pesanan.getStatusPesanan())) {
            Dialog.warning(this, "Pesanan sudah berstatus " + pesanan.getStatusPesanan() + ".");
            return;
        }
        if (!pembayaranDikonfirmasi(pesanan)) {
            Dialog.warning(this, "Pembayaran pesanan " + pesanan.getKodePesanan()
                    + " belum dikonfirmasi.\nSilakan verifikasi pembayaran di menu Pembayaran terlebih dahulu.");
            return;
        }
        if (!Dialog.confirm(this, "Mulai proses pengerjaan joki untuk pesanan "
                + pesanan.getKodePesanan() + " (Akun: " + pesanan.getIdAkunValorant() + ")?")) {
            return;
        }
        try {
            pesananDAO.updateStatus(pesanan.getId(), Pesanan.DIPROSES);
            Dialog.info(this, "Pesanan " + pesanan.getKodePesanan() + " kini berstatus DIPROSES.");
            refresh();
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal memproses pesanan.\n\n" + ex.getMessage());
        }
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
        gbc.insets = new Insets(4, 6, 4, 6);

        panel.add(new JLabel("<html><b>Kode Pesanan:</b> " + pesanan.getKodePesanan() + "</html>"), gbc);
        gbc.gridy++;
        panel.add(new JLabel("<html><b>Akun Valorant:</b> " + pesanan.getIdAkunValorant() + "</html>"), gbc);
        gbc.gridy++;
        panel.add(new JLabel("<html><b>Status Saat Ini:</b> " + pesanan.getStatusPesanan() + "</html>"), gbc);
        gbc.gridy++;
        panel.add(new JLabel("<html><b>Pilih Status Baru:</b></html>"), gbc);
        gbc.gridx = 1;
        panel.add(cmbStatus, gbc);

        int pilihan = JOptionPane.showConfirmDialog(this, panel, "Ubah Status Pesanan",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        String statusBaru = String.valueOf(cmbStatus.getSelectedItem());
        if ((Pesanan.DIPROSES.equals(statusBaru) || Pesanan.SELESAI.equals(statusBaru))
                && !pembayaranDikonfirmasi(pesanan)) {
            Dialog.warning(this, "Pembayaran belum dikonfirmasi admin.\n"
                    + "Status tidak dapat diubah menjadi '" + statusBaru + "' sebelum pembayaran dikonfirmasi.");
            return;
        }

        try {
            pesananDAO.updateStatus(pesanan.getId(), statusBaru);
            Dialog.info(this, "Status pesanan diubah menjadi " + statusBaru
                    + ".\nPerubahan tercatat di riwayat status.");
            refresh();
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal mengubah status.\n\n" + ex.getMessage());
        }
    }

    private void selesaikan() {
        Pesanan pesanan = terpilih();
        if (pesanan == null) {
            return;
        }
        if (Pesanan.SELESAI.equals(pesanan.getStatusPesanan())) {
            Dialog.info(this, "Pesanan ini sudah selesai.");
            return;
        }
        if (Pesanan.DIBATALKAN.equals(pesanan.getStatusPesanan())) {
            Dialog.warning(this, "Pesanan yang sudah dibatalkan tidak dapat diselesaikan.");
            return;
        }
        if (!pembayaranDikonfirmasi(pesanan)) {
            Dialog.warning(this, "Pembayaran belum dikonfirmasi admin.\n"
                    + "Verifikasi pembayaran terlebih dahulu sebelum menyelesaikan pesanan.");
            return;
        }

        User pelanggan = userDAO.findById(pesanan.getIdUser());
        Layanan layanan = layananDAO.findById(pesanan.getIdLayanan());
        String infoLayanan = layanan == null ? "-"
                : layanan.getNamaLayanan() + " (" + layanan.getRankAwal() + " -> " + layanan.getRankTujuan() + ")";

        String ringkasan = "Konfirmasi Penyelesaian Pesanan Joki:\n\n"
                + "Kode Pesanan : " + pesanan.getKodePesanan() + "\n"
                + "Pelanggan    : " + (pelanggan == null ? "-" : pelanggan.getNama() + " (@" + pelanggan.getUsername() + ")") + "\n"
                + "Akun Valorant: " + pesanan.getIdAkunValorant() + "\n"
                + "Target Joki  : " + infoLayanan + "\n"
                + "Total Biaya  : " + pesanan.getTotalFormat() + "\n\n"
                + "Pastikan rank tujuan pelanggan telah tercapai. Tandai pesanan sebagai SELESAI?";

        int pilihan = JOptionPane.showConfirmDialog(this, ringkasan,
                "Penyelesaian Admin", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            pesananDAO.updateStatus(pesanan.getId(), Pesanan.SELESAI);
            Dialog.info(this, "Pesanan " + pesanan.getKodePesanan()
                    + " berhasil ditandai SELESAI.\nPerubahan telah dicatat di riwayat status.");
            refresh();
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal menyelesaikan pesanan.\n\n" + ex.getMessage());
        }
    }

    private void salinKeClipboard(String teks, String label) {
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(teks), null);
        Dialog.info(this, label + " berhasil disalin ke clipboard.");
    }

    private void detail() {
        Pesanan p = terpilih();
        if (p == null) {
            return;
        }

        User user = userDAO.findById(p.getIdUser());
        Layanan layanan = layananDAO.findById(p.getIdLayanan());
        String plainPassword = CryptoUtil.decrypt(p.getPasswordValorant());

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 6, 4, 6);

        baris(panel, gbc, "Kode Pesanan", p.getKodePesanan());
        baris(panel, gbc, "Pelanggan", user == null ? "-"
                : user.getNama() + " (@" + user.getUsername() + ")");
        baris(panel, gbc, "Paket Layanan", layanan == null ? "-"
                : layanan.getNamaLayanan() + " (" + layanan.getRankAwal() + " -> " + layanan.getRankTujuan() + ")");

        JPanel akunPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JTextField txtAkun = new JTextField(p.getIdAkunValorant(), 20);
        txtAkun.setEditable(false);
        JButton btnSalinAkun = new JButton("Salin ID");
        btnSalinAkun.addActionListener(e -> salinKeClipboard(p.getIdAkunValorant(), "ID Akun Valorant"));
        akunPanel.add(txtAkun);
        akunPanel.add(btnSalinAkun);
        barisKomponen(panel, gbc, "ID Akun Valorant", akunPanel);

        JPasswordField password = new JPasswordField(plainPassword, 20);
        password.setEditable(false);
        char defaultEcho = password.getEchoChar();
        JCheckBox tampilkan = new JCheckBox("Tampilkan");
        tampilkan.addActionListener(e -> password.setEchoChar(tampilkan.isSelected() ? '\0' : defaultEcho));
        JButton btnSalinPass = new JButton("Salin Password");
        btnSalinPass.addActionListener(e -> salinKeClipboard(plainPassword, "Password Valorant"));
        JPanel passwordPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        passwordPanel.add(password);
        passwordPanel.add(tampilkan);
        passwordPanel.add(btnSalinPass);
        barisKomponen(panel, gbc, "Password Valorant", passwordPanel);

        baris(panel, gbc, "Total Tagihan", p.getTotalFormat());
        baris(panel, gbc, "Status Pesanan", p.getStatusPesanan());
        baris(panel, gbc, "Tanggal Pesanan", p.getTanggalFormat());

        List<Pembayaran> pembayaranList = pembayaranDAO.findByPesanan(p.getId());
        if (pembayaranList.isEmpty()) {
            baris(panel, gbc, "Data Pembayaran", "Belum ada pembayaran terkirim");
        } else {
            for (Pembayaran b : pembayaranList) {
                baris(panel, gbc, "Data Pembayaran", b.getMetode() + " | " + b.getNominalFormat()
                        + " | " + b.getStatusPembayaran() + " | " + b.getTanggalFormat());
            }
        }

        DefaultTableModel riwayatModel = new DefaultTableModel(
                new String[]{"Status Lama", "Status Baru", "Waktu Perubahan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (RiwayatStatus r : riwayatDAO.findByPesanan(p.getId())) {
            riwayatModel.addRow(new Object[]{
                r.getStatusLama() == null ? "-" : r.getStatusLama(),
                r.getStatusBaru(),
                r.getWaktuFormat()
            });
        }
        JTable riwayat = new JTable(riwayatModel);
        riwayat.setRowHeight(24);
        JScrollPane scrollRiwayat = new JScrollPane(riwayat);
        scrollRiwayat.setPreferredSize(new Dimension(560, 130));

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 6, 4, 6);
        panel.add(new JLabel("<html><b>Riwayat Perubahan Status:</b></html>"), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(2, 6, 4, 6);
        panel.add(scrollRiwayat, gbc);

        JOptionPane.showMessageDialog(this, panel,
                "Identifikasi & Detail Pesanan - " + p.getKodePesanan(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void baris(JPanel panel, GridBagConstraints gbc, String label, String nilai) {
        barisKomponen(panel, gbc, label, new JLabel(nilai == null ? "-" : nilai));
    }

    private void barisKomponen(JPanel panel, GridBagConstraints gbc, String label,
            java.awt.Component komponen) {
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
}
