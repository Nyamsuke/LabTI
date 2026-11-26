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
@Table(name = "pesanan")
public class Pesanan {

    public static final String MENUNGGU_PEMBAYARAN = "Menunggu Pembayaran";
    public static final String MENUNGGU_KONFIRMASI = "Menunggu Konfirmasi";
    public static final String DIPROSES = "Diproses";
    public static final String SELESAI = "Selesai";
    public static final String DIBATALKAN = "Dibatalkan";

    public static final String[] STATUS_LIST = {
        MENUNGGU_PEMBAYARAN, MENUNGGU_KONFIRMASI, DIPROSES, SELESAI, DIBATALKAN
    };

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "kode_pesanan", nullable = false, length = 30, unique = true)
    private String kodePesanan;

    @Column(name = "id_user", nullable = false)
    private int idUser;

    @Column(name = "id_layanan", nullable = false)
    private int idLayanan;

    @Column(name = "id_akun_valorant", nullable = false, length = 100)
    private String idAkunValorant;

    @Column(name = "password_valorant", nullable = false, length = 100)
    private String passwordValorant;

    @Column(name = "tanggal_pesanan")
    private LocalDateTime tanggalPesanan;

    @Column(name = "total_harga", nullable = false)
    private BigDecimal totalHarga;

    @Column(name = "status_pesanan", length = 50)
    private String statusPesanan = MENUNGGU_PEMBAYARAN;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKodePesanan() {
        return kodePesanan;
    }

    public void setKodePesanan(String kodePesanan) {
        this.kodePesanan = kodePesanan;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public int getIdLayanan() {
        return idLayanan;
    }

    public void setIdLayanan(int idLayanan) {
        this.idLayanan = idLayanan;
    }

    public String getIdAkunValorant() {
        return idAkunValorant;
    }

    public void setIdAkunValorant(String idAkunValorant) {
        this.idAkunValorant = idAkunValorant;
    }

    public String getPasswordValorant() {
        return passwordValorant;
    }

    public void setPasswordValorant(String passwordValorant) {
        this.passwordValorant = passwordValorant;
    }

    public LocalDateTime getTanggalPesanan() {
        return tanggalPesanan;
    }

    public void setTanggalPesanan(LocalDateTime tanggalPesanan) {
        this.tanggalPesanan = tanggalPesanan;
    }

    public BigDecimal getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(BigDecimal totalHarga) {
        this.totalHarga = totalHarga;
    }

    public String getStatusPesanan() {
        return statusPesanan;
    }

    public void setStatusPesanan(String statusPesanan) {
        this.statusPesanan = statusPesanan;
    }

    public String getTotalFormat() {
        if (totalHarga == null) {
            return "-";
        }
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).format(totalHarga);
    }

    public String getTanggalFormat() {
        return tanggalPesanan == null ? "-" : tanggalPesanan.toString().replace('T', ' ');
    }
}
