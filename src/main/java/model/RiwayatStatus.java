package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "riwayat_status")
public class RiwayatStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "id_pesanan", nullable = false)
    private int idPesanan;

    @Column(name = "status_lama", length = 50)
    private String statusLama;

    @Column(name = "status_baru", nullable = false, length = 50)
    private String statusBaru;

    @Column(name = "waktu_perubahan")
    private LocalDateTime waktuPerubahan;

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

    public String getStatusLama() {
        return statusLama;
    }

    public void setStatusLama(String statusLama) {
        this.statusLama = statusLama;
    }

    public String getStatusBaru() {
        return statusBaru;
    }

    public void setStatusBaru(String statusBaru) {
        this.statusBaru = statusBaru;
    }

    public LocalDateTime getWaktuPerubahan() {
        return waktuPerubahan;
    }

    public void setWaktuPerubahan(LocalDateTime waktuPerubahan) {
        this.waktuPerubahan = waktuPerubahan;
    }

    public String getWaktuFormat() {
        return waktuPerubahan == null ? "-" : waktuPerubahan.toString().replace('T', ' ');
    }
}
