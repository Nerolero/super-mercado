package br.edu.cesar.lotetag.infrastructure.memoria;

import java.util.function.Supplier;

import br.edu.cesar.lotetag.application.comum.Transacao;

/** Sem banco não há transação: apenas executa. */
public class TransacaoDireta implements Transacao {
    @Override
    public <T> T executar(Supplier<T> trabalho) {
        return trabalho.get();
    }
}
