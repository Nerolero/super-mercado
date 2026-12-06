package br.edu.cesar.lotetag.application.suprimentos;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.edu.cesar.lotetag.application.comum.Transacao;
import br.edu.cesar.lotetag.application.contratos.CriarLote;
import br.edu.cesar.lotetag.application.contratos.RegistrarDevolucao;
import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;
import br.edu.cesar.lotetag.domain.estoque.LoteId;
import br.edu.cesar.lotetag.domain.qualidade.DevolucaoId;
import br.edu.cesar.lotetag.domain.qualidade.MotivoDevolucao;
import br.edu.cesar.lotetag.domain.suprimentos.*;

/**
 * Caso de uso da fatia vertical: conclui a conferência (Template Method no domínio), cria os lotes
 * pelo contrato CriarLote e registra as devoluções pelo contrato RegistrarDevolucao, numa só transação.
 */
public class ConcluirConferencia {
    private final CompraRepository compras;
    private final ConferenciaDeRecebimento conferencia;
    private final CriarLote criarLote;
    private final RegistrarDevolucao registrarDevolucao;
    private final Transacao transacao;
    private final Clock relogio;

    public ConcluirConferencia(CompraRepository compras, ConferenciaDeRecebimento conferencia, CriarLote criarLote,
                               RegistrarDevolucao registrarDevolucao, Transacao transacao, Clock relogio) {
        this.compras = compras;
        this.conferencia = conferencia;
        this.criarLote = criarLote;
        this.registrarDevolucao = registrarDevolucao;
        this.transacao = transacao;
        this.relogio = relogio;
    }

    public Resultado executar(CompraId compraId, List<ItemConferido> itens) {
        return transacao.executar(() -> {
            Compra compra = compras.buscarPorId(compraId)
                    .orElseThrow(() -> new RegraDeNegocioException("Compra não encontrada"));
            LocalDate hoje = LocalDate.now(relogio);
            ResultadoConferencia resultado = conferencia.conferir(compra, itens, hoje);
            compras.salvar(compra);

            List<LoteId> lotes = new ArrayList<>();
            for (ResultadoConferencia.LoteAReceber l : resultado.lotesACriar()) {
                lotes.add(criarLote.criar(new CriarLote.NovoLote(l.numeroLote(), l.produtoId(), compraId.valor(),
                        hoje, l.validade(), l.quantidade(), l.local())));
            }
            List<DevolucaoId> devolucoes = new ArrayList<>();
            for (ResultadoConferencia.ItemADevolver d : resultado.itensADevolver()) {
                MotivoDevolucao motivo = d.estado() == EstadoItemConferido.AVARIADO
                        ? MotivoDevolucao.AVARIADO : MotivoDevolucao.RECUSADO_NA_CONFERENCIA;
                devolucoes.add(registrarDevolucao.registrarDaConferencia(compraId.valor(), d.produtoId(),
                        d.quantidade(), motivo));
            }
            return new Resultado(lotes, devolucoes, resultado.falta());
        });
    }

    public record Resultado(List<LoteId> lotesCriados, List<DevolucaoId> devolucoes, int falta) {
    }
}
