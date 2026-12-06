package br.edu.cesar.lotetag.domain.estoque;

/** Padrão Observer: quem quer reagir à mudança de status de um lote implementa esta interface. */
public interface ObservadorDeLote {
    void statusAlterado(StatusDoLoteAlterado evento);
}
