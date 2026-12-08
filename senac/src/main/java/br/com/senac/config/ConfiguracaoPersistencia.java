package br.com.senac.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.senac.repository.CategoriaRepository;
import br.com.senac.repository.ProdutoRepository;
import br.com.senac.repository.UsuarioRepository;
import br.com.senac.service.CategoriaService;
import br.com.senac.service.ProdutoCategoriaService;
import br.com.senac.service.ProdutoService;
import br.com.senac.service.UsuarioService;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class ConfiguracaoPersistencia {

    @Bean
    public CategoriaRepository categoriaRepository() {
        return new CategoriaRepository();
    }

    @Bean
    public CategoriaService categoriaService(CategoriaRepository categoriaRepository) {
        return new CategoriaService(categoriaRepository);
    }

    @Bean
    public ProdutoRepository produtoRepository() {
        return new ProdutoRepository();
    }

    @Bean
    public ProdutoService produtoService(ProdutoRepository produtoRepository) {
        return new ProdutoService(produtoRepository);
    }

    @Bean
    public ProdutoCategoriaService produtoCategoriaService(
        ProdutoRepository produtoRepository,
        CategoriaService categoriaService
    ) {
        return new ProdutoCategoriaService(produtoRepository, categoriaService);
    }

    @Bean(destroyMethod = "fechar")
    public UsuarioRepository usuarioRepository() {
        return new UsuarioRepository();
    }

    @Bean
    public UsuarioService usuarioService(
        UsuarioRepository repository,
        PasswordEncoder encoder
    ) {
        return new UsuarioService(repository, encoder);
    }
}