package view.page;

import dao.LayananDAO;
import dao.PesananDAO;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import model.Layanan;
import model.Pesanan;
import util.Dialog;
import util.Session;
import util.Theme;

public class PesanPanel extends JPanel {

    private final PesananDAO pesananDAO;
    private final LayananDAO layananDAO;
    private final Runnable sesudahPesan;

    private final JComboBox<Layanan> cmbLayanan = Theme.comboBox(new JComboBox<>());
    private final JTextField txtAkun = Theme.field(new JTextField(24));
    private final JPasswordField txtPassword = Theme.field(new JPasswordField(24));
    private final JLabel lblTargetRank = Theme.label("-", Theme.TEXT, 13, false);
    private final JLabel lblDeskripsi = Theme.label("-", Theme.MUTED, 12, false);
    private final JLabel lblHarga = Theme.label("-", Theme.TEXT, 15, true);

    public PesanPanel(PesananDAO pesananDAO, LayananDAO layananDAO, Runnable sesudahPesan) {
        this.pesananDAO = pesananDAO;
        this.layananDAO = layananDAO;
        this.sesudahPesan = sesudahPesan;

        setBackground(Theme.BG);
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(4, 28, 22, 28));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(24, 28, 26, 28)));

        JLabel judul = Theme.label("FORM PEMESANAN LAYANAN JOKI", Theme.TEXT, 16, true);
        JLabel info = Theme.label(
                "Pilih paket joki rank yang diinginkan, kemudian isi Identitas Akun Valorant Anda dengan benar.",
                Theme.MUTED, 12, false);
        info.setBorder(new EmptyBorder(4, 0, 12, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);

        card.add(judul, gbc);
        gbc.gridy++;
        card.add(info, gbc);
        gbc.gridy++;

        tambahBaris(card, gbc, "Paket Layanan", cmbLayanan);
        tambahBaris(card, gbc, "Target Peningkatan", lblTargetRank);
        tambahBaris(card, gbc, "Deskripsi Paket", lblDeskripsi);
        tambahBaris(card, gbc, "Total Biaya", lblHarga);

        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER);
        sep.setBackground(Theme.BORDER);
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 4, 10, 4);
        card.add(sep, gbc);
        gbc.gridy++;

        JLabel subAkun = Theme.label("IDENTITAS AKUN VALORANT", Theme.TEXT, 13, true);
        gbc.insets = new Insets(2, 4, 2, 4);
        card.add(subAkun, gbc);
        gbc.gridy++;

        JLabel catatanAkun = Theme.label(
                "Masukkan Riot ID / Username akun (contoh: PlayerOne#SEA). Password dienkripsi otomatis (AES-GCM).",
                Theme.MUTED, 11, false);
        gbc.insets = new Insets(0, 4, 10, 4);
        card.add(catatanAkun, gbc);
        gbc.gridy++;

        tambahBaris(card, gbc, "ID Akun Valorant", txtAkun);
        tambahBaris(card, gbc, "Password Valorant", txtPassword);

        char defaultEcho = txtPassword.getEchoChar();
        JCheckBox chkShow = Theme.checkBox("Tampilkan password Valorant");
        chkShow.addActionListener(e -> txtPassword.setEchoChar(chkShow.isSelected() ? '\0' : defaultEcho));
        gbc.gridx = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 4, 8, 4);
        card.add(chkShow, gbc);
        gbc.gridy++;

        JButton btnPesan = Theme.button("BUAT PESANAN SEKARANG", true);
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 4, 0, 4);
        card.add(btnPesan, gbc);

        cmbLayanan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Layanan) {
                    Layanan l = (Layanan) value;
                    setText(l.getNamaLayanan() + "  (" + l.getRankAwal() + " -> "
                            + l.getRankTujuan() + ")  -  " + l.getHargaFormat());
                } else {
                    setText("-- Pilih Paket Layanan --");
                }
                return this;
            }
        });
        cmbLayanan.addActionListener(e -> perbaruiHarga());
        btnPesan.addActionListener(e -> kirimPesanan());

        add(card, BorderLayout.NORTH);
        muatUlangLayanan();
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

    public final void muatUlangLayanan() {
        Layanan terpilih = (Layanan) cmbLayanan.getSelectedItem();
        int idTerpilih = terpilih == null ? -1 : terpilih.getId();
        cmbLayanan.removeAllItems();
        for (Layanan l : layananDAO.findAktif()) {
            cmbLayanan.addItem(l);
        }
        for (int i = 0; i < cmbLayanan.getItemCount(); i++) {
            if (cmbLayanan.getItemAt(i).getId() == idTerpilih) {
                cmbLayanan.setSelectedIndex(i);
                break;
            }
        }
        perbaruiHarga();
    }

    private void perbaruiHarga() {
        Layanan l = (Layanan) cmbLayanan.getSelectedItem();
        if (l == null) {
            lblTargetRank.setText("-");
            lblDeskripsi.setText("Tidak ada layanan aktif saat ini.");
            lblHarga.setText("-");
            return;
        }
        lblTargetRank.setText(l.getRankAwal() + "  \u2192  " + l.getRankTujuan());
        lblDeskripsi.setText(l.getDeskripsi() == null || l.getDeskripsi().isBlank()
                ? "-" : l.getDeskripsi());
        lblHarga.setText(l.getHargaFormat());
    }

    private void kirimPesanan() {
        Layanan layanan = (Layanan) cmbLayanan.getSelectedItem();
        String akun = txtAkun.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (layanan == null) {
            Dialog.warning(this, "Pilih layanan terlebih dahulu.");
            return;
        }
        if (akun.isEmpty() || password.isEmpty()) {
            Dialog.warning(this, "Identitas ID Akun Valorant dan Password wajib diisi.");
            return;
        }
        if (akun.length() < 3) {
            Dialog.warning(this, "ID Akun Valorant minimal 3 karakter (contoh: Nama#TAG).");
            txtAkun.requestFocus();
            return;
        }

        if (!Dialog.confirm(this, "Buat pesanan layanan \"" + layanan.getNamaLayanan() + "\"\n"
                + "untuk akun Valorant \"" + akun + "\"\n"
                + "dengan total biaya " + layanan.getHargaFormat() + "?")) {
            return;
        }

        try {
            Pesanan pesanan = new Pesanan();
            pesanan.setIdUser(Session.getUser().getId());
            pesanan.setIdLayanan(layanan.getId());
            pesanan.setIdAkunValorant(akun);
            pesanan.setPasswordValorant(password);
            pesanan.setTotalHarga(layanan.getHarga());
            pesanan.setStatusPesanan(Pesanan.MENUNGGU_PEMBAYARAN);

            Pesanan tersimpan = pesananDAO.insert(pesanan);
            Dialog.info(this, "Pesanan berhasil dibuat!\n\n"
                    + "Kode Pesanan: " + tersimpan.getKodePesanan()
                    + "\nAkun Valorant: " + tersimpan.getIdAkunValorant()
                    + "\nTotal Tagihan: " + tersimpan.getTotalFormat()
                    + "\nStatus: " + tersimpan.getStatusPesanan()
                    + "\n\nSilakan lanjutkan ke menu Pembayaran.");

            txtAkun.setText("");
            txtPassword.setText("");
            if (sesudahPesan != null) {
                sesudahPesan.run();
            }
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal menyimpan pesanan.\n\n" + ex.getMessage());
        }
    }
}
