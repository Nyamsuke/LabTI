package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceUnit;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import model.Pesanan;
import model.RiwayatStatus;
import org.springframework.stereotype.Repository;
import util.CryptoUtil;

@Repository
public class PesananDAO {

    private static final Random RANDOM = new Random();

    @PersistenceUnit
    private EntityManagerFactory entityManagerFactory;

    public void setEntityManagerFactory(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    public List<Pesanan> findAll() {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM Pesanan p ORDER BY p.tanggalPesanan DESC, p.id DESC",
                    Pesanan.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Pesanan> findByUser(int idUser) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM Pesanan p WHERE p.idUser = :idUser "
                    + "ORDER BY p.tanggalPesanan DESC, p.id DESC",
                    Pesanan.class)
                    .setParameter("idUser", idUser)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Pesanan> findByStatus(String status) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM Pesanan p WHERE p.statusPesanan = :status "
                    + "ORDER BY p.tanggalPesanan DESC, p.id DESC",
                    Pesanan.class)
                    .setParameter("status", status)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Pesanan findById(int id) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.find(Pesanan.class, id);
        } finally {
            em.close();
        }
    }

    public Pesanan findByKode(String kode) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM Pesanan p WHERE p.kodePesanan = :kode", Pesanan.class)
                    .setParameter("kode", kode)
                    .setMaxResults(1)
                    .getResultList().stream().findFirst().orElse(null);
        } finally {
            em.close();
        }
    }

    public String generateKode() {
        String tanggal = DateTimeFormatter.ofPattern("yyMMdd").format(LocalDate.now());
        String kode;
        do {
            kode = "VJ-" + tanggal + "-" + String.format("%04d", RANDOM.nextInt(10000));
        } while (findByKode(kode) != null);
        return kode;
    }

    public Pesanan insert(Pesanan pesanan) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            if (pesanan.getKodePesanan() == null || pesanan.getKodePesanan().isBlank()) {
                pesanan.setKodePesanan(generateKode());
            }
            if (pesanan.getTanggalPesanan() == null) {
                pesanan.setTanggalPesanan(LocalDateTime.now());
            }
            if (pesanan.getStatusPesanan() == null || pesanan.getStatusPesanan().isBlank()) {
                pesanan.setStatusPesanan(Pesanan.MENUNGGU_PEMBAYARAN);
            }
            if (pesanan.getPasswordValorant() != null) {
                pesanan.setPasswordValorant(CryptoUtil.encrypt(pesanan.getPasswordValorant()));
            }
            em.persist(pesanan);
            em.flush();

            RiwayatStatus awal = new RiwayatStatus();
            awal.setIdPesanan(pesanan.getId());
            awal.setStatusLama("Pesanan Dibuat");
            awal.setStatusBaru(pesanan.getStatusPesanan());
            awal.setWaktuPerubahan(pesanan.getTanggalPesanan());
            em.persist(awal);

            transaction.commit();
            return pesanan;
        } catch (RuntimeException ex) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }

    public void updateAkunValorant(int id, String idAkunBaru, String passwordBaru) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            Pesanan pesanan = em.find(Pesanan.class, id);
            if (pesanan == null) {
                throw new IllegalArgumentException("Pesanan dengan id " + id + " tidak ditemukan.");
            }
            pesanan.setIdAkunValorant(idAkunBaru);
            if (passwordBaru != null && !passwordBaru.isBlank()) {
                pesanan.setPasswordValorant(CryptoUtil.encrypt(passwordBaru));
            }
            transaction.commit();
        } catch (RuntimeException ex) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }

    public void updateStatus(int id, String statusBaru) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            Pesanan pesanan = em.find(Pesanan.class, id);
            if (pesanan == null) {
                throw new IllegalArgumentException("Pesanan dengan id " + id + " tidak ditemukan.");
            }
            String statusLama = pesanan.getStatusPesanan();
            if (!statusBaru.equals(statusLama)) {
                pesanan.setStatusPesanan(statusBaru);

                RiwayatStatus riwayat = new RiwayatStatus();
                riwayat.setIdPesanan(pesanan.getId());
                riwayat.setStatusLama(statusLama);
                riwayat.setStatusBaru(statusBaru);
                riwayat.setWaktuPerubahan(LocalDateTime.now());
                em.persist(riwayat);
            }
            transaction.commit();
        } catch (RuntimeException ex) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }
}
