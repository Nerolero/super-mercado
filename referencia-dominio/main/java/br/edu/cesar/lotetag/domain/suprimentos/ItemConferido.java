package br.edu.cesar.lotetag.domain.suprimentos;

import java.time.LocalDate;

import static br.edu.cesar.lotetag.domain.comum.Regras.*;

/** O que o gerente informou na conferência para um item da compra. O local é um texto do contexto Estoque. */
public record ItemConferido(String produtoId, int quantidadeRecebida, String numeroLote, LocalDate validade,
                            String local, EstadoItemConferido estado) {
    public ItemConferido {
        exigir(preenchido(produtoId), "Informe o produto");
        exigir(estado != null, "Informe o estado do item");
        exigir(quantidadeRecebida >= 0, "A quantidade recebida não pode ser negativa");
        if (estado.viraLote()) {
            exigir(quantidadeRecebida > 0, "Item aceito deve ter quantidade recebida maior que zero");
            exigir(preenchido(numeroLote), "Informe o número do lote");
            exigir(validade != null, "Informe a validade");
            exigir(preenchido(local), "Informe o local de entrada");
        }
    }
}
