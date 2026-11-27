package view;

import dao.LayananDAO;
import dao.PembayaranDAO;
import dao.PesananDAO;
import dao.RiwayatStatusDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import model.Pesanan;
import util.Dialog;
import util.Session;
import util.Theme;
import view.component.NavButton;
import view.page.LayananPanel;
import view.page.PembayaranPanel;
import view.page.PesanPanel;
import view.page.PesananSayaPanel;
import view.page.RiwayatTransaksiPanel;

public class DashboardUser extends DashboardBase {

    private final LayananDAO layananDAO = Main.getContext().getBean(LayananDAO.class);
    private final PesananDAO pesananDAO = Main.getContext().getBean(PesananDAO.class);
    private final PembayaranDAO pembayaranDAO = Main.getContext().getBean(PembayaranDAO.class);
    private final RiwayatStatusDAO riwayatDAO = Main.getContext().getBean(RiwayatStatusDAO.class);

    private final JLabel lblTotalPesanan = Theme.label("0", Theme.TEXT, 22, true);
    private final JLabel lblMenungguBayar = Theme.label("0", Theme.AMBER, 22, true);
    private final JLabel lblDiproses = Theme.label("0", Theme.TEXT, 22, true);
    private final JLabel lblSelesai = Theme.label("0", Theme.GREEN, 22, true);

    private final DefaultTableModel terbaruModel = new DefaultTableModel(
            new String[]{"Kode Pesanan", "Layanan", "Akun Valorant", "Total", "Status", "Tanggal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelTerbaru = new JTable(terbaruModel);

    private PesanPanel pesanPanel;
    private PembayaranPanel pembayaranPanel;
    private PesananSayaPanel pesananSayaPanel;
    private RiwayatTransaksiPanel riwayatTransaksiPanel;

    public DashboardUser() {
        setTitle("VALORANT JOKI - Dashboard User");
        initDashboard("User Panel", 1220, 740);

        NavButton navBeranda = addNav("Beranda", "beranda", buatBeranda(),
                "Dashboard Pelanggan", "Ringkasan pesanan dan akses cepat layanan joki");
        navBeranda.addActionListener(e -> refreshBeranda());

        LayananPanel layananPanel = new LayananPanel(layananDAO, false);
        NavButton navLayanan = addNav("Daftar Layanan", "layanan", layananPanel,
                "Daftar Layanan", "Cari dan pilih paket joki rank yang tersedia");
        navLayanan.addActionListener(e -> layananPanel.refresh());

        riwayatTransaksiPanel = new RiwayatTransaksiPanel(pembayaranDAO, pesananDAO, layananDAO);
        pesananSayaPanel = new PesananSayaPanel(pesananDAO, layananDAO, pembayaranDAO, riwayatDAO, () -> {
            if (pembayaranPanel != null) {
                pembayaranPanel.muatUlangPesanan();
            }
            riwayatTransaksiPanel.refresh();
            refreshBeranda();
        });

        pembayaranPanel = new PembayaranPanel(
                pesananDAO, layananDAO, pembayaranDAO,
                () -> {
                    pesananSayaPanel.refresh();
                    riwayatTransaksiPanel.refresh();
                    refreshBeranda();
                });

        pesanPanel = new PesanPanel(pesananDAO, layananDAO,
                () -> {
                    pesananSayaPanel.refresh();
                    pembayaranPanel.muatUlangPesanan();
                    riwayatTransaksiPanel.refresh();
                    refreshBeranda();
                });

        NavButton navPesan = addNav("Pesan Layanan", "pesan", pesanPanel,
                "Pemesanan Layanan", "Pilih paket layanan dan masukkan identitas akun Valorant");
        navPesan.addActionListener(e -> pesanPanel.muatUlangLayanan());

        NavButton navPembayaran = addNav("Pembayaran", "pembayaran", pembayaranPanel,
                "Pembayaran Pesanan", "Kirim pembayaran dan pantau tagihan yang belum dibayar");
        navPembayaran.addActionListener(e -> pembayaranPanel.muatUlangPesanan());

        NavButton navPesananSaya = addNav("Pesanan Saya", "pesananSaya", pesananSayaPanel,
                "Pesanan Saya", "Pantau progres, detail status, dan identitas akun Valorant Anda");
        navPesananSaya.addActionListener(e -> pesananSayaPanel.refresh());

        NavButton navRiwayat = addNav("Riwayat Transaksi", "riwayatTransaksi",
                riwayatTransaksiPanel,
                "Riwayat Transaksi", "Lihat dan filter seluruh riwayat pembayaran Anda");
        navRiwayat.addActionListener(e -> riwayatTransaksiPanel.refresh());

        refreshBeranda();
        showPage("beranda", "Dashboard Pelanggan", "Ringkasan pesanan dan akses cepat layanan joki");
    }

    private JPanel buatBeranda() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Theme.BG);
        panel.setBorder(new EmptyBorder(4, 28, 22, 28));

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));

        JPanel kartu = new JPanel();
        kartu.setOpaque(true);
        kartu.setBackground(Theme.CARD);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(20, 24, 20, 24)));

        JLabel judul = Theme.label("Halo, " + Session.getUser().getNama() + "!", Theme.TEXT, 19, true);
        JLabel info = Theme.label(
                "Pesan layanan joki rank Valorant, kirim pembayaran, dan pantau progres pengerjaan secara real-time.",
                Theme.MUTED, 12, false);
        info.setBorder(new EmptyBorder(6, 0, 14, 0));
        kartu.add(judul);
        kartu.add(info);

        JPanel aksiCepat = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        aksiCepat.setOpaque(false);
        aksiCepat.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnPesan = Theme.button("PESAN LAYANAN BARU", true);
        btnPesan.addActionListener(e -> {
            pesanPanel.muatUlangLayanan();
            showPage("pesan", "Pemesanan Layanan",
                    "Pilih paket layanan dan masukkan identitas akun Valorant");
        });

        JButton btnBayar = Theme.button("BAYAR PESANAN", false);
        btnBayar.addActionListener(e -> {
            pembayaranPanel.muatUlangPesanan();
            showPage("pembayaran", "Pembayaran Pesanan",
                    "Kirim pembayaran dan pantau tagihan yang belum dibayar");
        });

        JButton btnPesanan = Theme.button("PESANAN SAYA", false);
        btnPesanan.addActionListener(e -> {
            pesananSayaPanel.refresh();
            showPage("pesananSaya", "Pesanan Saya",
                    "Pantau progres, detail status, dan identitas akun Valorant Anda");
        });

        aksiCepat.add(btnPesan);
        aksiCepat.add(btnBayar);
        aksiCepat.add(btnPesanan);
        kartu.add(aksiCepat);

        atas.add(kartu);
        atas.add(Box.createVerticalStrut(14));

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        kpiGrid.add(buatKartuKpi("TOTAL PESANAN", lblTotalPesanan, "Semua pesanan Anda"));
        kpiGrid.add(buatKartuKpi("MENUNGGU BAYAR", lblMenungguBayar, "Segera selesaikan pembayaran"));
        kpiGrid.add(buatKartuKpi("SEDANG DIPROSES", lblDiproses, "Sedang dikerjakan penjoki"));
        kpiGrid.add(buatKartuKpi("PESANAN SELESAI", lblSelesai, "Target rank tercapai"));
        atas.add(kpiGrid);

        panel.add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        tengah.setOpaque(false);
        tengah.add(Theme.label("PESANAN TERBARU SAYA", Theme.TEXT, 13, true), BorderLayout.NORTH);
        tengah.add(Theme.scrollTable(tabelTerbaru), BorderLayout.CENTER);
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
            List<Pesanan> daftar = pesananDAO.findByUser(Session.getUser().getId());
            long menunggu = daftar.stream()
                    .filter(p -> Pesanan.MENUNGGU_PEMBAYARAN.equals(p.getStatusPesanan())).count();
            long diproses = daftar.stream()
                    .filter(p -> Pesanan.DIPROSES.equals(p.getStatusPesanan())).count();
            long selesai = daftar.stream()
                    .filter(p -> Pesanan.SELESAI.equals(p.getStatusPesanan())).count();

            lblTotalPesanan.setText(String.valueOf(daftar.size()));
            lblMenungguBayar.setText(String.valueOf(menunggu));
            lblDiproses.setText(String.valueOf(diproses));
            lblSelesai.setText(String.valueOf(selesai));

            terbaruModel.setRowCount(0);
            Map<Integer, String> layananMap = new HashMap<>();
            int batas = Math.min(daftar.size(), 10);
            for (int i = 0; i < batas; i++) {
                Pesanan p = daftar.get(i);
                String namaLayanan = layananMap.computeIfAbsent(p.getIdLayanan(), id -> {
                    Layanan l = layananDAO.findById(id);
                    return l == null ? "-" : l.getNamaLayanan();
                });
                terbaruModel.addRow(new Object[]{
                    p.getKodePesanan(),
                    namaLayanan,
                    p.getIdAkunValorant(),
                    p.getTotalFormat(),
                    p.getStatusPesanan(),
                    p.getTanggalFormat()
                });
            }
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal memuat ringkasan beranda.\n\n" + ex.getMessage());
        }
    }
}
