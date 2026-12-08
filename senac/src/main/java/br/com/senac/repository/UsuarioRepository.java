package br.com.senac.repository;

import br.com.senac.model.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.sqlite.SQLiteErrorCode;
import org.sqlite.SQLiteException;

public class UsuarioRepository {

    private final EntityManagerFactory emf =
        Persistence.createEntityManagerFactory("sqlite-pu");

    public void salvar(Usuario usuario) { // salva o usuário no banco de dados
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();
            em.persist(usuario);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            if (emailDuplicado(e)) {
                throw new IllegalStateException("Email já cadastrado.");
            }

            throw e;
        } finally {
            em.close();
        }
    }

    public Usuario buscarPorEmail(String email) { // busca o usuário pelo email, ignorando maiúsculas e minúsculas  
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("""
                SELECT u FROM Usuario u
                WHERE lower(u.email) = lower(:email)
                """, Usuario.class)
                .setParameter("email", email)
                .getResultList()
                .stream()
                .findFirst()
                .orElse(null);
        } finally {
            em.close();
        }
    }

    private boolean emailDuplicado(Throwable erro) {
        while (erro != null) {
            if (erro instanceof SQLiteException sqlite
                && sqlite.getResultCode()
                    == SQLiteErrorCode.SQLITE_CONSTRAINT_UNIQUE) {
                return true;
            }

            erro = erro.getCause();
        }

        return false;
    }

    public void fechar() {
        emf.close();
    }
}
