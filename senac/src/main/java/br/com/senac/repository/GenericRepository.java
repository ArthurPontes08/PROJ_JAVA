package br.com.senac.repository;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public abstract class GenericRepository<EntityType, IdType> {
    private final EntityManagerFactory emf;
    private final Class<EntityType> entityClass;

    protected GenericRepository(Class<EntityType> entityClass) {
        this.entityClass = entityClass;
        this.emf = Persistence.createEntityManagerFactory("uc13");
    }

    public void fechar() {
        emf.close();
    }

    protected EntityManagerFactory getEntityManagerFactory() {
        return emf;
    }

    public void salvar(EntityType entity) {
        executarEmTransacao(em -> em.persist(entity));
    }

    public EntityType buscarPorId(IdType id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.find(entityClass, id);
        }
    }

    public List<EntityType> listarTodos() {
        try (EntityManager em = emf.createEntityManager()) {
            String jpql = "SELECT entity FROM "
                + entityClass.getSimpleName() + " entity";
            return em.createQuery(jpql, entityClass).getResultList();
        }
    }

    public void atualizar(EntityType entity) {
        executarEmTransacao(em -> em.merge(entity));
    }

    public void remover(IdType id) {
        executarEmTransacao(em -> {
            EntityType entity = em.find(entityClass, id);
            if (entity != null) {
                em.remove(entity);
            }
        });
    }

    private void executarEmTransacao(OperacaoEntityManager operacao) {
        try (EntityManager em = emf.createEntityManager()) {
            try {
                em.getTransaction().begin();
                operacao.executar(em);
                em.getTransaction().commit();
            } catch (RuntimeException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw e;
            }
        }
    }

    @FunctionalInterface
    private interface OperacaoEntityManager {
        void executar(EntityManager em);
    }
}
