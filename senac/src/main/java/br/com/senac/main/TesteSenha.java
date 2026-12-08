package br.com.senac.main;

import br.com.senac.config.ConfiguracaoSenha;
import org.springframework.security.crypto.password.PasswordEncoder;

public class TesteSenha {
    public static void main(String[] args) {
        PasswordEncoder encoder = new ConfiguracaoSenha().passwordEncoder();
        String senha = "Frase ficticia de teste 2026!";
        String primeiro = encoder.encode(senha);
        String segundo = encoder.encode(senha);
        System.out.println(encoder.matches(senha, primeiro)); // true
        System.out.println(encoder.matches("Outra frase!", primeiro)); // false
        System.out.println(primeiro.equals(segundo)); // false
        System.out.println(encoder.matches(senha, segundo)); // true
    }
}
