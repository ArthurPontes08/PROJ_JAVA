package br.com.senac.service;

import java.util.List;
import java.util.NoSuchElementException;

import br.com.senac.model.Categoria;
import br.com.senac.repository.CategoriaRepository;

public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    public List<Categoria> listarTodas() {
        return repository.listarTodas();
    }

    public Categoria cadastrar(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da categoria é obrigatório.");
        }

        String nomeNormalizado = nome.strip();
        if (nomeNormalizado.length() > 100) {
            throw new IllegalArgumentException(
                "O nome da categoria deve ter no máximo 100 caracteres."
            );
        }
        if (repository.existePorNome(nomeNormalizado)) {
            throw new IllegalStateException("Já existe uma categoria com esse nome.");
        }

        Categoria categoria = new Categoria(nomeNormalizado);
        repository.salvar(categoria);
        return categoria;
    }

    public Categoria buscarPorId(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("Informe o ID da categoria.");
        }

        Categoria categoria = repository.buscarPorId(id);
        if (categoria == null) {
            throw new NoSuchElementException("Categoria não encontrada");
        }
        return categoria;
    }
}
