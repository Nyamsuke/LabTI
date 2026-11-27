package view.page;

import dao.LayananDAO;
import dao.PembayaranDAO;
import dao.PesananDAO;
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
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Layanan;
import model.Pembayaran;
import model.Pesanan;
import util.Dialog;
import util.Session;
import util.Theme;

public class RiwayatTransaksiPanel extends JPanel {

    private static final String[] KOLOM = {
        "Kode Pesanan", "Layanan", "Akun Valorant", "Metode",
        "Nominal", "Status Bayar", "Status Pesanan", "Tanggal Bayar"
    };
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ISO_LOCAL_DATE;

    private final PembayaranDAO pembayaranDAO;
    private final PesananDAO pesananDAO;
    private final LayananDAO layananDAO;

    private final JComboBox<String> cmbStatus = Theme.comboBox(new JComboBox<>());
    private final JComboBox<String> cmbMetode = Theme.comboBox(new JComboBox<>());
    private final JTextField txtCari = Theme.field(new JTextField(14));
    private final JTextField txtDari = Theme.field(new JTextField(10));
    private final JTextField txtSampai = Theme.field(new JTextField(10));
    private final JLabel lblTotal = Theme.label("Total Transaksi Dikonfirmasi: Rp0,00", Theme.TEXT, 12, true);

    private final DefaultTableModel tableModel = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(tableModel);

    public RiwayatTransaksiPanel(PembayaranDAO pembayaranDAO, PesananDAO pesananDAO,
            LayananDAO layananDAO) {
        this.pembayaranDAO = pembayaranDAO;
        this.pesananDAO = pesananDAO;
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
        judulBox.add(Theme.label("RIWAYAT TRANSAKSI PEMBAYARAN", Theme.TEXT, 16, true));
        JLabel sub = Theme.label(
                "Pantau seluruh riwayat pembayaran dan status verifikasinya.",
                Theme.MUTED, 11, false);
        sub.setBorder(new EmptyBorder(4, 0, 0, 0));
        judulBox.add(sub);
        header.add(judulBox, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        JButton btnRefresh = Theme.button("REFRESH", false);
        btnRefresh.setMaximumSize(new Dimension(140, 38));
        btnRefresh.addActionListener(e -> refresh());
        kanan.add(btnRefresh);
        header.add(kanan, BorderLayout.EAST);
        utara.add(header, BorderLayout.NORTH);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filter.setOpaque(false);

        filter.add(Theme.label("Cari:", Theme.MUTED, 11, true));
        txtCari.setMaximumSize(new Dimension(175, 38));
        txtCari.setPreferredSize(new Dimension(175, 38));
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

        JButton btnCari = Theme.button("FILTER", false);
        btnCari.setMaximumSize(new Dimension(120, 38));
        btnCari.addActionListener(e -> refresh());
        filter.add(btnCari);

        JButton btnReset = Theme.button("RESET", false);
        btnReset.setMaximumSize(new Dimension(120, 38));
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
        int[] lebar = {140, 150, 125, 105, 115, 140, 140, 150};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        footer.setOpaque(false);
        footer.add(lblTotal);
        add(footer, BorderLayout.SOUTH);

        refresh();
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
            for (Pesanan p : pesananDAO.findByUser(Session.getUser().getId())) {
                pesananMap.put(p.getId(), p);
            }
            Map<Integer, String> layananMap = new HashMap<>();
            BigDecimal totalDikonfirmasi = BigDecimal.ZERO;
            int jumlah = 0;

            List<Pembayaran> daftar = pembayaranDAO.findByUser(Session.getUser().getId());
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
                String layanan = layananMap.computeIfAbsent(p.getIdLayanan(), id -> {
                    Layanan l = layananDAO.findById(id);
                    return l == null ? "-" : l.getNamaLayanan();
                });
                String gabungan = (p.getKodePesanan() + " " + p.getIdAkunValorant() + " "
                        + layanan + " " + b.getMetode()
                        + " " + b.getStatusPembayaran() + " " + p.getStatusPesanan()).toLowerCase();
                if (!cari.isEmpty() && !gabungan.contains(cari)) {
                    continue;
                }
                if (Pembayaran.DIKONFIRMASI.equals(b.getStatusPembayaran()) && b.getNominal() != null) {
                    totalDikonfirmasi = totalDikonfirmasi.add(b.getNominal());
                }
                jumlah++;
                tableModel.addRow(new Object[]{
                    p.getKodePesanan(), layanan, p.getIdAkunValorant(), b.getMetode(),
                    b.getNominalFormat(), b.getStatusPembayaran(), p.getStatusPesanan(),
                    b.getTanggalFormat()
                });
            }
            lblTotal.setText("Menampilkan " + jumlah
                    + " transaksi  |  Total Pembayaran Dikonfirmasi: " + Theme.formatRupiah(totalDikonfirmasi));
        } catch (IllegalArgumentException ex) {
            Dialog.warning(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal memuat riwayat transaksi.\n\n" + ex.getMessage());
        }
    }
}
