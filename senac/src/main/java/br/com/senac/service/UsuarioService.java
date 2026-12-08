package br.com.senac.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.senac.dto.req.UsuarioRequestDTO;
import br.com.senac.model.Usuario;
import br.com.senac.repository.UsuarioRepository;
import br.com.senac.util.ValidadorUtil;

public class UsuarioService { // serviço responsável por gerenciar os usuários

    private final UsuarioRepository repository; // repositório para acessar os dados dos usuários no banco de dados
    private final PasswordEncoder encoder; // codificador de senhas para armazenar as senhas de forma segura

    public UsuarioService( // construtor que recebe o repositório e o codificador de senhas como parâmetros
        UsuarioRepository repository,
        PasswordEncoder encoder
    ) {
        this.repository = repository;
        this.encoder = encoder;
    }

    public Usuario cadastrar(UsuarioRequestDTO dados) { // método para cadastrar um novo usuário, recebendo os dados do usuário como parâmetro
        if (dados == null) { // verifica se os dados do usuário são nulos
            throw new IllegalArgumentException("Informe os dados do usuário."); 
        }

        String nome = dados.nome() == null ? null : dados.nome().trim(); 
        String email = dados.email() == null 
            ? null
            : dados.email().trim().toLowerCase(Locale.ROOT);

        validarSenha(dados.senha());

        if (repository.buscarPorEmail(email) != null) {
            throw new IllegalStateException("Email já cadastrado.");
        }

        String senhaHash = encoder.encode(dados.senha());
        Usuario usuario = new Usuario(nome, email, senhaHash);
        ValidadorUtil.validar(usuario);

        repository.salvar(usuario);
        return usuario;
    }

    private void validarSenha(String senha) {
        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("A senha é obrigatória.");
        }

        if (senha.length() < 8) {
            throw new IllegalArgumentException(
                "A senha deve ter pelo menos 8 caracteres."
            );
        }

        int tamanhoEmBytes = senha.getBytes(StandardCharsets.UTF_8).length;
        if (tamanhoEmBytes > 72) {
            throw new IllegalArgumentException(
                "A senha não pode ultrapassar 72 bytes UTF-8."
            );
        }
    }
}
