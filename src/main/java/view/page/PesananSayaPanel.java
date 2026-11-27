package view.page;

import dao.LayananDAO;
import dao.PembayaranDAO;
import dao.PesananDAO;
import dao.RiwayatStatusDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
import main.Main;
import model.Layanan;
import model.Pembayaran;
import model.Pesanan;
import model.RiwayatStatus;
import util.CryptoUtil;
import util.Dialog;
import util.Session;
import util.Theme;

public class PesananSayaPanel extends JPanel {

    private static final String[] KOLOM = {
        "ID", "Kode Pesanan", "Layanan", "Akun Valorant", "Total", "Status Pesanan", "Tanggal"
    };

    private final PesananDAO pesananDAO;
    private final LayananDAO layananDAO;
    private final PembayaranDAO pembayaranDAO;
    private final RiwayatStatusDAO riwayatDAO;
    private final Runnable sesudahUbah;

    private final DefaultTableModel tableModel = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(tableModel);
    private final JTextField txtCari = Theme.field(new JTextField(14));
    private final JComboBox<String> cmbStatus = Theme.comboBox(new JComboBox<>());

    public PesananSayaPanel(PesananDAO pesananDAO, LayananDAO layananDAO) {
        this(pesananDAO, layananDAO,
                Main.getContext().getBean(PembayaranDAO.class),
                Main.getContext().getBean(RiwayatStatusDAO.class),
                null);
    }

    public PesananSayaPanel(PesananDAO pesananDAO, LayananDAO layananDAO,
            PembayaranDAO pembayaranDAO, RiwayatStatusDAO riwayatDAO,
            Runnable sesudahUbah) {
        this.pesananDAO = pesananDAO;
        this.layananDAO = layananDAO;
        this.pembayaranDAO = pembayaranDAO;
        this.riwayatDAO = riwayatDAO;
        this.sesudahUbah = sesudahUbah;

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
        judulBox.add(Theme.label("PESANAN SAYA", Theme.TEXT, 16, true));
        JLabel sub = Theme.label(
                "Pantau status pesanan, lihat riwayat perubahan, atau perbarui identitas akun Valorant.",
                Theme.MUTED, 11, false);
        sub.setBorder(new EmptyBorder(4, 0, 0, 0));
        judulBox.add(sub);
        header.add(judulBox, BorderLayout.WEST);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);

        JButton btnDetail = tombol("DETAIL & RIWAYAT", true);
        btnDetail.addActionListener(e -> detail());
        aksi.add(btnDetail);

        JButton btnUbahAkun = tombol("UBAH AKUN VALORANT", false);
        btnUbahAkun.addActionListener(e -> ubahAkunValorant());
        aksi.add(btnUbahAkun);

        JButton btnBatal = tombol("BATALKAN", false);
        btnBatal.addActionListener(e -> batalkanPesanan());
        aksi.add(btnBatal);

        JButton btnRefresh = tombol("REFRESH", false);
        btnRefresh.addActionListener(e -> refresh());
        aksi.add(btnRefresh);

        header.add(aksi, BorderLayout.EAST);
        utara.add(header, BorderLayout.NORTH);

        JPanel barFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barFilter.setOpaque(false);
        barFilter.add(Theme.label("Cari:", Theme.MUTED, 11, true));
        txtCari.setPreferredSize(new Dimension(200, 38));
        txtCari.setMaximumSize(new Dimension(200, 38));
        txtCari.addActionListener(e -> refresh());
        barFilter.add(txtCari);

        barFilter.add(Theme.label("Status:", Theme.MUTED, 11, true));
        cmbStatus.addItem("Semua Status");
        for (String st : Pesanan.STATUS_LIST) {
            cmbStatus.addItem(st);
        }
        cmbStatus.addActionListener(e -> refresh());
        barFilter.add(cmbStatus);

        JButton btnCari = tombol("FILTER", false);
        btnCari.addActionListener(e -> refresh());
        barFilter.add(btnCari);

        JButton btnReset = tombol("RESET", false);
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            cmbStatus.setSelectedIndex(0);
            refresh();
        });
        barFilter.add(btnReset);

        utara.add(barFilter, BorderLayout.SOUTH);
        add(utara, BorderLayout.NORTH);

        JScrollPane scroll = Theme.scrollTable(tabel);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(170);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(140);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(155);
        tabel.getColumnModel().getColumn(6).setPreferredWidth(160);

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
        JButton btn = Theme.button(teks, utama);
        btn.setMaximumSize(new Dimension(175, 38));
        return btn;
    }

    public final void refresh() {
        tableModel.setRowCount(0);
        try {
            Map<Integer, String> namaLayanan = new HashMap<>();
            List<Pesanan> daftar = pesananDAO.findByUser(Session.getUser().getId());
            String cari = txtCari.getText().trim().toLowerCase();
            String statusFilter = String.valueOf(cmbStatus.getSelectedItem());

            for (Pesanan p : daftar) {
                if (!"Semua Status".equals(statusFilter)
                        && !statusFilter.equals(p.getStatusPesanan())) {
                    continue;
                }
                String nama = namaLayanan.computeIfAbsent(p.getIdLayanan(), id -> {
                    Layanan l = layananDAO.findById(id);
                    return l == null ? "-" : l.getNamaLayanan();
                });
                String gabungan = (p.getKodePesanan() + " " + nama + " "
                        + p.getIdAkunValorant() + " " + p.getStatusPesanan()).toLowerCase();
                if (!cari.isEmpty() && !gabungan.contains(cari)) {
                    continue;
                }
                tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getKodePesanan(),
                    nama,
                    p.getIdAkunValorant(),
                    p.getTotalFormat(),
                    p.getStatusPesanan(),
                    p.getTanggalFormat()
                });
            }
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal memuat pesanan.\n\n" + ex.getMessage());
        }
    }

    private Pesanan terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            Dialog.warning(this, "Pilih salah satu pesanan pada tabel terlebih dahulu.");
            return null;
        }
        int id = (int) tableModel.getValueAt(baris, 0);
        Pesanan p = pesananDAO.findById(id);
        if (p == null || p.getIdUser() != Session.getUser().getId()) {
            Dialog.warning(this, "Pesanan tidak ditemukan. Silakan refresh.");
            refresh();
            return null;
        }
        return p;
    }

    private void detail() {
        Pesanan p = terpilih();
        if (p == null) {
            return;
        }
        Layanan layanan = layananDAO.findById(p.getIdLayanan());

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 6, 4, 6);

        barisDetail(panel, gbc, "Kode Pesanan", p.getKodePesanan());
        barisDetail(panel, gbc, "Layanan", layanan == null ? "-"
                : layanan.getNamaLayanan() + " (" + layanan.getRankAwal() + " -> " + layanan.getRankTujuan() + ")");
        barisDetail(panel, gbc, "ID Akun Valorant", p.getIdAkunValorant());

        JPasswordField pwd = new JPasswordField(CryptoUtil.decrypt(p.getPasswordValorant()), 22);
        pwd.setEditable(false);
        char defaultEcho = pwd.getEchoChar();
        JCheckBox chk = new JCheckBox("Tampilkan");
        chk.addActionListener(e -> pwd.setEchoChar(chk.isSelected() ? '\0' : defaultEcho));
        JPanel pwdPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pwdPanel.add(pwd);
        pwdPanel.add(chk);
        barisKomponen(panel, gbc, "Password Valorant", pwdPanel);

        barisDetail(panel, gbc, "Total Tagihan", p.getTotalFormat());
        barisDetail(panel, gbc, "Status Pesanan", p.getStatusPesanan());
        barisDetail(panel, gbc, "Tanggal Pesan", p.getTanggalFormat());

        List<Pembayaran> bayarList = pembayaranDAO.findByPesanan(p.getId());
        if (bayarList.isEmpty()) {
            barisDetail(panel, gbc, "Pembayaran", "Belum ada pembayaran terkirim");
        } else {
            for (Pembayaran b : bayarList) {
                barisDetail(panel, gbc, "Pembayaran",
                        b.getMetode() + " | " + b.getNominalFormat() + " | " + b.getStatusPembayaran());
            }
        }

        DefaultTableModel riwayatModel = new DefaultTableModel(
                new String[]{"Status Sebelumnya", "Status Baru", "Waktu Perubahan"}, 0) {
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
        JTable tblRiwayat = new JTable(riwayatModel);
        tblRiwayat.setRowHeight(24);
        JScrollPane scrollRiwayat = new JScrollPane(tblRiwayat);
        scrollRiwayat.setPreferredSize(new Dimension(520, 125));

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 6, 4, 6);
        panel.add(new JLabel("<html><b>Riwayat Perubahan Status:</b></html>"), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(2, 6, 4, 6);
        panel.add(scrollRiwayat, gbc);

        JOptionPane.showMessageDialog(this, panel,
                "Detail Pesanan - " + p.getKodePesanan(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void ubahAkunValorant() {
        Pesanan p = terpilih();
        if (p == null) {
            return;
        }
        if (Pesanan.SELESAI.equals(p.getStatusPesanan())
                || Pesanan.DIBATALKAN.equals(p.getStatusPesanan())) {
            Dialog.warning(this, "Identitas akun tidak dapat diubah karena pesanan sudah "
                    + p.getStatusPesanan() + ".");
            return;
        }

        JTextField txtAkunBaru = new JTextField(p.getIdAkunValorant(), 22);
        JPasswordField txtPasswordBaru = new JPasswordField(
                CryptoUtil.decrypt(p.getPasswordValorant()), 22);
        char defaultEcho = txtPasswordBaru.getEchoChar();
        JCheckBox chkShow = new JCheckBox("Tampilkan password");
        chkShow.addActionListener(e -> txtPasswordBaru.setEchoChar(chkShow.isSelected() ? '\0' : defaultEcho));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 6, 5, 6);

        barisDetail(form, gbc, "Kode Pesanan", p.getKodePesanan());
        barisKomponen(form, gbc, "ID Akun Valorant", txtAkunBaru);
        barisKomponen(form, gbc, "Password Valorant", txtPasswordBaru);
        barisKomponen(form, gbc, "", chkShow);

        int opsi = JOptionPane.showConfirmDialog(this, form,
                "Perbarui Identitas Akun Valorant",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opsi != JOptionPane.OK_OPTION) {
            return;
        }

        String akun = txtAkunBaru.getText().trim();
        String pass = new String(txtPasswordBaru.getPassword());
        if (akun.length() < 3 || pass.isEmpty()) {
            Dialog.warning(this, "ID Akun Valorant (min. 3 karakter) dan Password wajib diisi.");
            return;
        }

        try {
            pesananDAO.updateAkunValorant(p.getId(), akun, pass);
            Dialog.info(this, "Identitas akun Valorant berhasil diperbarui dan dienkripsi ulang.");
            refresh();
            if (sesudahUbah != null) {
                sesudahUbah.run();
            }
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal memperbarui akun Valorant.\n\n" + ex.getMessage());
        }
    }

    private void batalkanPesanan() {
        Pesanan p = terpilih();
        if (p == null) {
            return;
        }
        if (!Pesanan.MENUNGGU_PEMBAYARAN.equals(p.getStatusPesanan())) {
            Dialog.warning(this, "Hanya pesanan berstatus 'Menunggu Pembayaran' yang dapat dibatalkan sendiri.");
            return;
        }
        if (!Dialog.confirm(this, "Yakin ingin membatalkan pesanan " + p.getKodePesanan() + "?")) {
            return;
        }
        try {
            pesananDAO.updateStatus(p.getId(), Pesanan.DIBATALKAN);
            Dialog.info(this, "Pesanan " + p.getKodePesanan() + " telah dibatalkan.");
            refresh();
            if (sesudahUbah != null) {
                sesudahUbah.run();
            }
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal membatalkan pesanan.\n\n" + ex.getMessage());
        }
    }

    private void barisDetail(JPanel panel, GridBagConstraints gbc, String label, String nilai) {
        barisKomponen(panel, gbc, label, new JLabel(nilai == null ? "-" : nilai));
    }

    private void barisKomponen(JPanel panel, GridBagConstraints gbc, String label, java.awt.Component comp) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("<html><b>" + label + "</b></html>"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(comp, gbc);
        gbc.gridy++;
    }
}
