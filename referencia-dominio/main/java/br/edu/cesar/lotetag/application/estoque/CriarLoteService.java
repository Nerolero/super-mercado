package br.edu.cesar.lotetag.application.estoque;

import java.util.UUID;

import br.edu.cesar.lotetag.application.contratos.CriarLote;
import br.edu.cesar.lotetag.domain.estoque.*;

import static br.edu.cesar.lotetag.domain.comum.Regras.exigir;

/** Implementação do contrato CriarLote, chamado pela conferência de recebimento. */
public class CriarLoteService implements CriarLote {
    private final LoteRepository lotes;
    private final ProdutoRepository produtos;

    public CriarLoteService(LoteRepository lotes, ProdutoRepository produtos) {
        this.lotes = lotes;
        this.produtos = produtos;
    }

    @Override
    public LoteId criar(NovoLote novo) {
        exigir(novo.produtoId() != null && produtos.buscarPorId(new ProdutoId(novo.produtoId())).isPresent(),
                "Produto não encontrado");
        Local local = novo.local() == null ? null : Local.deDescricao(novo.local());
        Lote lote = Lote.receber(new LoteId(UUID.randomUUID().toString()), novo.numero(),
                new ProdutoId(novo.produtoId()), novo.compraId(), novo.dataEntrega(), novo.validade(),
                novo.quantidade(), local);
        return lotes.salvar(lote).getId();
    }
}
