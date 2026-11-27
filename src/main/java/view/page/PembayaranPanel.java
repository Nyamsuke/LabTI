package view.page;

import dao.LayananDAO;
import dao.PembayaranDAO;
import dao.PesananDAO;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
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

public class PembayaranPanel extends JPanel {

    public static final String[] METODE = {"Transfer Bank", "E-Wallet", "QRIS"};

    private final PesananDAO pesananDAO;
    private final LayananDAO layananDAO;
    private final PembayaranDAO pembayaranDAO;
    private final Runnable sesudahBayar;

    private final JComboBox<Pesanan> cmbPesanan = Theme.comboBox(new JComboBox<>());
    private final JComboBox<String> cmbMetode = Theme.comboBox(new JComboBox<>(METODE));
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

    public PembayaranPanel(PesananDAO pesananDAO, LayananDAO layananDAO,
            PembayaranDAO pembayaranDAO, Runnable sesudahBayar) {
        this.pesananDAO = pesananDAO;
        this.layananDAO = layananDAO;
        this.pembayaranDAO = pembayaranDAO;
        this.sesudahBayar = sesudahBayar;

        setBackground(Theme.BG);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(4, 28, 22, 28));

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

        tambahBaris(card, gbc, "Pilih Pesanan", cmbPesanan);
        tambahBaris(card, gbc, "Detail Pesanan", lblInfo);
        tambahBaris(card, gbc, "Metode Pembayaran", cmbMetode);
        tambahBaris(card, gbc, "Tujuan Pembayaran", lblInstruksi);
        tambahBaris(card, gbc, "Nominal Bayar (Rp)", txtNominal);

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

        add(card, BorderLayout.NORTH);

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

        add(bawah, BorderLayout.CENTER);
        perbaruiInstruksi();
        muatUlangPesanan();
    }

    private void tambahBaris(JPanel panel, GridBagConstraints gbc, String label, Component field) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 4, 6, 16);
        panel.add(Theme.label(label, Theme.MUTED, 11, true), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.insets = new Insets(6, 4, 6, 4);
        panel.add(field, gbc);
        gbc.gridy++;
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
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal menyimpan pembayaran.\n\n" + ex.getMessage());
        }
    }
}
