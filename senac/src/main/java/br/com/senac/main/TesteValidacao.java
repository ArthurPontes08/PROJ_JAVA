package br.com.senac.main;

import br.com.senac.model.Produto;
import br.com.senac.util.ValidadorUtil;

public class TesteValidacao {

    public static void main(String[] args) {
        Produto produtoInvalido = new Produto(
            "   ",
            "Teclado mecânico",
            -20.0,
            -2
        );

        try {
            ValidadorUtil.validar(produtoInvalido);
            System.out.println("Produto válido! Pode continuar.");
        } catch (IllegalArgumentException e) {
            System.out.println("Não foi possível validar o produto:");
            System.out.println(e.getMessage());
        }

        System.out.println();

        Produto produtoValido = new Produto(
            "Teclado",
            "Teclado mecânico",
            199.90,
            10
        );

        try {
            ValidadorUtil.validar(produtoValido);
            System.out.println("Produto válido! Pode continuar.");
        } catch (IllegalArgumentException e) {
            System.out.println("Não foi possível validar o produto:");
            System.out.println(e.getMessage());
        }
    }
}