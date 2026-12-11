package cesur.dam.g1.services;

import cesur.dam.g1.models.Cita;
import cesur.dam.g1.models.Cliente;
import cesur.dam.g1.repositories.CitaRepository;
import cesur.dam.g1.repositories.ClienteRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import java.math.BigDecimal;
import java.util.List;

import java.util.Comparator;
import java.util.Optional;

public class HibernateService {

    private final SessionFactory sf;
    private final ClienteRepository clienteRepo;
    private final CitaRepository citaRepo;

    public HibernateService(SessionFactory sf, ClienteRepository clienteRepository, CitaRepository citaRepository) {
        this.sf = sf;
        this.clienteRepo = clienteRepository;
        this.citaRepo = citaRepository;
    }

    public Cliente guardarClienteConCitas(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo");
        }
        cliente.getCitas().stream()
                .map(Cita::getFecha)
                .max(Comparator.naturalOrder())
                .ifPresent(cliente::setUltimaCita);

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Cliente guardado = clienteRepo.save(cliente);
            tx.commit();
            return guardado;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public Optional<Cliente> buscarFichaCompleta(Integer idCliente) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Optional<Cliente> cliente = clienteRepo.findByIdConCitas(idCliente);
            tx.commit();
            return cliente;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public boolean moverCita(Integer idCita, Integer idClienteDestino) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Optional<Cita> cita = citaRepo.findById(idCita);
            Optional<Cliente> destino = clienteRepo.findById(idClienteDestino);
            if (cita.isEmpty() || destino.isEmpty()) {
                tx.rollback();
                return false;
            }
            cita.get().getCliente().removeCita(cita.get());
            destino.get().addCita(cita.get());
            tx.commit();
            return true;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public List<Cita> citasCaras(BigDecimal importeMinimo) {
        if (importeMinimo == null) {
            throw new IllegalArgumentException("El importe mínimo no puede ser nulo");
        }
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Cita> citas = citaRepo.findByImporteMayorQue(importeMinimo);
            tx.commit();
            return citas;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }
}