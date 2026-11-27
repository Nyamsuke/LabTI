package view;

import dao.LayananDAO;
import dao.PembayaranDAO;
import dao.PesananDAO;
import dao.RiwayatStatusDAO;
import dao.UserDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import main.Main;
import model.Layanan;
import model.Pembayaran;
import model.Pesanan;
import model.User;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;
import org.springframework.context.ApplicationContext;
import util.Dialog;
import util.Session;
import util.Theme;
import view.component.NavButton;
import view.page.KelolaPembayaranPanel;
import view.page.KelolaPesananPanel;
import view.page.LaporanTransaksiPanel;
import view.page.LayananPanel;

public class DashboardAdmin extends DashboardBase {

    private static final String NAMA_LAPORAN = "Simple_Blue.jrxml";
    private static final String PATH_LAPORAN = "src/main/java/reports/" + NAMA_LAPORAN;

    private final LayananDAO layananDAO = Main.getContext().getBean(LayananDAO.class);
    private final PesananDAO pesananDAO = Main.getContext().getBean(PesananDAO.class);
    private final UserDAO userDAO = Main.getContext().getBean(UserDAO.class);
    private final RiwayatStatusDAO riwayatDAO = Main.getContext().getBean(RiwayatStatusDAO.class);
    private final PembayaranDAO pembayaranDAO = Main.getContext().getBean(PembayaranDAO.class);

    private final JLabel lblKpiLayanan = Theme.label("0", Theme.TEXT, 22, true);
    private final JLabel lblKpiVerifikasi = Theme.label("0", Theme.AMBER, 22, true);
    private final JLabel lblKpiDiproses = Theme.label("0", Theme.TEXT, 22, true);
    private final JLabel lblKpiSelesai = Theme.label("0", Theme.GREEN, 22, true);
    private final JLabel lblKpiPendapatan = Theme.label("Rp0,00", Theme.TEXT, 18, true);

    private final DefaultTableModel antreanModel = new DefaultTableModel(
            new String[]{"Kode", "Pelanggan", "Akun Valorant", "Layanan", "Total", "Status Pesanan", "Tanggal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelAntrean = new JTable(antreanModel);

    private KelolaPesananPanel kelolaPesananPanel;
    private KelolaPembayaranPanel kelolaPembayaranPanel;
    private LaporanTransaksiPanel laporanTransaksiPanel;

    public DashboardAdmin() {
        setTitle("VALORANT JOKI - Dashboard Admin");
        initDashboard("Admin Panel", 1300, 780);

        NavButton navBeranda = addNav("Beranda", "beranda", buatBeranda(),
                "Dashboard Admin", "Ringkasan operasional, antrean pesanan, dan laporan cepat");
        navBeranda.addActionListener(e -> refreshBeranda());

        LayananPanel layananPanel = new LayananPanel(layananDAO, true);
        NavButton navLayanan = addNav("Kelola Layanan", "layanan", layananPanel,
                "Manajemen Layanan", "Tambah, ubah, hapus, cari, dan atur status layanan joki");
        navLayanan.addActionListener(e -> layananPanel.refresh());

        kelolaPesananPanel = new KelolaPesananPanel(
                pesananDAO, userDAO, layananDAO, riwayatDAO, pembayaranDAO);
        NavButton navPesanan = addNav("Kelola Pesanan", "pesanan", kelolaPesananPanel,
                "Manajemen & Identifikasi Pesanan", "Identifikasi pesanan, cek akun Valorant, proses, dan selesaikan pesanan");
        navPesanan.addActionListener(e -> kelolaPesananPanel.refresh());

        kelolaPembayaranPanel = new KelolaPembayaranPanel(
                pembayaranDAO, pesananDAO, userDAO, layananDAO);
        NavButton navPembayaran = addNav("Pembayaran", "pembayaran", kelolaPembayaranPanel,
                "Verifikasi & Riwayat Pembayaran", "Konfirmasi atau tolak pembayaran masuk serta pantau riwayat transaksi");
        navPembayaran.addActionListener(e -> kelolaPembayaranPanel.refresh());

        laporanTransaksiPanel = new LaporanTransaksiPanel();
        NavButton navLaporan = addNav("Laporan Transaksi", "laporanTransaksi",
                laporanTransaksiPanel,
                "Laporan Transaksi", "Preview tabel, cetak, dan ekspor PDF rekap transaksi");
        navLaporan.addActionListener(e -> laporanTransaksiPanel.refreshPreview());

        refreshBeranda();
        showPage("beranda", "Dashboard Admin", "Ringkasan operasional, antrean pesanan, dan laporan cepat");
    }

    private JPanel buatBeranda() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Theme.BG);
        panel.setBorder(new EmptyBorder(4, 28, 22, 28));

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));

        JPanel welcomeCard = new JPanel();
        welcomeCard.setOpaque(true);
        welcomeCard.setBackground(Theme.CARD);
        welcomeCard.setLayout(new BoxLayout(welcomeCard, BoxLayout.Y_AXIS));
        welcomeCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        welcomeCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(20, 24, 20, 24)));

        JLabel judul = Theme.label("Selamat datang kembali, " + Session.getUser().getNama() + "!", Theme.TEXT, 19, true);
        JLabel keterangan = Theme.label(
                "Pantau antrean verifikasi pembayaran, identifikasi akun pesanan yang sedang dijoki, dan cetak laporan.",
                Theme.MUTED, 12, false);
        keterangan.setBorder(new EmptyBorder(6, 0, 14, 0));
        welcomeCard.add(judul);
        welcomeCard.add(keterangan);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tombol.setOpaque(false);
        tombol.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnKePesanan = tombol("IDENTIFIKASI PESANAN", true);
        btnKePesanan.addActionListener(e -> {
            kelolaPesananPanel.refresh();
            showPage("pesanan", "Manajemen & Identifikasi Pesanan",
                    "Identifikasi pesanan, cek akun Valorant, proses, dan selesaikan pesanan");
        });

        JButton btnKePembayaran = tombol("VERIFIKASI BAYAR", false);
        btnKePembayaran.addActionListener(e -> {
            kelolaPembayaranPanel.refresh();
            showPage("pembayaran", "Verifikasi & Riwayat Pembayaran",
                    "Konfirmasi atau tolak pembayaran masuk serta pantau riwayat transaksi");
        });

        JButton btnLaporanTransaksi = tombol("LAPORAN TRANSAKSI", false);
        btnLaporanTransaksi.addActionListener(e -> {
            laporanTransaksiPanel.refreshPreview();
            showPage("laporanTransaksi", "Laporan Transaksi",
                    "Preview tabel, cetak, dan ekspor PDF rekap transaksi");
        });

        JButton btnLaporanLayanan = tombol("LAPORAN LAYANAN", false);
        btnLaporanLayanan.addActionListener(e -> reportActionPerformed(null));

        JButton btnCetakLayanan = tombol("CETAK LAYANAN", false);
        btnCetakLayanan.addActionListener(e -> cetakLaporan());

        tombol.add(btnKePesanan);
        tombol.add(btnKePembayaran);
        tombol.add(btnLaporanTransaksi);
        tombol.add(btnLaporanLayanan);
        tombol.add(btnCetakLayanan);
        welcomeCard.add(tombol);

        atas.add(welcomeCard);
        atas.add(Box.createVerticalStrut(14));

        JPanel kpiGrid = new JPanel(new GridLayout(1, 5, 12, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        kpiGrid.add(buatKartuKpi("LAYANAN AKTIF", lblKpiLayanan, "Paket tersedia"));
        kpiGrid.add(buatKartuKpi("MENUNGGU VERIFIKASI", lblKpiVerifikasi, "Pembayaran baru"));
        kpiGrid.add(buatKartuKpi("SEDANG DIPROSES", lblKpiDiproses, "Perlu pengerjaan joki"));
        kpiGrid.add(buatKartuKpi("PESANAN SELESAI", lblKpiSelesai, "Telah dituntaskan"));
        kpiGrid.add(buatKartuKpi("PENDAPATAN SAH", lblKpiPendapatan, "Pembayaran dikonfirmasi"));
        atas.add(kpiGrid);

        panel.add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        tengah.setOpaque(false);

        JPanel headerTabel = new JPanel(new BorderLayout());
        headerTabel.setOpaque(false);
        headerTabel.add(Theme.label("ANTREAN PESANAN PERLU TINDAKAN ADMIN (KLIK 2X UNTUK KELOLA)",
                Theme.TEXT, 13, true), BorderLayout.WEST);
        JButton btnRefresh = Theme.button("REFRESH DATA", false);
        btnRefresh.setMaximumSize(new Dimension(150, 36));
        btnRefresh.addActionListener(e -> refreshBeranda());
        headerTabel.add(btnRefresh, BorderLayout.EAST);

        tengah.add(headerTabel, BorderLayout.NORTH);
        tengah.add(Theme.scrollTable(tabelAntrean), BorderLayout.CENTER);

        tabelAntrean.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tabelAntrean.getSelectedRow() >= 0) {
                    kelolaPesananPanel.refresh();
                    showPage("pesanan", "Manajemen & Identifikasi Pesanan",
                            "Identifikasi pesanan, cek akun Valorant, proses, dan selesaikan pesanan");
                }
            }
        });

        panel.add(tengah, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatKartuKpi(String judul, JLabel nilaiLabel, String sub) {
        JPanel card = new JPanel();
        card.setBackground(Theme.CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(14, 16, 14, 16)));
        JLabel lblJudul = Theme.label(judul, Theme.MUTED, 10, true);
        nilaiLabel.setBorder(new EmptyBorder(6, 0, 4, 0));
        JLabel lblSub = Theme.label(sub, new Color(0x78, 0x78, 0x86), 11, false);
        card.add(lblJudul);
        card.add(nilaiLabel);
        card.add(lblSub);
        return card;
    }

    public final void refreshBeranda() {
        try {
            List<Layanan> semuaLayanan = layananDAO.findAll();
            long layananAktif = semuaLayanan.stream().filter(Layanan::isAktif).count();

            List<Pesanan> semuaPesanan = pesananDAO.findAll();
            long diproses = semuaPesanan.stream()
                    .filter(p -> Pesanan.DIPROSES.equals(p.getStatusPesanan())).count();
            long selesai = semuaPesanan.stream()
                    .filter(p -> Pesanan.SELESAI.equals(p.getStatusPesanan())).count();

            List<Pembayaran> semuaBayar = pembayaranDAO.findAll();
            long menungguVerifikasi = semuaBayar.stream()
                    .filter(b -> Pembayaran.MENUNGGU_KONFIRMASI.equals(b.getStatusPembayaran())).count();
            BigDecimal pendapatan = pembayaranDAO.totalDikonfirmasi();

            lblKpiLayanan.setText(layananAktif + " / " + semuaLayanan.size());
            lblKpiVerifikasi.setText(String.valueOf(menungguVerifikasi));
            lblKpiDiproses.setText(String.valueOf(diproses));
            lblKpiSelesai.setText(String.valueOf(selesai));
            lblKpiPendapatan.setText(Theme.formatRupiah(pendapatan));

            antreanModel.setRowCount(0);
            Map<Integer, String> userMap = new HashMap<>();
            Map<Integer, String> layananMap = new HashMap<>();
            for (Pesanan p : semuaPesanan) {
                if (!Pesanan.MENUNGGU_KONFIRMASI.equals(p.getStatusPesanan())
                        && !Pesanan.DIPROSES.equals(p.getStatusPesanan())) {
                    continue;
                }
                String user = userMap.computeIfAbsent(p.getIdUser(), id -> {
                    User u = userDAO.findById(id);
                    return u == null ? "-" : u.getNama() + " (@" + u.getUsername() + ")";
                });
                String layanan = layananMap.computeIfAbsent(p.getIdLayanan(), id -> {
                    Layanan l = layananDAO.findById(id);
                    return l == null ? "-" : l.getNamaLayanan();
                });
                antreanModel.addRow(new Object[]{
                    p.getKodePesanan(),
                    user,
                    p.getIdAkunValorant(),
                    layanan,
                    p.getTotalFormat(),
                    p.getStatusPesanan(),
                    p.getTanggalFormat()
                });
            }
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal memuat ringkasan dashboard.\n\n" + ex.getMessage());
        }
    }

    private JButton tombol(String teks, boolean utama) {
        JButton button = Theme.button(teks, utama);
        button.setMaximumSize(new Dimension(190, 38));
        return button;
    }

    private void reportActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            JasperPrint jp = buatJasperPrint();
            JasperViewer.viewReport(jp, false);
        } catch (Exception ex) {
            Dialog.error(this, "Gagal menampilkan laporan.\n\n" + ex.getMessage());
        }
    }

    private void cetakLaporan() {
        try {
            JasperPrint jp = buatJasperPrint();
            boolean berhasil = JasperPrintManager.printReport(jp, true);
            if (!berhasil) {
                Dialog.info(this, "Pencetakan dibatalkan.");
            }
        } catch (Exception ex) {
            Dialog.error(this, "Gagal mencetak laporan.\n\n" + ex.getMessage());
        }
    }

    private JasperPrint buatJasperPrint() throws Exception {
        JasperReport jr = kompilLaporan();

        ApplicationContext context = Main.getContext();
        DataSource ds = context.getBean(DataSource.class);
        try (Connection conn = ds.getConnection()) {
            Map<String, Object> param = new HashMap<>();
            return JasperFillManager.fillReport(jr, param, conn);
        }
    }

    private JasperReport kompilLaporan() throws Exception {
        File file = new File(PATH_LAPORAN);
        if (file.exists()) {
            return JasperCompileManager.compileReport(file.getAbsolutePath());
        }

        try (InputStream in = getClass().getResourceAsStream("/reports/" + NAMA_LAPORAN)) {
            if (in == null) {
                throw new FileNotFoundException("File laporan " + NAMA_LAPORAN
                        + " tidak ditemukan di " + PATH_LAPORAN);
            }
            return JasperCompileManager.compileReport(in);
        }
    }
}
