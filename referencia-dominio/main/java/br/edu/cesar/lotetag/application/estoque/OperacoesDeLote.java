package br.edu.cesar.lotetag.application.estoque;

import java.time.Clock;
import java.time.LocalDate;
import java.util.*;

import br.edu.cesar.lotetag.application.contratos.*;
import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;
import br.edu.cesar.lotetag.domain.estoque.*;

/**
 * Casos de uso sobre um lote existente: bloquear, colocar em recall, descartar, alterar locais
 * e consultar status. Depois de salvar, publica os eventos do lote para os observadores.
 */
public class OperacoesDeLote implements BloquearLote, ConsultarStatusDoLote, ConsultarLotesRecebidosDoProduto {
    private final LoteRepository lotes;
    private final PublicadorDeEventosDoLote publicador;
    private final Clock relogio;

    public OperacoesDeLote(LoteRepository lotes, PublicadorDeEventosDoLote publicador, Clock relogio) {
        this.lotes = lotes;
        this.publicador = publicador;
        this.relogio = relogio;
    }

    @Override
    public void bloquear(String loteId, String motivo) {
        Lote lote = buscar(loteId);
        lote.bloquear(motivo, hoje());
        salvarEPublicar(lote);
    }

    @Override
    public void colocarEmRecall(String loteId) {
        Lote lote = buscar(loteId);
        lote.colocarEmRecall(hoje());
        salvarEPublicar(lote);
    }

    public void descartar(String loteId, int quantidade, String motivo) {
        Lote lote = buscar(loteId);
        lote.descartar(quantidade, MotivoDescarte.deDescricao(motivo), hoje());
        salvarEPublicar(lote);
    }

    public void alterarLocais(String loteId, Map<Local, Integer> locais) {
        Lote lote = buscar(loteId);
        lote.alterarLocais(locais);
        lotes.salvar(lote);
    }

    @Override
    public StatusLote status(String loteId) {
        return buscar(loteId).status(hoje());
    }

    @Override
    public boolean impedido(String loteId) {
        return buscar(loteId).impedido(hoje());
    }

    public long diasRestantes(String loteId) {
        return buscar(loteId).diasRestantes(hoje());
    }

    @Override
    public List<LoteRecebido> consultar(String produtoId) {
        LocalDate hoje = hoje();
        return lotes.buscarPorProduto(new ProdutoId(produtoId)).stream()
                .sorted(Comparator.comparing(Lote::getDataEntrega).reversed())
                .map(l -> {
                    Map<String, Integer> locais = new LinkedHashMap<>();
                    l.getLocais().forEach((local, q) -> locais.put(local.getDescricao(), q));
                    return new LoteRecebido(l.getId().valor(), l.getNumero(), l.getCompraId(), l.getDataEntrega(),
                            l.getValidade(), l.getQuantidade(), l.status(hoje), locais);
                }).toList();
    }

    private void salvarEPublicar(Lote lote) {
        lotes.salvar(lote);
        publicador.publicar(lote);
    }

    private Lote buscar(String loteId) {
        return lotes.buscarPorId(new LoteId(loteId)).orElseThrow(() -> new RegraDeNegocioException("Lote não encontrado"));
    }

    private LocalDate hoje() {
        return LocalDate.now(relogio);
    }
}
