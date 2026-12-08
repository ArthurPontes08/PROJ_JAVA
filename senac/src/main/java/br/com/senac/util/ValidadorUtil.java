package br.com.senac.util;

import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

public class ValidadorUtil {

    private static final Validator validator = Validation
        .buildDefaultValidatorFactory()
        .getValidator();

    public static <T> void validar(T objeto) {
        if (objeto == null) {
            throw new IllegalArgumentException(
                "O objeto para validação não pode ser nulo."
            );
        }

        Set<ConstraintViolation<T>> erros = validator.validate(objeto);

        if (!erros.isEmpty()) {
            String mensagem = erros.stream()
                .map(ConstraintViolation::getMessage)
                .sorted()
                .collect(Collectors.joining("\n"));

            throw new IllegalArgumentException(mensagem);
        }
    }
}