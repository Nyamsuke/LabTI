package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@Table(name = "pembayaran")
public class Pembayaran {

    public static final String MENUNGGU_KONFIRMASI = "Menunggu Konfirmasi";
    public static final String DIKONFIRMASI = "Dikonfirmasi";
    public static final String DITOLAK = "Ditolak";

    public static final String[] STATUS_LIST = {
        MENUNGGU_KONFIRMASI, DIKONFIRMASI, DITOLAK
    };

    public static final String[] METODE = {
        "Transfer Bank", "E-Wallet", "QRIS"
    };

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "id_pesanan", nullable = false)
    private int idPesanan;

    @Column(name = "metode", nullable = false, length = 50)
    private String metode;

    @Column(name = "nominal", nullable = false)
    private BigDecimal nominal;

    @Column(name = "tanggal_pembayaran")
    private LocalDateTime tanggalPembayaran;

    @Column(name = "status_pembayaran", length = 50)
    private String statusPembayaran = MENUNGGU_KONFIRMASI;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdPesanan() {
        return idPesanan;
    }

    public void setIdPesanan(int idPesanan) {
        this.idPesanan = idPesanan;
    }

    public String getMetode() {
        return metode;
    }

    public void setMetode(String metode) {
        this.metode = metode;
    }

    public BigDecimal getNominal() {
        return nominal;
    }

    public void setNominal(BigDecimal nominal) {
        this.nominal = nominal;
    }

    public LocalDateTime getTanggalPembayaran() {
        return tanggalPembayaran;
    }

    public void setTanggalPembayaran(LocalDateTime tanggalPembayaran) {
        this.tanggalPembayaran = tanggalPembayaran;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public void setStatusPembayaran(String statusPembayaran) {
        this.statusPembayaran = statusPembayaran;
    }

    public String getNominalFormat() {
        if (nominal == null) {
            return "-";
        }
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).format(nominal);
    }

    public String getTanggalFormat() {
        return tanggalPembayaran == null ? "-" : tanggalPembayaran.toString().replace('T', ' ');
    }
}
