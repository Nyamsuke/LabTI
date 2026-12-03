package view.page;

import dao.LayananDAO;
import dao.PembayaranDAO;
import dao.PesananDAO;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.sql.DataSource;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import main.Main;
import model.Layanan;
import model.Pembayaran;
import model.Pesanan;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;
import util.Dialog;
import util.FormUtil;
import util.Session;
import util.Theme;

public class TransaksiPanel extends JPanel {

    private static final String NAMA_LAPORAN = "Laporan_Transaksi.jrxml";
    private static final String PATH_LAPORAN = "src/main/java/reports/" + NAMA_LAPORAN;
    private static final String[] KOLOM_RIWAYAT = {
        "Kode Pesanan", "Layanan", "Akun Valorant", "Metode",
        "Nominal", "Status Bayar", "Status Pesanan", "Tanggal Bayar"
    };
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ISO_LOCAL_DATE;

    private final PesananDAO pesananDAO;
    private final LayananDAO layananDAO;
    private final PembayaranDAO pembayaranDAO;
    private final Runnable sesudahBayar;
    private final JTabbedPane tabs = new JTabbedPane();

    private final JComboBox<Pesanan> cmbPesanan = Theme.comboBox(new JComboBox<>());
    private final JComboBox<String> cmbMetode = Theme.comboBox(new JComboBox<>(Pembayaran.METODE));
    private final JTextField txtNominal = Theme.field(new JTextField(20));
    private final JLabel lblInfo = Theme.label("-", Theme.TEXT, 12, false);
    private final JLabel lblInstruksi = Theme.label("-", Theme.MUTED, 11, false);

    private final List<Pesanan> daftarTagihan = new ArrayList<>();
    private final DefaultTableModel tagihanModel = new DefaultTableModel(
            new String[]{"Kode Pesanan", "Layanan", "Akun Valorant", "Total Tagihan", "Tanggal Pesan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelTagihan = new JTable(tagihanModel);

    private final JComboBox<String> cmbStatus = Theme.comboBox(new JComboBox<>());
    private final JComboBox<String> cmbRiwayatMetode = Theme.comboBox(new JComboBox<>());
    private final JTextField txtCari = Theme.field(new JTextField(14));
    private final JTextField txtDari = Theme.field(new JTextField(10));
    private final JTextField txtSampai = Theme.field(new JTextField(10));
    private final JLabel lblTotal = Theme.label("Total Transaksi Dikonfirmasi: Rp0,00", Theme.TEXT, 12, true);

    private final DefaultTableModel riwayatModel = new DefaultTableModel(KOLOM_RIWAYAT, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelRiwayat = new JTable(riwayatModel);

    public TransaksiPanel(PesananDAO pesananDAO, LayananDAO layananDAO,
            PembayaranDAO pembayaranDAO, Runnable sesudahBayar) {
        this.pesananDAO = pesananDAO;
        this.layananDAO = layananDAO;
        this.pembayaranDAO = pembayaranDAO;
        this.sesudahBayar = sesudahBayar;

        setBackground(Theme.BG);
        setLayout(new BorderLayout());

        tabs.setBackground(Theme.BG);
        tabs.setForeground(Theme.TEXT);
        tabs.setFont(Theme.bold(12));
        tabs.addTab("Bayar Pesanan", buatTabPembayaran());
        tabs.addTab("Riwayat Transaksi", buatTabRiwayat());
        add(tabs, BorderLayout.CENTER);

        muatUlangPesanan();
        refreshRiwayat();
    }

    private JPanel buatTabPembayaran() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Theme.BG);
        panel.setBorder(new EmptyBorder(14, 24, 20, 24));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(22, 26, 22, 26)));

        JLabel judul = Theme.label("FORM PEMBAYARAN PESANAN", Theme.TEXT, 16, true);
        JLabel keterangan = Theme.label(
                "Pilih pesanan yang menunggu pembayaran, pilih metode, lalu kirim pembayaran untuk diverifikasi admin.",
                Theme.MUTED, 12, false);
        keterangan.setBorder(new EmptyBorder(4, 0, 12, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);

        card.add(judul, gbc);
        gbc.gridy++;
        card.add(keterangan, gbc);
        gbc.gridy++;

        FormUtil.tambahBaris(card, gbc, "Pilih Pesanan", cmbPesanan);
        FormUtil.tambahBaris(card, gbc, "Detail Pesanan", lblInfo);
        FormUtil.tambahBaris(card, gbc, "Metode Pembayaran", cmbMetode);
        FormUtil.tambahBaris(card, gbc, "Tujuan Pembayaran", lblInstruksi);
        FormUtil.tambahBaris(card, gbc, "Nominal Bayar (Rp)", txtNominal);

        JButton btnBayar = Theme.button("KIRIM PEMBAYARAN", true);
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 4, 0, 4);
        card.add(btnBayar, gbc);

        cmbPesanan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Pesanan) {
                    Pesanan p = (Pesanan) value;
                    setText(p.getKodePesanan() + "  |  Akun: " + p.getIdAkunValorant()
                            + "  |  Tagihan: " + p.getTotalFormat());
                } else {
                    setText("-- Tidak ada tagihan menunggu pembayaran --");
                }
                return this;
            }
        });
        cmbPesanan.addActionListener(e -> perbaruiInfo());
        cmbMetode.addActionListener(e -> perbaruiInstruksi());
        btnBayar.addActionListener(e -> kirimPembayaran());

        panel.add(card, BorderLayout.NORTH);

        JPanel bawah = new JPanel(new BorderLayout(0, 8));
        bawah.setOpaque(false);
        bawah.add(Theme.label("DAFTAR PESANAN MENUNGGU PEMBAYARAN (KLIK UNTUK MEMILIH)",
                Theme.TEXT, 13, true), BorderLayout.NORTH);
        bawah.add(Theme.scrollTable(tabelTagihan), BorderLayout.CENTER);

        tabelTagihan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tabelTagihan.getSelectedRow();
                if (row >= 0 && row < cmbPesanan.getItemCount()) {
                    cmbPesanan.setSelectedIndex(row);
                }
            }
        });

        panel.add(bawah, BorderLayout.CENTER);
        perbaruiInstruksi();
        return panel;
    }

    private JPanel buatTabRiwayat() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Theme.BG);
        panel.setBorder(new EmptyBorder(14, 24, 20, 24));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filter.setOpaque(false);

        filter.add(Theme.label("Cari:", Theme.MUTED, 11, true));
        txtCari.setMaximumSize(new Dimension(175, 38));
        txtCari.setPreferredSize(new Dimension(175, 38));
        txtCari.addActionListener(e -> refreshRiwayat());
        filter.add(txtCari);

        filter.add(Theme.label("Dari:", Theme.MUTED, 11, true));
        txtDari.setPreferredSize(new Dimension(110, 38));
        txtDari.setMaximumSize(new Dimension(110, 38));
        txtDari.addActionListener(e -> refreshRiwayat());
        filter.add(txtDari);

        filter.add(Theme.label("Sampai:", Theme.MUTED, 11, true));
        txtSampai.setPreferredSize(new Dimension(110, 38));
        txtSampai.setMaximumSize(new Dimension(110, 38));
        txtSampai.addActionListener(e -> refreshRiwayat());
        filter.add(txtSampai);

        cmbRiwayatMetode.setPreferredSize(new Dimension(145, 38));
        cmbRiwayatMetode.addItem("Semua Metode");
        for (String m : Pembayaran.METODE) {
            cmbRiwayatMetode.addItem(m);
        }
        cmbRiwayatMetode.addActionListener(e -> refreshRiwayat());
        filter.add(cmbRiwayatMetode);

        cmbStatus.setPreferredSize(new Dimension(170, 38));
        cmbStatus.addItem("Semua Status");
        for (String status : Pembayaran.STATUS_LIST) {
            cmbStatus.addItem(status);
        }
        cmbStatus.addActionListener(e -> refreshRiwayat());
        filter.add(cmbStatus);

        JButton btnCari = Theme.button("FILTER", false);
        btnCari.setMaximumSize(new Dimension(120, 38));
        btnCari.addActionListener(e -> refreshRiwayat());
        filter.add(btnCari);

        JButton btnReset = Theme.button("RESET", false);
        btnReset.setMaximumSize(new Dimension(120, 38));
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            txtDari.setText("");
            txtSampai.setText("");
            cmbRiwayatMetode.setSelectedIndex(0);
            cmbStatus.setSelectedIndex(0);
            refreshRiwayat();
        });
        filter.add(btnReset);

        panel.add(filter, BorderLayout.NORTH);

        JScrollPane scroll = Theme.scrollTable(tabelRiwayat);
        int[] lebar = {140, 150, 125, 105, 115, 140, 140, 150};
        for (int i = 0; i < lebar.length; i++) {
            tabelRiwayat.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        panel.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        footer.setOpaque(false);

        JButton btnPreview = Theme.button("PREVIEW", false);
        btnPreview.setMaximumSize(new Dimension(110, 38));
        btnPreview.addActionListener(e -> lihatRiwayat());
        footer.add(btnPreview);

        JButton btnCetak = Theme.button("CETAK RIWAYAT", false);
        btnCetak.setMaximumSize(new Dimension(150, 38));
        btnCetak.addActionListener(e -> cetakRiwayat());
        footer.add(btnCetak);

        JButton btnRefresh = Theme.button("REFRESH", false);
        btnRefresh.setMaximumSize(new Dimension(120, 38));
        btnRefresh.addActionListener(e -> refreshRiwayat());
        footer.add(btnRefresh);
        footer.add(lblTotal);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private void perbaruiInstruksi() {
        String metode = String.valueOf(cmbMetode.getSelectedItem());
        switch (metode) {
            case "Transfer Bank":
                lblInstruksi.setText("BCA 8810-2026-99 a.n. Valorant Joki Official");
                break;
            case "E-Wallet":
                lblInstruksi.setText("DANA / OVO / GoPay: 0812-9988-7766 (Valorant Joki)");
                break;
            case "QRIS":
                lblInstruksi.setText("QRIS Merchant: VALORANT JOKI STORE (NMID: ID2026009911)");
                break;
            default:
                lblInstruksi.setText("-");
                break;
        }
    }

    public void tampilkanPembayaran() {
        tabs.setSelectedIndex(0);
        muatUlangPesanan();
    }

    public void tampilkanRiwayat() {
        tabs.setSelectedIndex(1);
        refreshRiwayat();
    }

    public final void refreshSemua() {
        muatUlangPesanan();
        refreshRiwayat();
    }

    public final void muatUlangPesanan() {
        Pesanan terpilih = (Pesanan) cmbPesanan.getSelectedItem();
        int idTerpilih = terpilih == null ? -1 : terpilih.getId();

        Set<Integer> sudahDibayar = new HashSet<>();
        for (Pembayaran b : pembayaranDAO.findByUser(Session.getUser().getId())) {
            if (!Pembayaran.DITOLAK.equals(b.getStatusPembayaran())) {
                sudahDibayar.add(b.getIdPesanan());
            }
        }

        cmbPesanan.removeAllItems();
        daftarTagihan.clear();
        tagihanModel.setRowCount(0);

        Map<Integer, String> layananMap = new HashMap<>();
        for (Pesanan p : pesananDAO.findByUser(Session.getUser().getId())) {
            if (Pesanan.MENUNGGU_PEMBAYARAN.equals(p.getStatusPesanan())
                    && !sudahDibayar.contains(p.getId())) {
                cmbPesanan.addItem(p);
                daftarTagihan.add(p);
                String namaLayanan = layananMap.computeIfAbsent(p.getIdLayanan(), id -> {
                    Layanan l = layananDAO.findById(id);
                    return l == null ? "-" : l.getNamaLayanan();
                });
                tagihanModel.addRow(new Object[]{
                    p.getKodePesanan(),
                    namaLayanan,
                    p.getIdAkunValorant(),
                    p.getTotalFormat(),
                    p.getTanggalFormat()
                });
            }
        }
        for (int i = 0; i < cmbPesanan.getItemCount(); i++) {
            if (cmbPesanan.getItemAt(i).getId() == idTerpilih) {
                cmbPesanan.setSelectedIndex(i);
                break;
            }
        }
        perbaruiInfo();
    }

    private void perbaruiInfo() {
        Pesanan p = (Pesanan) cmbPesanan.getSelectedItem();
        if (p == null) {
            txtNominal.setText("");
            lblInfo.setText("Tidak ada pesanan yang menunggu pembayaran.");
            return;
        }
        txtNominal.setText(p.getTotalHarga() == null
                ? "" : p.getTotalHarga().stripTrailingZeros().toPlainString());
        Layanan l = layananDAO.findById(p.getIdLayanan());
        lblInfo.setText("Layanan: " + (l == null ? "-" : l.getNamaLayanan())
                + "  |  Akun: " + p.getIdAkunValorant()
                + "  |  Tagihan: " + p.getTotalFormat());
    }

    private void kirimPembayaran() {
        Pesanan pesanan = (Pesanan) cmbPesanan.getSelectedItem();
        if (pesanan == null) {
            Dialog.warning(this, "Tidak ada pesanan yang perlu dibayar.");
            return;
        }

        BigDecimal nominal;
        try {
            String teks = txtNominal.getText().trim().replace(".", "").replace(",", ".");
            nominal = new BigDecimal(teks);
        } catch (NumberFormatException ex) {
            Dialog.warning(this, "Nominal harus berupa angka yang valid.");
            return;
        }
        if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
            Dialog.warning(this, "Nominal pembayaran harus lebih dari 0.");
            return;
        }
        if (pesanan.getTotalHarga() != null && nominal.compareTo(pesanan.getTotalHarga()) < 0) {
            Dialog.warning(this, "Nominal pembayaran kurang dari total tagihan ("
                    + pesanan.getTotalFormat() + ").");
            return;
        }

        String metode = String.valueOf(cmbMetode.getSelectedItem());
        if (!Dialog.confirm(this, "Kirim pembayaran sebesar " + Theme.formatRupiah(nominal)
                + "\nmelalui " + metode + " untuk pesanan " + pesanan.getKodePesanan() + "?")) {
            return;
        }

        try {
            Pembayaran pembayaran = new Pembayaran();
            pembayaran.setIdPesanan(pesanan.getId());
            pembayaran.setMetode(metode);
            pembayaran.setNominal(nominal);
            pembayaran.setStatusPembayaran(Pembayaran.MENUNGGU_KONFIRMASI);
            pembayaranDAO.insert(pembayaran);
            pesananDAO.updateStatus(pesanan.getId(), Pesanan.MENUNGGU_KONFIRMASI);

            Dialog.info(this, "Pembayaran berhasil dikirim!\n\n"
                    + "Kode Pesanan : " + pesanan.getKodePesanan() + "\n"
                    + "Metode       : " + metode + "\n"
                    + "Nominal      : " + Theme.formatRupiah(nominal) + "\n"
                    + "Status       : Menunggu Konfirmasi Admin");
            if (sesudahBayar != null) {
                sesudahBayar.run();
            }
            muatUlangPesanan();
            refreshRiwayat();
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal menyimpan pembayaran.\n\n" + ex.getMessage());
        }
    }

    private JasperPrint buatJasperPrint() throws Exception {
        LocalDate dari = parseTanggal(txtDari.getText(), "Dari");
        LocalDate sampai = parseTanggal(txtSampai.getText(), "Sampai");
        if (dari == null) {
            dari = LocalDate.of(2000, 1, 1);
        }
        if (sampai == null) {
            sampai = LocalDate.now();
        }
        if (dari.isAfter(sampai)) {
            throw new IllegalArgumentException(
                    "Tanggal 'Dari' tidak boleh melebihi tanggal 'Sampai'.");
        }

        JasperReport report;
        File file = new File(PATH_LAPORAN);
        if (file.exists()) {
            report = JasperCompileManager.compileReport(file.getAbsolutePath());
        } else {
            try (InputStream in = getClass().getResourceAsStream("/reports/" + NAMA_LAPORAN)) {
                if (in == null) {
                    throw new FileNotFoundException("File laporan " + NAMA_LAPORAN
                            + " tidak ditemukan di " + PATH_LAPORAN);
                }
                report = JasperCompileManager.compileReport(in);
            }
        }

        Map<String, Object> param = new HashMap<>();
        param.put("tanggalDari", Timestamp.valueOf(dari.atStartOfDay()));
        param.put("tanggalSampai", Timestamp.valueOf(sampai.atTime(23, 59, 59)));
        String status = String.valueOf(cmbStatus.getSelectedItem());
        param.put("statusPesanan", "Semua");
        param.put("statusPembayaran", "Semua Status".equals(status) ? "Semua" : status);
        param.put("idUser", Session.getUser().getId());

        DataSource ds = Main.getContext().getBean(DataSource.class);
        try (java.sql.Connection conn = ds.getConnection()) {
            return JasperFillManager.fillReport(report, param, conn);
        }
    }

    private void lihatRiwayat() {
        try {
            JasperViewer.viewReport(buatJasperPrint(), false);
        } catch (Exception ex) {
            Dialog.error(this, "Gagal menampilkan riwayat pembelian.\n\n" + ex.getMessage());
        }
    }

    private void cetakRiwayat() {
        try {
            boolean dicetak = JasperPrintManager.printReport(buatJasperPrint(), true);
            if (!dicetak) {
                Dialog.info(this, "Pencetakan dibatalkan.");
            }
        } catch (Exception ex) {
            Dialog.error(this, "Gagal mencetak riwayat pembelian.\n\n" + ex.getMessage());
        }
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

    public final void refreshRiwayat() {
        riwayatModel.setRowCount(0);
        try {
            LocalDate dari = parseTanggal(txtDari.getText(), "Dari");
            LocalDate sampai = parseTanggal(txtSampai.getText(), "Sampai");
            if (dari != null && sampai != null && dari.isAfter(sampai)) {
                Dialog.warning(this, "Tanggal 'Dari' tidak boleh melebihi tanggal 'Sampai'.");
                return;
            }

            String status = String.valueOf(cmbStatus.getSelectedItem());
            String metodeFilter = String.valueOf(cmbRiwayatMetode.getSelectedItem());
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
                riwayatModel.addRow(new Object[]{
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
