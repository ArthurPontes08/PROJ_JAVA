package br.com.senac.main;

import br.com.senac.model.Categoria;
import br.com.senac.model.Produto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class Main {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("uc13");
        EntityManager em = emf.createEntityManager();




        try {
          
            Produto produtoTeste = new Produto();
            produtoTeste.setNome("Mouse");
            produtoTeste.setPreco(150);
            produtoTeste.setEstoque(20);

            System.out.println(em.contains(produtoTeste));

            em.getTransaction().begin();
            em.persist(produtoTeste);

            System.out.println(em.contains(produtoTeste));

            em.getTransaction().commit();
            em.clear();

            System.out.println(em.contains(produtoTeste));

            em.getTransaction().begin();

            //Categoria categoria = new Categoria();
            //categoria.setNome("Periféricos");
            //em.persist(categoria); 

            String[] nomes = {"arthur_pontes", "Gabinete", "Mouse", "Monitor"};
            double[] precos = {200, 350, 150, 550};
            int[] estoques = {100, 10, 20, 30};

            Produto ultimoProdutoCriado = null;

            for (int i = 0; i < nomes.length; i++) {   
                Produto p = new Produto();
                p.setNome(nomes[i]);
                p.setPreco(precos[i]);
                p.setEstoque(estoques[i]);

                em.persist(p); 
                ultimoProdutoCriado = p; 
            }

            em.getTransaction().commit();
            em.clear();
            System.out.println("Salvo no SQLite com sucesso!");

            //public static void ajustarEstoque (EntityManager em, Long idProduto, int quantidade) {
                //Produto produto = em.find(Produto.classm idProduto);



            //}




            //if (ultimoProdutoCriado != null) {
                //Produto encontrado = em.find(Produto.class, ultimoProdutoCriado.getId());

                //if (encontrado != null) {
                    //System.out.println(
                        //"Produto Encontrado: " + encontrado.getNome() + " | R$ " + encontrado.getPreco()
                    //);
                //}
            //}

            //Produto produtoDestacado = em.find(Produto.class, ultimoProdutoCriado.getId());
            
            //em.clear();

            //produtoDestacado.setPreco(203);

            //em.getTransaction().begin();
           // Produto produtoGerenciado = em.merge(produtoDestacado);
            //em.getTransaction().commit();

            //System.out.println(em.contains(produtoDestacado)); 
            //System.out.println(em.contains(produtoGerenciado)); 

    } catch (Exception e) {
            if (em.getTransaction().isActive()) {
          em.getTransaction().rollback();
            }
           e.printStackTrace();
        } finally {
          em.close();
           emf.close();
        }
    
}
}
