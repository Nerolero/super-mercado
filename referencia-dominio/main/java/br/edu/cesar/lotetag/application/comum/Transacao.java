package br.edu.cesar.lotetag.application.comum;

import java.util.function.Supplier;

/** Porta de transação: o caso de uso não conhece Spring; a infraestrutura decide como abrir a transação. */
public interface Transacao {
    <T> T executar(Supplier<T> trabalho);
}
