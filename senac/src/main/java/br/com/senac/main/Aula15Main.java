package br.com.senac.main;

import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.senac.dto.req.ProdutoRequestDTO;
import br.com.senac.dto.res.ProdutoResponseDTO;
import br.com.senac.model.Produto;
import br.com.senac.repository.ProdutoRepository;
import br.com.senac.service.ProdutoService;
import br.com.senac.util.ValidadorUtil;



public class Aula15Main {

    public static void main(String[] args) throws Exception {
        
        ProdutoRepository repository = new ProdutoRepository();
        ProdutoService service = new ProdutoService(repository);

        try {
            exercicio3(service);
        } finally {
            repository.fechar();
        }

        
    }

    public static void exercicio1() throws JsonProcessingException {
        Produto produto = new Produto(
            "Teclado", "Teclado mecânico", 199.90, 10
        );

        ProdutoResponseDTO dados = ProdutoResponseDTO.deProduto(produto);
        ObjectMapper mapper = new ObjectMapper();

        String json = mapper.writerWithDefaultPrettyPrinter()
            .writeValueAsString(dados);

        System.out.println("Impressão normal do objeto:");
        System.out.println(produto);
        System.out.println("Representação em JSON:");
        System.out.println(json);
    }

    public static void exercicio2() throws JsonProcessingException {
    String json = """
        {
            "nome": "Teclado",
            "descricao": "Teclado mecânico",
            "preco": 199.90,
            "quantidadeEstoque": 10
        }
        """;

    ObjectMapper mapper = new ObjectMapper();
    ProdutoRequestDTO dados = mapper.readValue(json, ProdutoRequestDTO.class);
    Produto produto = dados.paraProduto();

    try {
        ValidadorUtil.validar(produto);
        System.out.println("Produto válido: " + produto.getNome());
    } catch (IllegalArgumentException e) {
        System.out.println("Dados inválidos:");
        System.out.println(e.getMessage());
    }
    }

    public static void exercicio3(ProdutoService service)
    throws JsonProcessingException {

    List<ProdutoResponseDTO> resposta = service.listarPaginado(1, 5)
        .stream()
        .map(ProdutoResponseDTO::deProduto)
        .toList();

    ObjectMapper mapper = new ObjectMapper();
    String json = mapper.writerWithDefaultPrettyPrinter()
        .writeValueAsString(resposta);

    System.out.println(json);
    }


}
