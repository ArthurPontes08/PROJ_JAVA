package br.com.senac.repository;

import br.com.senac.model.Pedido;

public class PedidoRepository extends GenericRepository<Pedido, Integer> {

    public PedidoRepository() {
        super(Pedido.class);
    }
}