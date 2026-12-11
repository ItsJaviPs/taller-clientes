package cesur.dam.g1.repositories;

import cesur.dam.g1.models.Cita;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class CitaRepository implements Repository<Cita, Integer> {

    private final SessionFactory sessionFactory;

    public CitaRepository(SessionFactory sf) {
        this.sessionFactory = sf;
    }

    @Override
    public Optional<Cita> findById(Integer id) {
        return Optional.ofNullable(
                this.sessionFactory.getCurrentSession().find(Cita.class, id)
        );
    }

    @Override
    public Cita save(Cita entity) {
        if (entity.getId() == null) {
            this.sessionFactory.getCurrentSession().persist(entity);
            return entity;
        }
        return this.sessionFactory.getCurrentSession().merge(entity);
    }

    public List<Cita> findByImporteMayorQue(BigDecimal importe) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Cita c WHERE c.importe > :importe ORDER BY c.importe DESC", Cita.class)
                .setParameter("importe", importe)
                .getResultList();
    }
}