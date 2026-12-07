package br.com.mariaclara.helpdesk.erro;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/** Formato padrão de erro devolvido pela API: uma mensagem e, se houver, os campos com problema. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResponse(String erro, Map<String, String> campos) {
}
