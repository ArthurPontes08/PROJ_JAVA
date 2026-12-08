package br.com.senac.controller;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import br.com.senac.dto.req.PrecoRequestDTo;
import br.com.senac.dto.req.ProdutoCadastroRequestDTO;
import br.com.senac.dto.req.CategoriaVinculoRequestDTO;
import br.com.senac.dto.res.ProdutoResponseDTO;
import br.com.senac.model.Produto;
import br.com.senac.service.ProdutoService;
import br.com.senac.service.ProdutoCategoriaService;

@RestController
public class ProdutoController {

    private final ProdutoService service;
    private final ProdutoCategoriaService produtoCategoriaService;

    public ProdutoController(
        ProdutoService service,
        ProdutoCategoriaService produtoCategoriaService
    ) {
        this.service = service;
        this.produtoCategoriaService = produtoCategoriaService;
    }

    // EXERCÍCIO 1: crie o método inicio(), que atende GET / e retorna uma String.
    @GetMapping("/")
    public String inicio() {
        return "Bem-vindo ao sistema de produtos!";
    }

    // EXERCÍCIO 2: crie exemplo(), que atende GET /produto-exemplo.
    @GetMapping("/produto-exemplo")
    public ProdutoResponseDTO exemplo() { 
        var produto = service.criarProdutoExemplo();
        return ProdutoResponseDTO.deProduto(produto);
    }

    // EXERCÍCIO 3: crie listar(), que atende GET /produtos.
    @GetMapping({"/lista-produtos", "/produtos"})
    public List<ProdutoResponseDTO> listar() {
        return service.listarPaginado(0, 25)
            .stream()
            .map(ProdutoResponseDTO::deProduto)
            .toList();
    }

    // CADASTRO COM CATEGORIA OPCIONAL
   @PostMapping("/produtos")
@ResponseStatus(HttpStatus.CREATED)
public ProdutoResponseDTO cadastrar(
    @RequestBody ProdutoCadastroRequestDTO dados
) {
    Produto salvo = produtoCategoriaService.cadastrar(
        dados.paraProduto(), dados.categoriaId()
    );
    return ProdutoResponseDTO.deProduto(salvo);
}

    // ATUALIZAR OU REMOVER CATEGORIA VIA PATCH
    @PatchMapping("/produtos/{id}/categoria")
public ProdutoResponseDTO atualizarCategoria(
    @PathVariable("id") Integer id,
    @RequestBody CategoriaVinculoRequestDTO dados
) {
    Produto salvo = produtoCategoriaService.atualizarCategoria(
        id, dados.categoriaId()
    );
    return ProdutoResponseDTO.deProduto(salvo);
}

    // EXERCÍCIO 4: crie listarPaginado(), que atende GET /produtos/paginados.
    @GetMapping("/produtos/paginados")
    public List<ProdutoResponseDTO> listarPaginado(
            @RequestParam(name = "pagina", defaultValue = "0") int pagina,
            @RequestParam(name = "tamanho", defaultValue = "25") int tamanho) {
        return service.listarPaginado(pagina, tamanho)
            .stream()
            .map(ProdutoResponseDTO::deProduto)
            .toList();
    }

    @GetMapping("/produtos/{id}")
    public ProdutoResponseDTO buscarPorId(@PathVariable("id") Integer id){
        try{
            Produto produto = service.buscarporId(id);
            return ProdutoResponseDTO.deProduto(produto);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PutMapping ("/produtos/{id}")
    public ProdutoResponseDTO atualizar(@PathVariable("id") Integer id, @RequestBody ProdutoResponseDTO dados) {
        try {
            Produto produto = service.buscarporId(id);
            produto.setNome(dados.nome());
            produto.setPreco(dados.preco());
            produto.setDescricao(dados.descricao());
            produto.setEstoque(dados.quantidadeEstoque());
            service.atualizar(produto);
            
            return ProdutoResponseDTO.deProduto(produto);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @DeleteMapping ("/produtos/{id}")
    public void remover(@PathVariable("id") Integer id) {
        try {
            service.remover(id);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PatchMapping ("/produtos/{id}/preco")
    public ProdutoResponseDTO atualizarPreco(@PathVariable("id") Integer id, @RequestBody PrecoRequestDTo precoDados) {
        try {
            Produto produto = service.atualizarPreco(id, precoDados.preco());
            return ProdutoResponseDTO.deProduto(produto);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    // Tratamento de erros de parâmetros inválidos
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> tratarParametroInvalido(IllegalArgumentException erro) {
        return Map.of("erro", erro.getMessage());
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> tratarRecursoNaoEncontrado(NoSuchElementException erro) {
        return Map.of("erro", erro.getMessage());
    }
}