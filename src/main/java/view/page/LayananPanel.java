package view.page;

import dao.LayananDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Layanan;
import util.Dialog;
import util.Theme;

public class LayananPanel extends JPanel {

    private static final String[] KOLOM = {
        "ID", "Nama Layanan", "Rank Awal", "Rank Tujuan", "Harga", "Status", "Deskripsi"
    };

    private final LayananDAO dao;
    private final boolean admin;
    private final DefaultTableModel tableModel = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(tableModel);
    private final JTextField txtCari = Theme.field(new JTextField(14));
    private final JComboBox<String> cmbRank = Theme.comboBox(new JComboBox<>());
    private final JComboBox<String> cmbStatusFilter = Theme.comboBox(
            new JComboBox<>(new String[]{"Semua Status", "Aktif", "Nonaktif"}));
    private boolean sedangMuatFilter;

    private final JButton btnEdit;
    private final JButton btnHapus;
    private final JButton btnStatus;

    public LayananPanel(LayananDAO dao, boolean admin) {
        this.dao = dao;
        this.admin = admin;

        setBackground(Theme.BG);
        setBorder(new EmptyBorder(4, 28, 22, 28));
        setLayout(new BorderLayout(0, 12));

        JPanel utara = new JPanel(new BorderLayout(0, 10));
        utara.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel judul = Theme.label(admin ? "MANAJEMEN LAYANAN" : "DAFTAR LAYANAN",
                Theme.TEXT, 16, true);
        JLabel keterangan = Theme.label(
                admin ? "Tambah, ubah, hapus, cari, dan atur status layanan joki."
                        : "Cari dan pilih paket layanan peningkatan rank Valorant yang tersedia.",
                Theme.MUTED, 11, false);
        keterangan.setBorder(new EmptyBorder(4, 0, 0, 0));

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new javax.swing.BoxLayout(teks, javax.swing.BoxLayout.Y_AXIS));
        teks.add(judul);
        teks.add(keterangan);
        header.add(teks, BorderLayout.WEST);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);

        if (admin) {
            JButton btnTambah = tombol("TAMBAH", true);
            btnTambah.addActionListener(e -> tambah());
            aksi.add(btnTambah);

            btnEdit = tombol("EDIT", false);
            btnEdit.addActionListener(e -> edit());
            aksi.add(btnEdit);

            btnHapus = tombol("HAPUS", false);
            btnHapus.addActionListener(e -> hapus());
            aksi.add(btnHapus);

            btnStatus = tombol("AKTIF/NONAKTIF", false);
            btnStatus.addActionListener(e -> ubahStatus());
            aksi.add(btnStatus);
        } else {
            btnEdit = null;
            btnHapus = null;
            btnStatus = null;
        }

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

        barFilter.add(Theme.label("Rank Awal:", Theme.MUTED, 11, true));
        cmbRank.setPreferredSize(new Dimension(150, 38));
        cmbRank.addItem("Semua Rank");
        cmbRank.addActionListener(e -> {
            if (!sedangMuatFilter) {
                muatTabel();
            }
        });
        barFilter.add(cmbRank);

        if (admin) {
            barFilter.add(Theme.label("Status:", Theme.MUTED, 11, true));
            cmbStatusFilter.setPreferredSize(new Dimension(140, 38));
            cmbStatusFilter.addActionListener(e -> {
                if (!sedangMuatFilter) {
                    muatTabel();
                }
            });
            barFilter.add(cmbStatusFilter);
        }

        JButton btnCari = tombol("FILTER", false);
        btnCari.addActionListener(e -> muatTabel());
        barFilter.add(btnCari);

        JButton btnReset = tombol("RESET", false);
        btnReset.addActionListener(e -> {
            sedangMuatFilter = true;
            txtCari.setText("");
            cmbRank.setSelectedIndex(0);
            cmbStatusFilter.setSelectedIndex(0);
            sedangMuatFilter = false;
            refresh();
        });
        barFilter.add(btnReset);

        utara.add(barFilter, BorderLayout.SOUTH);
        add(utara, BorderLayout.NORTH);

        JScrollPane scroll = Theme.scrollTable(tabel);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(130);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(95);
        tabel.getColumnModel().getColumn(6).setPreferredWidth(260);

        if (admin) {
            tabel.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (e.getClickCount() == 2 && tabel.getSelectedRow() >= 0) {
                        edit();
                    }
                }
            });
            tabel.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    perbaruiTeksTombolStatus();
                }
            });
        }

        add(scroll, BorderLayout.CENTER);
        refresh();
    }

    private JButton tombol(String teks, boolean utama) {
        JButton button = Theme.button(teks, utama);
        button.setMaximumSize(new Dimension(160, 38));
        return button;
    }

    public final void refresh() {
        try {
            List<Layanan> daftar = admin ? dao.findAll() : dao.findAktif();
            perbaruiPilihanRank(daftar);
            muatTabel(daftar);
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal memuat data layanan.\n\n" + ex.getMessage());
        }
    }

    private void perbaruiPilihanRank(List<Layanan> daftar) {
        sedangMuatFilter = true;
        String dipilih = (String) cmbRank.getSelectedItem();
        Set<String> ranks = new LinkedHashSet<>();
        ranks.add("Semua Rank");
        for (Layanan l : daftar) {
            if (l.getRankAwal() != null && !l.getRankAwal().isBlank()) {
                ranks.add(l.getRankAwal());
            }
        }
        cmbRank.removeAllItems();
        for (String r : ranks) {
            cmbRank.addItem(r);
        }
        if (dipilih != null && ranks.contains(dipilih)) {
            cmbRank.setSelectedItem(dipilih);
        } else {
            cmbRank.setSelectedIndex(0);
        }
        sedangMuatFilter = false;
    }

    private void muatTabel() {
        try {
            List<Layanan> daftar = admin ? dao.findAll() : dao.findAktif();
            muatTabel(daftar);
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal memuat data layanan.\n\n" + ex.getMessage());
        }
    }

    private void muatTabel(List<Layanan> daftar) {
        tableModel.setRowCount(0);
        String cari = txtCari.getText().trim().toLowerCase();
        String rankFilter = String.valueOf(cmbRank.getSelectedItem());
        String statusFilter = String.valueOf(cmbStatusFilter.getSelectedItem());

        for (Layanan l : daftar) {
            if (!"Semua Rank".equals(rankFilter) && !rankFilter.equalsIgnoreCase(l.getRankAwal())) {
                continue;
            }
            if (admin && !"Semua Status".equals(statusFilter)
                    && !statusFilter.equalsIgnoreCase(l.getStatus())) {
                continue;
            }
            String gabungan = (l.getNamaLayanan() + " " + l.getRankAwal() + " "
                    + l.getRankTujuan() + " " + l.getStatus() + " "
                    + (l.getDeskripsi() == null ? "" : l.getDeskripsi())).toLowerCase();
            if (!cari.isEmpty() && !gabungan.contains(cari)) {
                continue;
            }
            tableModel.addRow(new Object[]{
                l.getId(),
                l.getNamaLayanan(),
                l.getRankAwal(),
                l.getRankTujuan(),
                l.getHargaFormat(),
                l.getStatus(),
                l.getDeskripsi() == null ? "" : l.getDeskripsi()
            });
        }
        perbaruiTeksTombolStatus();
    }

    private Layanan terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            Dialog.warning(this, "Pilih layanan terlebih dahulu.");
            return null;
        }
        int id = (int) tableModel.getValueAt(baris, 0);
        Layanan layanan = dao.findById(id);
        if (layanan == null) {
            Dialog.warning(this, "Layanan tidak ditemukan. Silakan refresh.");
            refresh();
        }
        return layanan;
    }

    private void perbaruiTeksTombolStatus() {
        if (btnStatus == null) {
            return;
        }
        int baris = tabel.getSelectedRow();
        boolean aktif = baris >= 0
                && "Aktif".equalsIgnoreCase(String.valueOf(tableModel.getValueAt(baris, 5)));
        btnStatus.setText(aktif ? "NONAKTIFKAN" : "AKTIFKAN");
    }

    private void tambah() {
        Layanan hasil = tampilForm(new Layanan(), "Tambah Layanan");
        if (hasil == null) {
            return;
        }
        try {
            if (dao.namaExists(hasil.getNamaLayanan(), 0)) {
                Dialog.warning(this, "Nama layanan sudah digunakan.");
                return;
            }
            dao.save(hasil);
            Dialog.info(this, "Layanan berhasil ditambahkan.");
            refresh();
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal menyimpan layanan.\n\n" + ex.getMessage());
        }
    }

    private void edit() {
        Layanan dipilih = terpilih();
        if (dipilih == null) {
            return;
        }
        Layanan hasil = tampilForm(dipilih, "Ubah Layanan");
        if (hasil == null) {
            return;
        }
        try {
            if (dao.namaExists(hasil.getNamaLayanan(), hasil.getId())) {
                Dialog.warning(this, "Nama layanan sudah digunakan.");
                return;
            }
            dao.save(hasil);
            Dialog.info(this, "Layanan berhasil diubah.");
            refresh();
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal mengubah layanan.\n\n" + ex.getMessage());
        }
    }

    private void hapus() {
        Layanan dipilih = terpilih();
        if (dipilih == null) {
            return;
        }
        if (!Dialog.confirm(this, "Hapus layanan \"" + dipilih.getNamaLayanan() + "\"?")) {
            return;
        }
        try {
            dao.delete(dipilih.getId());
            Dialog.info(this, "Layanan berhasil dihapus.");
            refresh();
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal menghapus layanan.\n\n"
                    + "Pastikan layanan belum dipakai oleh pesanan (atau nonaktifkan saja).\n\n"
                    + ex.getMessage());
        }
    }

    private void ubahStatus() {
        Layanan dipilih = terpilih();
        if (dipilih == null) {
            return;
        }
        String statusBaru = dipilih.isAktif() ? "Nonaktif" : "Aktif";
        try {
            dipilih.setStatus(statusBaru);
            dao.save(dipilih);
            Dialog.info(this, "Status layanan diubah menjadi " + statusBaru + ".");
            refresh();
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal mengubah status.\n\n" + ex.getMessage());
        }
    }

    private Layanan tampilForm(Layanan sumber, String judul) {
        JTextField txtNama = Theme.field(
                new JTextField(sumber.getNamaLayanan() == null ? "" : sumber.getNamaLayanan(), 22));
        JTextField txtAwal = Theme.field(
                new JTextField(sumber.getRankAwal() == null ? "" : sumber.getRankAwal(), 22));
        JTextField txtTujuan = Theme.field(
                new JTextField(sumber.getRankTujuan() == null ? "" : sumber.getRankTujuan(), 22));
        JTextField txtHarga = Theme.field(new JTextField(
                sumber.getHarga() == null ? "" : sumber.getHarga().stripTrailingZeros().toPlainString(), 22));
        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Aktif", "Nonaktif"});
        cmbStatus.setSelectedItem(sumber.getStatus() == null ? "Aktif" : sumber.getStatus());
        JTextArea txtDeskripsi = Theme.textArea(new JTextArea(
                sumber.getDeskripsi() == null ? "" : sumber.getDeskripsi(), 3, 22));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 6, 5, 6);

        tambahBaris(form, gbc, "Nama Layanan", txtNama);
        tambahBaris(form, gbc, "Rank Awal", txtAwal);
        tambahBaris(form, gbc, "Rank Tujuan", txtTujuan);
        tambahBaris(form, gbc, "Harga (Rp)", txtHarga);
        tambahBaris(form, gbc, "Status", cmbStatus);
        tambahBaris(form, gbc, "Deskripsi", new JScrollPane(txtDeskripsi));

        while (true) {
            int pilihan = JOptionPane.showConfirmDialog(this, form, judul,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (pilihan != JOptionPane.OK_OPTION) {
                return null;
            }

            String nama = txtNama.getText().trim();
            String awal = txtAwal.getText().trim();
            String tujuan = txtTujuan.getText().trim();
            String hargaTeks = txtHarga.getText().trim();

            if (nama.isEmpty() || awal.isEmpty() || tujuan.isEmpty() || hargaTeks.isEmpty()) {
                Dialog.warning(this, "Nama, rank awal, rank tujuan, dan harga wajib diisi.");
                continue;
            }

            BigDecimal harga;
            try {
                harga = new BigDecimal(hargaTeks.replace(".", "").replace(",", "."));
                if (harga.signum() <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                Dialog.warning(this, "Harga harus berupa angka positif. Contoh: 40000");
                continue;
            }

            sumber.setNamaLayanan(nama);
            sumber.setRankAwal(awal);
            sumber.setRankTujuan(tujuan);
            sumber.setHarga(harga);
            sumber.setDeskripsi(txtDeskripsi.getText().trim());
            sumber.setStatus(String.valueOf(cmbStatus.getSelectedItem()));
            return sumber;
        }
    }

    private void tambahBaris(JPanel panel, GridBagConstraints gbc, String label, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
        gbc.gridy++;
    }
}
