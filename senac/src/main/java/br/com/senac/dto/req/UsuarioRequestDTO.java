package br.com.senac.dto.req;

public record UsuarioRequestDTO(
    String nome,
    String email,
    String senha
) {
}
