package br.edu.cesar.lotetag.domain.comum;

/** Única exceção de domínio: toda regra de negócio violada lança esta exceção, com mensagem em português. */
public class RegraDeNegocioException extends RuntimeException {
    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
