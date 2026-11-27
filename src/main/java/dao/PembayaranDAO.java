package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceUnit;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import model.Pembayaran;
import org.springframework.stereotype.Repository;

@Repository
public class PembayaranDAO {

    @PersistenceUnit
    private EntityManagerFactory entityManagerFactory;

    public void setEntityManagerFactory(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    public List<Pembayaran> findAll() {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT b FROM Pembayaran b ORDER BY b.tanggalPembayaran DESC, b.id DESC",
                    Pembayaran.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Pembayaran> findByPesanan(int idPesanan) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT b FROM Pembayaran b WHERE b.idPesanan = :idPesanan "
                    + "ORDER BY b.id DESC",
                    Pembayaran.class)
                    .setParameter("idPesanan", idPesanan)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Pembayaran> findByUser(int idUser) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT b FROM Pembayaran b WHERE b.idPesanan IN "
                    + "(SELECT p.id FROM Pesanan p WHERE p.idUser = :idUser) "
                    + "ORDER BY b.tanggalPembayaran DESC, b.id DESC",
                    Pembayaran.class)
                    .setParameter("idUser", idUser)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Pembayaran findById(int id) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.find(Pembayaran.class, id);
        } finally {
            em.close();
        }
    }

    public boolean hasConfirmed(int idPesanan) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            Long jumlah = em.createQuery(
                    "SELECT COUNT(b) FROM Pembayaran b "
                    + "WHERE b.idPesanan = :idPesanan AND b.statusPembayaran = :status",
                    Long.class)
                    .setParameter("idPesanan", idPesanan)
                    .setParameter("status", Pembayaran.DIKONFIRMASI)
                    .getSingleResult();
            return jumlah != null && jumlah > 0;
        } finally {
            em.close();
        }
    }

    public BigDecimal totalDikonfirmasi() {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            BigDecimal total = em.createQuery(
                    "SELECT COALESCE(SUM(b.nominal), 0) FROM Pembayaran b "
                    + "WHERE b.statusPembayaran = :status",
                    BigDecimal.class)
                    .setParameter("status", Pembayaran.DIKONFIRMASI)
                    .getSingleResult();
            return total == null ? BigDecimal.ZERO : total;
        } finally {
            em.close();
        }
    }

    public Pembayaran insert(Pembayaran pembayaran) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            if (pembayaran.getTanggalPembayaran() == null) {
                pembayaran.setTanggalPembayaran(LocalDateTime.now());
            }
            if (pembayaran.getStatusPembayaran() == null
                    || pembayaran.getStatusPembayaran().isBlank()) {
                pembayaran.setStatusPembayaran(Pembayaran.MENUNGGU_KONFIRMASI);
            }
            em.persist(pembayaran);
            transaction.commit();
            return pembayaran;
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
            Pembayaran pembayaran = em.find(Pembayaran.class, id);
            if (pembayaran == null) {
                throw new IllegalArgumentException("Pembayaran dengan id " + id + " tidak ditemukan.");
            }
            pembayaran.setStatusPembayaran(statusBaru);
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
