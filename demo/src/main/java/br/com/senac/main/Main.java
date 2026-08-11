package br.com.senac.main;

import br.com.senac.model.Produto; 
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class Main {

    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("uc13");
        EntityManager em = emf.createEntityManager();

        try {
         
            Produto produto = new Produto();
            produto.setNome("Teclado");
            produto.setPreco(100.0);
            produto.setEstoque(10);

            gerenciarProduto(em, produto.getId(), "Teclado mecanico" );
            em.clear();

          
            cadastrarProduto(em, produto);
            em.clear();
            
      
            Produto buscado = buscarProduto(em, produto.getId()); 
            System.out.println("Buscado: " + buscado.getNome());

        } finally {
            em.close();
            emf.close();
        }
    }

    public static void cadastrarProduto(EntityManager em, Produto produto) {
        em.getTransaction().begin();
        em.persist(produto);
        em.getTransaction().commit();
    }

    public static Produto buscarProduto(EntityManager em, long id) {
        return em.find(Produto.class, id); 
    }

    public static void gerenciarProduto(EntityManager em, long id, String nome) {
        Produto produto = buscarProduto(em, id);

        em.getTransaction().begin();
        produto.setNome(nome);
        em.getTransaction().commit();
    }

    public static void deletarProduto(EntityManager em, long id) {
        Produto produto = em.find(Produto.class, id);

        try {
            if (produto != null) {
            em.getTransaction().begin();
            em.persist(produto);
            em.getTransaction().commit();
        } else {
            System.out.println("Erro: Não foi possível deletar. Produto com ID " + id + " não existe!");
        }
            
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
        System.out.println("Erro ao deletar produto. Operação cancelada via Rollback! Motivo: " );
        }

  
        }
    }

