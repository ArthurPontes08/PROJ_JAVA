package br.com.senac.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.senac.dto.req.UsuarioRequestDTO;
import br.com.senac.dto.res.UsuarioResponseDTO;
import br.com.senac.service.UsuarioService;

@RestController // controlador responsável por gerenciar as requisições relacionadas aos usuários
public class UsuarioController { 

    private final UsuarioService usuarioService; 

    public UsuarioController(UsuarioService usuarioService) { 
        this.usuarioService = usuarioService;
    }

    @PostMapping("/usuarios") 
    @ResponseStatus(HttpStatus.CREATED) 
    public UsuarioResponseDTO cadastrar( 
        @RequestBody UsuarioRequestDTO dados 
    ) {
        return UsuarioResponseDTO.deUsuario( 
            usuarioService.cadastrar(dados)
        );
    }

    @ExceptionHandler(IllegalArgumentException.class) 
    @ResponseStatus(HttpStatus.BAD_REQUEST) 
    public Map<String, String> tratarDadosInvalidos( 
        IllegalArgumentException erro
    ) {
        return Map.of("erro", erro.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> tratarEmailDuplicado(
        IllegalStateException erro
    ) {
        return Map.of("erro", erro.getMessage()); 
    }
}
