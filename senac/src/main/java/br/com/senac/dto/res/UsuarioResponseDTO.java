package br.com.senac.dto.res;

import br.com.senac.model.Usuario;

public record UsuarioResponseDTO(
    Integer id,
    String nome,
    String email
) {
    public static UsuarioResponseDTO deUsuario(Usuario usuario) {
        return new UsuarioResponseDTO(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail()
        );
    }
}
