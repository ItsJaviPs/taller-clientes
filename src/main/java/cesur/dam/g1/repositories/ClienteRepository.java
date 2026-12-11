package cesur.dam.g1.repositories;

import cesur.dam.g1.models.Cliente;
import org.hibernate.SessionFactory;

import java.util.Optional;

public class ClienteRepository implements Repository<Cliente, Integer> {

    private final SessionFactory sessionFactory;

    public ClienteRepository(SessionFactory sf) {
        this.sessionFactory = sf;
    }

    @Override
    public Optional<Cliente> findById(Integer id) {
        return Optional.ofNullable(
                this.sessionFactory.getCurrentSession().find(Cliente.class, id)
        );
    }

    @Override
    public Cliente save(Cliente entity) {
        if (entity.getId() == null) {
            this.sessionFactory.getCurrentSession().persist(entity);
            return entity;
        }
        return this.sessionFactory.getCurrentSession().merge(entity);
    }

    public Optional<Cliente> findByIdConCitas(Integer id) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Cliente c LEFT JOIN FETCH c.citas WHERE c.id = :id", Cliente.class)
                .setParameter("id", id)
                .uniqueResultOptional();
    }
}