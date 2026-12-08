package br.com.senac.controller;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.senac.dto.res.CategoriaResponseDTO;
import br.com.senac.dto.req.CategoriaRequestDTO;
import br.com.senac.service.CategoriaService;

@RestController
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // Cadastre primeiro a categoria e use o ID da resposta no POST de produtos.
    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponseDTO cadastrar(@RequestBody CategoriaRequestDTO dados) {
        return CategoriaResponseDTO.deCategoria(categoriaService.cadastrar(dados.nome()));
    }

    // AULA 19 — EXERCÍCIO 1: descobrir os IDs existentes.
    @GetMapping("/categorias")
    public List<CategoriaResponseDTO> listar() {
        return categoriaService.listarTodas()
            .stream()
            .map(CategoriaResponseDTO::deCategoria)
            .toList();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> tratarDadosInvalidos(IllegalArgumentException erro) {
        return Map.of("erro", erro.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> tratarCategoriaDuplicada(IllegalStateException erro) {
        return Map.of("erro", erro.getMessage());
    }

    // Também protege a restrição UNIQUE se dois pedidos iguais ocorrerem juntos.
    @ExceptionHandler(org.hibernate.exception.ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> tratarConflitoNoBanco(
        org.hibernate.exception.ConstraintViolationException erro
    ) {
        return Map.of("erro", "Não foi possível cadastrar: o nome da categoria já existe.");
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> tratarCategoriaNaoEncontrada(
        NoSuchElementException erro
    ) {
        return Map.of("erro", erro.getMessage());
    }
}
