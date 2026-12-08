package br.com.senac.dto.res;

import br.com.senac.model.Categoria;

public record CategoriaResponseDTO(Long id, String nome) {
    public static CategoriaResponseDTO deCategoria(Categoria categoria) {
        return new CategoriaResponseDTO(categoria.getId(), categoria.getNome());
    }
}
