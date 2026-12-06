package br.edu.cesar.lotetag.domain.suprimentos;

import java.time.LocalDate;
import java.util.*;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

/**
 * Padrão Template Method. O método {@link #conferir} fixa os passos da conferência:
 * validar, conferir cada item, registrar a falta e concluir. As subclasses decidem
 * como a quantidade recebida é aceita ({@link #conferirQuantidade}).
 */
public abstract class ConferenciaDeRecebimento {

    public final ResultadoConferencia conferir(Compra compra, List<ItemConferido> conferidos, LocalDate dataEntrega) {
        validar(compra, conferidos);
        Map<String, ItemConferido> porProduto = new HashMap<>();
        conferidos.forEach(c -> porProduto.put(c.produtoId(), c));

        List<ResultadoConferencia.LoteAReceber> lotes = new ArrayList<>();
        List<ResultadoConferencia.ItemADevolver> devolver = new ArrayList<>();
        Map<String, Integer> recebidas = new HashMap<>();
        int falta = 0;
        for (ItemCompra previsto : compra.getItens()) {
            ItemConferido conferido = porProduto.get(previsto.produtoId());
            if (conferido.estado().viraLote()) {
                falta += conferirQuantidade(previsto, conferido);
                recebidas.put(previsto.produtoId(), conferido.quantidadeRecebida());
                lotes.add(new ResultadoConferencia.LoteAReceber(previsto.produtoId(), conferido.numeroLote(),
                        conferido.validade(), conferido.quantidadeRecebida(), conferido.local()));
            } else {
                devolver.add(new ResultadoConferencia.ItemADevolver(previsto.produtoId(),
                        previsto.quantidadePrevista(), conferido.estado()));
            }
        }
        concluir(compra, recebidas, falta);
        return new ResultadoConferencia(compra.getId(), dataEntrega, lotes, devolver, falta);
    }

    /** Passo 1: a compra precisa estar pendente e todo item previsto precisa ter sido conferido. */
    protected void validar(Compra compra, List<ItemConferido> conferidos) {
        exigir(compra.getSituacao() == SituacaoCompra.PENDENTE, "Só compra pendente pode ser conferida");
        exigir(conferidos != null, "Confira todos os itens da compra");
        for (ItemConferido c : conferidos) {
            exigir(compra.item(c.produtoId()).isPresent(), "Item conferido não pertence à compra");
        }
        for (ItemCompra previsto : compra.getItens()) {
            exigir(conferidos.stream().anyMatch(c -> c.produtoId().equals(previsto.produtoId())),
                    "Confira todos os itens da compra");
        }
    }

    /** Passo 2 (varia): aceita a quantidade do item e devolve quantas unidades faltaram. */
    protected abstract int conferirQuantidade(ItemCompra previsto, ItemConferido conferido);

    /** Passo 3: a compra passa a Recebida e guarda as quantidades aceitas e a falta. */
    protected void concluir(Compra compra, Map<String, Integer> recebidas, int falta) {
        compra.marcarComoRecebida(recebidas, falta);
    }
}
