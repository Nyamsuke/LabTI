package view.page;

import dao.LayananDAO;
import dao.PembayaranDAO;
import dao.PesananDAO;
import dao.UserDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Layanan;
import model.Pembayaran;
import model.Pesanan;
import model.User;
import util.Dialog;
import util.Theme;

public class KelolaPembayaranPanel extends JPanel {

    private static final String[] KOLOM = {
        "ID", "Kode Pesanan", "Pelanggan", "Layanan", "Metode", "Nominal",
        "Status Bayar", "Status Pesanan", "Tanggal Bayar"
    };
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ISO_LOCAL_DATE;

    private final PembayaranDAO pembayaranDAO;
    private final PesananDAO pesananDAO;
    private final UserDAO userDAO;
    private final LayananDAO layananDAO;

    private final JComboBox<String> cmbStatus = Theme.comboBox(new JComboBox<>());
    private final JComboBox<String> cmbMetode = Theme.comboBox(new JComboBox<>());
    private final JTextField txtCari = Theme.field(new JTextField(14));
    private final JTextField txtDari = Theme.field(new JTextField(10));
    private final JTextField txtSampai = Theme.field(new JTextField(10));
    private final JLabel lblRingkasan = Theme.label("Total Dikonfirmasi: Rp0,00", Theme.TEXT, 12, true);

    private final DefaultTableModel tableModel = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(tableModel);

    public KelolaPembayaranPanel(PembayaranDAO pembayaranDAO, PesananDAO pesananDAO,
            UserDAO userDAO, LayananDAO layananDAO) {
        this.pembayaranDAO = pembayaranDAO;
        this.pesananDAO = pesananDAO;
        this.userDAO = userDAO;
        this.layananDAO = layananDAO;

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
        judulBox.add(Theme.label("VERIFIKASI & RIWAYAT PEMBAYARAN", Theme.TEXT, 16, true));
        JLabel sub = Theme.label(
                "Verifikasi pembayaran pelanggan agar pesanan otomatis masuk ke tahap pengerjaan joki.",
                Theme.MUTED, 11, false);
        sub.setBorder(new EmptyBorder(4, 0, 0, 0));
        judulBox.add(sub);
        header.add(judulBox, BorderLayout.WEST);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);

        JButton btnKonfirmasi = tombol("KONFIRMASI BAYAR", true);
        btnKonfirmasi.addActionListener(e -> verifikasi(Pembayaran.DIKONFIRMASI));
        aksi.add(btnKonfirmasi);

        JButton btnTolak = tombol("TOLAK BAYAR", false);
        btnTolak.addActionListener(e -> verifikasi(Pembayaran.DITOLAK));
        aksi.add(btnTolak);

        JButton btnRefresh = tombol("REFRESH", false);
        btnRefresh.addActionListener(e -> refresh());
        aksi.add(btnRefresh);

        header.add(aksi, BorderLayout.EAST);
        utara.add(header, BorderLayout.NORTH);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filter.setOpaque(false);

        filter.add(Theme.label("Cari:", Theme.MUTED, 11, true));
        txtCari.setMaximumSize(new Dimension(170, 38));
        txtCari.setPreferredSize(new Dimension(170, 38));
        txtCari.addActionListener(e -> refresh());
        filter.add(txtCari);

        filter.add(Theme.label("Dari:", Theme.MUTED, 11, true));
        txtDari.setPreferredSize(new Dimension(110, 38));
        txtDari.setMaximumSize(new Dimension(110, 38));
        txtDari.addActionListener(e -> refresh());
        filter.add(txtDari);

        filter.add(Theme.label("Sampai:", Theme.MUTED, 11, true));
        txtSampai.setPreferredSize(new Dimension(110, 38));
        txtSampai.setMaximumSize(new Dimension(110, 38));
        txtSampai.addActionListener(e -> refresh());
        filter.add(txtSampai);

        cmbMetode.setPreferredSize(new Dimension(145, 38));
        cmbMetode.addItem("Semua Metode");
        for (String m : PembayaranPanel.METODE) {
            cmbMetode.addItem(m);
        }
        cmbMetode.addActionListener(e -> refresh());
        filter.add(cmbMetode);

        cmbStatus.setPreferredSize(new Dimension(170, 38));
        cmbStatus.addItem("Semua Status");
        for (String status : Pembayaran.STATUS_LIST) {
            cmbStatus.addItem(status);
        }
        cmbStatus.addActionListener(e -> refresh());
        filter.add(cmbStatus);

        JButton btnCari = tombol("FILTER", false);
        btnCari.addActionListener(e -> refresh());
        filter.add(btnCari);

        JButton btnReset = tombol("RESET", false);
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            txtDari.setText("");
            txtSampai.setText("");
            cmbMetode.setSelectedIndex(0);
            cmbStatus.setSelectedIndex(0);
            refresh();
        });
        filter.add(btnReset);

        utara.add(filter, BorderLayout.SOUTH);
        add(utara, BorderLayout.NORTH);

        JScrollPane scroll = Theme.scrollTable(tabel);
        int[] lebar = {42, 140, 105, 145, 105, 115, 140, 145, 150};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        footer.setOpaque(false);
        footer.add(lblRingkasan);
        add(footer, BorderLayout.SOUTH);

        refresh();
    }

    private JButton tombol(String teks, boolean utama) {
        JButton button = Theme.button(teks, utama);
        button.setMaximumSize(new Dimension(170, 38));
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
                    "Format tanggal " + label + " tidak valid. Gunakan yyyy-MM-dd.");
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

            String status = String.valueOf(cmbStatus.getSelectedItem());
            String metodeFilter = String.valueOf(cmbMetode.getSelectedItem());
            String cari = txtCari.getText().trim().toLowerCase();

            Map<Integer, Pesanan> pesananMap = new HashMap<>();
            for (Pesanan p : pesananDAO.findAll()) {
                pesananMap.put(p.getId(), p);
            }
            Map<Integer, String> userMap = new HashMap<>();
            Map<Integer, String> layananMap = new HashMap<>();

            BigDecimal totalSah = BigDecimal.ZERO;
            int jumlahBaris = 0;

            List<Pembayaran> daftar = pembayaranDAO.findAll();
            for (Pembayaran b : daftar) {
                Pesanan p = pesananMap.get(b.getIdPesanan());
                if (p == null) {
                    continue;
                }
                LocalDate tgl = b.getTanggalPembayaran() == null
                        ? null : b.getTanggalPembayaran().toLocalDate();
                if (dari != null && (tgl == null || tgl.isBefore(dari))) {
                    continue;
                }
                if (sampai != null && (tgl == null || tgl.isAfter(sampai))) {
                    continue;
                }
                if (!"Semua Status".equals(status) && !status.equals(b.getStatusPembayaran())) {
                    continue;
                }
                if (!"Semua Metode".equals(metodeFilter) && !metodeFilter.equalsIgnoreCase(b.getMetode())) {
                    continue;
                }
                String user = userMap.computeIfAbsent(p.getIdUser(), id -> {
                    User u = userDAO.findById(id);
                    return u == null ? "-" : u.getUsername();
                });
                String layanan = layananMap.computeIfAbsent(p.getIdLayanan(), id -> {
                    Layanan l = layananDAO.findById(id);
                    return l == null ? "-" : l.getNamaLayanan();
                });
                String gabungan = (p.getKodePesanan() + " " + user + " " + layanan + " "
                        + b.getMetode() + " " + b.getStatusPembayaran()
                        + " " + p.getStatusPesanan()).toLowerCase();
                if (!cari.isEmpty() && !gabungan.contains(cari)) {
                    continue;
                }
                if (Pembayaran.DIKONFIRMASI.equals(b.getStatusPembayaran()) && b.getNominal() != null) {
                    totalSah = totalSah.add(b.getNominal());
                }
                jumlahBaris++;
                tableModel.addRow(new Object[]{
                    b.getId(), p.getKodePesanan(), user, layanan, b.getMetode(),
                    b.getNominalFormat(), b.getStatusPembayaran(), p.getStatusPesanan(),
                    b.getTanggalFormat()
                });
            }
            lblRingkasan.setText("Menampilkan " + jumlahBaris
                    + " transaksi  |  Total Pembayaran Dikonfirmasi: " + Theme.formatRupiah(totalSah));
        } catch (IllegalArgumentException ex) {
            Dialog.warning(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal memuat pembayaran.\n\n" + ex.getMessage());
        }
    }

    private Pembayaran terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            Dialog.warning(this, "Pilih salah satu baris pembayaran terlebih dahulu.");
            return null;
        }
        int id = (int) tableModel.getValueAt(baris, 0);
        Pembayaran pembayaran = pembayaranDAO.findById(id);
        if (pembayaran == null) {
            Dialog.warning(this, "Pembayaran tidak ditemukan. Silakan refresh.");
            refresh();
        }
        return pembayaran;
    }

    private void verifikasi(String statusBaru) {
        Pembayaran pembayaran = terpilih();
        if (pembayaran == null) {
            return;
        }
        if (statusBaru.equals(pembayaran.getStatusPembayaran())) {
            Dialog.info(this, "Status pembayaran ini sudah '" + statusBaru + "'.");
            return;
        }

        Pesanan pesanan = pesananDAO.findById(pembayaran.getIdPesanan());
        if (pesanan != null && (Pesanan.SELESAI.equals(pesanan.getStatusPesanan())
                || Pesanan.DIBATALKAN.equals(pesanan.getStatusPesanan()))) {
            Dialog.warning(this, "Pesanan terkait sudah berstatus '" + pesanan.getStatusPesanan()
                    + "', sehingga status pembayarannya tidak dapat diubah lagi.");
            return;
        }

        String aksi = Pembayaran.DIKONFIRMASI.equals(statusBaru)
                ? "mengonfirmasi pembayaran ini?\nStatus pesanan akan otomatis berubah menjadi 'Diproses'."
                : "menolak pembayaran ini?\nStatus pesanan akan dikembalikan ke 'Menunggu Pembayaran'.";
        int pilihan = JOptionPane.showConfirmDialog(this, "Yakin ingin " + aksi,
                "Verifikasi Pembayaran", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            pembayaranDAO.updateStatus(pembayaran.getId(), statusBaru);
            String statusPesanan = Pembayaran.DIKONFIRMASI.equals(statusBaru)
                    ? Pesanan.DIPROSES : Pesanan.MENUNGGU_PEMBAYARAN;
            pesananDAO.updateStatus(pembayaran.getIdPesanan(), statusPesanan);
            Dialog.info(this, "Pembayaran berhasil diubah menjadi: " + statusBaru
                    + "\nStatus pesanan: " + statusPesanan
                    + "\nPerubahan tercatat di riwayat status.");
            refresh();
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal memverifikasi pembayaran.\n\n" + ex.getMessage());
        }
    }
}
