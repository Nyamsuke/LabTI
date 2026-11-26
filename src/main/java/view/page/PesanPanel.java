package view.page;

import dao.LayananDAO;
import dao.PesananDAO;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import model.Layanan;
import model.Pesanan;
import util.Dialog;
import util.Session;

/** Form pemesanan layanan untuk user. */
public class PesanPanel extends JPanel {

    private final PesananDAO pesananDAO;
    private final LayananDAO layananDAO;
    private final Runnable sesudahPesan;

    private final JComboBox<Layanan> cmbLayanan = new JComboBox<>();
    private final JTextField txtAkun = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JLabel lblHarga = new JLabel("-");

    public PesanPanel(PesananDAO pesananDAO, LayananDAO layananDAO, Runnable sesudahPesan) {
        this.pesananDAO = pesananDAO;
        this.layananDAO = layananDAO;
        this.sesudahPesan = sesudahPesan;

        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(4, 28, 22, 28));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(util.Theme.CARD);
        card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(util.Theme.BORDER),
                new EmptyBorder(24, 26, 24, 26)));

        JLabel judul = util.Theme.label("PESAN LAYANAN", util.Theme.TEXT, 16, true);
        JLabel info = util.Theme.label(
                "Pilih layanan dan masukkan akun Valorant yang akan dijoki.",
                util.Theme.MUTED, 11, false);
        info.setBorder(new EmptyBorder(4, 0, 14, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 4, 5, 4);

        card.add(judul, gbc);
        gbc.gridy++;
        card.add(info, gbc);
        gbc.gridy++;

        tambahBaris(card, gbc, "Layanan", cmbLayanan);
        tambahBaris(card, gbc, "Harga", lblHarga);
        tambahBaris(card, gbc, "ID Akun Valorant", util.Theme.field(txtAkun));
        tambahBaris(card, gbc, "Password Valorant", util.Theme.field(txtPassword));

        JButton btnPesan = util.Theme.button("KIRIM PESANAN", true);
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.insets = new Insets(18, 4, 0, 4);
        card.add(btnPesan, gbc);

        cmbLayanan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Layanan) {
                    Layanan l = (Layanan) value;
                    setText(l.getNamaLayanan() + " (" + l.getRankAwal() + " - "
                            + l.getRankTujuan() + ")");
                } else {
                    setText("-- Pilih Layanan --");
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
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 4, 5, 4);
        panel.add(util.Theme.label(label, util.Theme.MUTED, 11, true), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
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
        lblHarga.setText(l == null ? "-" : l.getHargaFormat());
        lblHarga.setFont(util.Theme.bold(13));
        lblHarga.setForeground(util.Theme.TEXT);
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
            Dialog.warning(this, "ID akun dan password Valorant wajib diisi.");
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
            Dialog.info(this, "Pesanan berhasil dibuat.\n\nKode: "
                    + tersimpan.getKodePesanan()
                    + "\nStatus: " + tersimpan.getStatusPesanan()
                    + "\n\nSilakan lanjut ke pembayaran.");

            txtAkun.setText("");
            txtPassword.setText("");
            sesudahPesan.run();
        } catch (RuntimeException ex) {
            Dialog.error(this, "Gagal menyimpan pesanan.\n\n" + ex.getMessage());
        }
    }
}
