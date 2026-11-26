package view.page;

import dao.LayananDAO;
import dao.PesananDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Layanan;
import model.Pesanan;
import util.Dialog;
import util.Session;
import util.Theme;

/** Daftar pesanan milik user yang sedang login (read-only). */
public class PesananSayaPanel extends JPanel {

    private static final String[] KOLOM = {
        "Kode", "Layanan", "Akun Valorant", "Total", "Status", "Tanggal"
    };

    private final PesananDAO pesananDAO;
    private final LayananDAO layananDAO;
    private final DefaultTableModel tableModel = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(tableModel);

    public PesananSayaPanel(PesananDAO pesananDAO, LayananDAO layananDAO) {
        this.pesananDAO = pesananDAO;
        this.layananDAO = layananDAO;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(4, 28, 22, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.label("PESANAN SAYA", Theme.TEXT, 16, true), BorderLayout.WEST);

        JButton btnRefresh = Theme.button("REFRESH", false);
        btnRefresh.setMaximumSize(new java.awt.Dimension(160, 40));
        btnRefresh.addActionListener(e -> refresh());
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        kanan.setOpaque(false);
        kanan.add(btnRefresh);
        header.add(kanan, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        tabel.setRowHeight(30);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setBackground(Theme.CARD);
        tabel.setForeground(Theme.TEXT);
        tabel.setGridColor(Theme.BORDER);
        tabel.setSelectionBackground(Theme.RED);
        tabel.setSelectionForeground(Theme.TEXT);
        tabel.setFont(Theme.regular(12));
        tabel.getTableHeader().setFont(Theme.bold(11));
        tabel.getTableHeader().setBackground(Theme.SIDEBAR);
        tabel.getTableHeader().setForeground(Theme.TEXT);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(170);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(130);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(160);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBackground(Theme.CARD);
        scroll.getViewport().setBackground(Theme.CARD);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    public final void refresh() {
        tableModel.setRowCount(0);
        try {
            Map<Integer, String> namaLayanan = new HashMap<>();
            List<Pesanan> daftar = pesananDAO.findByUser(Session.getUser().getId());
            for (Pesanan p : daftar) {
                String nama = namaLayanan.computeIfAbsent(p.getIdLayanan(), id -> {
                    Layanan l = layananDAO.findById(id);
                    return l == null ? "-" : l.getNamaLayanan();
                });
                tableModel.addRow(new Object[]{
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
}
