package br.com.senac.repository;

import java.util.List;

import br.com.senac.model.ItemPedido;
import jakarta.persistence.EntityManager;

public class ItemPedidoRepository extends GenericRepository<ItemPedido, Integer> {

    public ItemPedidoRepository() {
        super(ItemPedido.class);
    }

    public List<ItemPedido> buscarPorPedido(Integer pedidoId) {
        try (EntityManager em = getEntityManagerFactory().createEntityManager()) {
            return em.createQuery("""
                SELECT i FROM ItemPedido i
                WHERE i.pedido.id = :pedidoId
                ORDER BY i.produto.nome
                """, ItemPedido.class)
                .setParameter("pedidoId", pedidoId)
                .getResultList();
        }
    }
}