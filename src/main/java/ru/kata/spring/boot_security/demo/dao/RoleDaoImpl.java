package ru.kata.spring.boot_security.demo.dao;

import org.springframework.stereotype.Repository;
import ru.kata.spring.boot_security.demo.model.Role;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.PersistenceException;
import javax.persistence.TypedQuery;
import java.util.List;

@Repository
public class RoleDaoImpl implements RoleDao {

    private final EntityManagerFactory emf;

    public RoleDaoImpl(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public List<Role> getAllRoles() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("select r from Role r", Role.class).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Role getRoleByName(String roleName) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Role> query = em.createQuery(
                    "select r from Role r where r.name = :roleName", Role.class);
            query.setParameter("roleName", roleName);
            return query.getResultList().stream().findFirst().orElse(null);
        } finally {
            em.close();
        }
    }

    @Override
    public Role getRoleById(long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(Role.class, id);
        } finally {
            em.close();
        }
    }

    @Override
    public Role saveRole(Role role) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();

            Role savedRole;
            if (role.getId() == null) {
                em.persist(role);
                savedRole = role;
            } else {
                savedRole = em.merge(role);
            }

            transaction.commit();
            return savedRole;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new PersistenceException("Error saving role", e);
        } finally {
            em.close();
        }
    }
} // ← Закрывающая фигурная скобка класса была добавлена