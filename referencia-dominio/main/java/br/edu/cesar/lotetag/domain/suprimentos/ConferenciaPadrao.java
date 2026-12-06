package br.edu.cesar.lotetag.domain.suprimentos;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

/** Regra da loja: OK exige a quantidade prevista; Divergência é quando chegou menos que o previsto. */
public class ConferenciaPadrao extends ConferenciaDeRecebimento {

    @Override
    protected int conferirQuantidade(ItemCompra previsto, ItemConferido conferido) {
        int prevista = previsto.quantidadePrevista();
        int recebida = conferido.quantidadeRecebida();
        exigir(recebida <= prevista, "A quantidade recebida não pode passar da prevista");
        if (conferido.estado() == EstadoItemConferido.OK) {
            exigir(recebida == prevista, "Item OK deve ter a quantidade prevista; use Divergência");
            return 0;
        }
        exigir(recebida < prevista, "Divergência é quando chega menos que o previsto");
        return prevista - recebida;
    }
}
