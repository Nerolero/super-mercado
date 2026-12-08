package br.edu.cesar.supermercado.apresentacao;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Devolve a mensagem da regra de domínio violada como HTTP 400 + { "mensagem": "..." }. */
@RestControllerAdvice
public class TratadorDeExcecoes {

	public record Erro(String mensagem) {
	}

	@ExceptionHandler({ IllegalArgumentException.class, IllegalStateException.class, NullPointerException.class })
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Erro tratar(RuntimeException excecao) {
		return new Erro(excecao.getMessage());
	}
}
