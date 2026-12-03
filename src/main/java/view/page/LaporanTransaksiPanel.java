package view.page;

import dao.LayananDAO;
import dao.PembayaranDAO;
import dao.PesananDAO;
import dao.UserDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import main.Main;
import model.Layanan;
import model.Pembayaran;
import model.Pesanan;
import model.User;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;
import util.Dialog;
import util.Theme;

public class LaporanTransaksiPanel extends JPanel {

    private static final String NAMA_LAPORAN = "Laporan_Transaksi.jrxml";
    private static final String PATH_LAPORAN = "src/main/java/reports/" + NAMA_LAPORAN;
    private static final String DEFAULT_PDF = "Laporan_Transaksi.pdf";
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ISO_LOCAL_DATE;

    private static final String[] KOLOM = {
        "Kode Pesanan", "Pelanggan", "Akun Valorant", "Layanan",
        "Total Pesanan", "Metode Bayar", "Status Bayar", "Status Pesanan", "Tanggal"
    };

    private final PesananDAO pesananDAO = Main.getContext().getBean(PesananDAO.class);
    private final PembayaranDAO pembayaranDAO = Main.getContext().getBean(PembayaranDAO.class);
    private final UserDAO userDAO = Main.getContext().getBean(UserDAO.class);
    private final LayananDAO layananDAO = Main.getContext().getBean(LayananDAO.class);

    private final JTextField txtDari = Theme.field(
            new JTextField(LocalDate.now().withDayOfMonth(1).format(FORMAT_TANGGAL), 11));
    private final JTextField txtSampai = Theme.field(
            new JTextField(LocalDate.now().format(FORMAT_TANGGAL), 11));
    private final JComboBox<String> cmbStatus = Theme.comboBox(new JComboBox<>());

    private final JLabel lblJmlTransaksi = Theme.label("0", Theme.TEXT, 20, true);
    private final JLabel lblJmlSelesai = Theme.label("0", Theme.GREEN, 20, true);
    private final JLabel lblNilaiPesanan = Theme.label("Rp0,00", Theme.TEXT, 18, true);
    private final JLabel lblPendapatanSah = Theme.label("Rp0,00", Theme.GREEN, 18, true);

    private final DefaultTableModel previewModel = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelPreview = new JTable(previewModel);

    public LaporanTransaksiPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(4, 28, 22, 28));

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));

        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(18, 22, 18, 22)));

        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.add(Theme.label("LAPORAN TRANSAKSI & PENDAPATAN", Theme.TEXT, 16, true));
        JLabel ket = Theme.label(
                "Filter berdasarkan periode tanggal (yyyy-MM-dd) dan status pesanan, lalu cetak atau ekspor PDF melalui JasperReports.",
                Theme.MUTED, 11, false);
        ket.setBorder(new EmptyBorder(4, 0, 0, 0));
        headerText.add(ket);
        card.add(headerText, BorderLayout.NORTH);

        JPanel kontrol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kontrol.setOpaque(false);

        cmbStatus.addItem("Semua");
        for (String status : Pesanan.STATUS_LIST) {
            cmbStatus.addItem(status);
        }

        txtDari.setPreferredSize(new Dimension(120, 38));
        txtDari.setMaximumSize(new Dimension(120, 38));
        txtSampai.setPreferredSize(new Dimension(120, 38));
        txtSampai.setMaximumSize(new Dimension(120, 38));

        kontrol.add(Theme.label("Dari:", Theme.MUTED, 11, true));
        kontrol.add(txtDari);
        kontrol.add(Theme.label("Sampai:", Theme.MUTED, 11, true));
        kontrol.add(txtSampai);
        kontrol.add(Theme.label("Status Pesanan:", Theme.MUTED, 11, true));
        kontrol.add(cmbStatus);

        JButton btnTampil = tombol("TAMPILKAN DATA", false);
        btnTampil.addActionListener(e -> refreshPreview());
        kontrol.add(btnTampil);

        JButton btnLihat = tombol("PREVIEW JASPER", false);
        btnLihat.addActionListener(e -> lihat());
        kontrol.add(btnLihat);

        JButton btnCetak = tombol("CETAK LAPORAN", true);
        btnCetak.addActionListener(e -> cetak());
        kontrol.add(btnCetak);

        JButton btnEkspor = tombol("EKSPOR PDF", false);
        btnEkspor.addActionListener(e -> eksporPdf());
        kontrol.add(btnEkspor);

        card.add(kontrol, BorderLayout.CENTER);
        atas.add(card);
        atas.add(Box.createVerticalStrut(12));

        JPanel ringkasanGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        ringkasanGrid.setOpaque(false);
        ringkasanGrid.add(kartuRingkasan("JUMLAH TRANSAKSI", lblJmlTransaksi));
        ringkasanGrid.add(kartuRingkasan("PESANAN SELESAI", lblJmlSelesai));
        ringkasanGrid.add(kartuRingkasan("NILAI PESANAN AKTIF", lblNilaiPesanan));
        ringkasanGrid.add(kartuRingkasan("PENDAPATAN DIKONFIRMASI", lblPendapatanSah));
        atas.add(ringkasanGrid);

        add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        tengah.setOpaque(false);
        tengah.add(Theme.label("PREVIEW DATA TRANSAKSI SESUAI PERIODE", Theme.TEXT, 13, true),
                BorderLayout.NORTH);
        tengah.add(Theme.scrollTable(tabelPreview), BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        cmbStatus.addActionListener(e -> refreshPreview());
        txtDari.addActionListener(e -> refreshPreview());
        txtSampai.addActionListener(e -> refreshPreview());

        refreshPreview();
    }

    private JPanel kartuRingkasan(String judul, JLabel nilai) {
        JPanel p = new JPanel();
        p.setBackground(Theme.CARD);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(12, 16, 12, 16)));
        p.add(Theme.label(judul, Theme.MUTED, 10, true));
        nilai.setBorder(new EmptyBorder(6, 0, 0, 0));
        p.add(nilai);
        return p;
    }

    private JButton tombol(String teks, boolean utama) {
        JButton b = Theme.button(teks, utama);
        b.setMaximumSize(new Dimension(170, 38));
        return b;
    }

    private LocalDate tanggal(JTextField field, String nama) {
        String teks = field.getText().trim();
        try {
            return LocalDate.parse(teks, FORMAT_TANGGAL);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Tanggal '" + nama + "' tidak valid. Gunakan format yyyy-MM-dd.");
        }
    }

    public final void refreshPreview() {
        previewModel.setRowCount(0);
        try {
            LocalDate dari = tanggal(txtDari, "Dari");
            LocalDate sampai = tanggal(txtSampai, "Sampai");
            if (dari.isAfter(sampai)) {
                Dialog.warning(this, "Tanggal 'Dari' tidak boleh melebihi tanggal 'Sampai'.");
                return;
            }
            String statusFilter = String.valueOf(cmbStatus.getSelectedItem());

            Map<Integer, Pembayaran> bayarTerakhir = new HashMap<>();
            for (Pembayaran b : pembayaranDAO.findAll()) {
                bayarTerakhir.putIfAbsent(b.getIdPesanan(), b);
            }
            Map<Integer, String> userMap = new HashMap<>();
            Map<Integer, String> layananMap = new HashMap<>();

            int totalBaris = 0;
            int selesai = 0;
            BigDecimal nilaiPesanan = BigDecimal.ZERO;
            BigDecimal pendapatanSah = BigDecimal.ZERO;

            List<Pesanan> daftar = pesananDAO.findAll();
            for (Pesanan p : daftar) {
                LocalDate tgl = p.getTanggalPesanan() == null
                        ? null : p.getTanggalPesanan().toLocalDate();
                if (tgl == null || tgl.isBefore(dari) || tgl.isAfter(sampai)) {
                    continue;
                }
                if (!"Semua".equals(statusFilter) && !statusFilter.equals(p.getStatusPesanan())) {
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
                Pembayaran b = bayarTerakhir.get(p.getId());
                String metode = b == null ? "Belum Bayar" : b.getMetode();
                String statusBayar = b == null ? "Belum Bayar" : b.getStatusPembayaran();

                totalBaris++;
                if (Pesanan.SELESAI.equals(p.getStatusPesanan())) {
                    selesai++;
                }
                if (!Pesanan.DIBATALKAN.equals(p.getStatusPesanan()) && p.getTotalHarga() != null) {
                    nilaiPesanan = nilaiPesanan.add(p.getTotalHarga());
                }
                if (b != null && Pembayaran.DIKONFIRMASI.equals(b.getStatusPembayaran())
                        && b.getNominal() != null) {
                    pendapatanSah = pendapatanSah.add(b.getNominal());
                }

                previewModel.addRow(new Object[]{
                    p.getKodePesanan(),
                    user,
                    p.getIdAkunValorant(),
                    layanan,
                    p.getTotalFormat(),
                    metode,
                    statusBayar,
                    p.getStatusPesanan(),
                    p.getTanggalFormat()
                });
            }

            lblJmlTransaksi.setText(String.valueOf(totalBaris));
            lblJmlSelesai.setText(String.valueOf(selesai));
            lblNilaiPesanan.setText(Theme.formatRupiah(nilaiPesanan));
            lblPendapatanSah.setText(Theme.formatRupiah(pendapatanSah));
        } catch (IllegalArgumentException ex) {
            Dialog.warning(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal memuat preview laporan.\n\n" + ex.getMessage());
        }
    }

    private JasperPrint buatJasperPrint() throws Exception {
        LocalDate dari = tanggal(txtDari, "Dari");
        LocalDate sampai = tanggal(txtSampai, "Sampai");
        if (dari.isAfter(sampai)) {
            throw new IllegalArgumentException("Tanggal 'Dari' tidak boleh setelah tanggal 'Sampai'.");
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
        param.put("statusPesanan", String.valueOf(cmbStatus.getSelectedItem()));
        param.put("statusPembayaran", "Semua");
        param.put("idUser", 0);

        DataSource ds = Main.getContext().getBean(DataSource.class);
        try (java.sql.Connection conn = ds.getConnection()) {
            return JasperFillManager.fillReport(report, param, conn);
        }
    }

    private void lihat() {
        try {
            JasperViewer.viewReport(buatJasperPrint(), false);
        } catch (Exception ex) {
            Dialog.error(this, "Gagal menampilkan laporan.\n\n" + ex.getMessage());
        }
    }

    private void cetak() {
        try {
            boolean dicetak = JasperPrintManager.printReport(buatJasperPrint(), true);
            if (!dicetak) {
                Dialog.info(this, "Pencetakan dibatalkan.");
            }
        } catch (Exception ex) {
            Dialog.error(this, "Gagal mencetak laporan.\n\n" + ex.getMessage());
        }
    }

    private void eksporPdf() {
        try {
            JasperPrint jp = buatJasperPrint();
            JFileChooser chooser = new JFileChooser(new File("src/main/java/reports"));
            chooser.setDialogTitle("Simpan Laporan Transaksi PDF");
            chooser.setSelectedFile(new File("src/main/java/reports", DEFAULT_PDF));
            chooser.setFileFilter(new FileNameExtensionFilter("PDF Document (*.pdf)", "pdf"));

            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            File target = chooser.getSelectedFile();
            if (!target.getName().toLowerCase().endsWith(".pdf")) {
                target = new File(target.getParentFile(), target.getName() + ".pdf");
            }
            JasperExportManager.exportReportToPdfFile(jp, target.getAbsolutePath());
            Dialog.info(this, "Laporan PDF berhasil diekspor ke:\n" + target.getAbsolutePath());
        } catch (Exception ex) {
            Dialog.error(this, "Gagal mengekspor PDF.\n\n" + ex.getMessage());
        }
    }
}
