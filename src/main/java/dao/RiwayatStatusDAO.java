package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceUnit;
import java.util.List;
import model.RiwayatStatus;
import org.springframework.stereotype.Repository;

@Repository
public class RiwayatStatusDAO {

    @PersistenceUnit
    private EntityManagerFactory entityManagerFactory;

    public void setEntityManagerFactory(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    public List<RiwayatStatus> findByPesanan(int idPesanan) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT r FROM RiwayatStatus r WHERE r.idPesanan = :idPesanan "
                    + "ORDER BY r.waktuPerubahan ASC, r.id ASC",
                    RiwayatStatus.class)
                    .setParameter("idPesanan", idPesanan)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
