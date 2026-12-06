package br.edu.cesar.lotetag.application.qualidade;

import java.time.Clock;
import java.time.LocalDate;

import br.edu.cesar.lotetag.application.contratos.ConsultarItensRecebidosDaCompra;
import br.edu.cesar.lotetag.application.contratos.RegistrarDevolucao;
import br.edu.cesar.lotetag.domain.comum.RegraDeNegocioException;
import br.edu.cesar.lotetag.domain.qualidade.*;

/** Registro de devoluções: as geradas pela conferência e as registradas pelo gerente. */
public class RegistrarDevolucaoService implements RegistrarDevolucao {
    private final DevolucaoRepository devolucoes;
    private final ConsultarItensRecebidosDaCompra itensRecebidos;
    private final Clock relogio;

    public RegistrarDevolucaoService(DevolucaoRepository devolucoes, ConsultarItensRecebidosDaCompra itensRecebidos,
                                     Clock relogio) {
        this.devolucoes = devolucoes;
        this.itensRecebidos = itensRecebidos;
        this.relogio = relogio;
    }

    /** Item avariado ou recusado: devolve tudo o que chegou fisicamente, que não virou lote. */
    @Override
    public DevolucaoId registrarDaConferencia(String compraId, String produtoId, int quantidade, MotivoDevolucao motivo) {
        Devolucao d = Devolucao.registrar(devolucoes.proximoNumero(), compraId, produtoId, null, quantidade, motivo,
                "Gerada na conferência", LocalDate.now(relogio), quantidade, 0);
        return devolucoes.salvar(d).getId();
    }

    /** Devolução registrada pelo gerente: limite = recebido na compra − já devolvido. */
    public DevolucaoId registrar(String compraId, String produtoId, String loteId, int quantidade,
                                 MotivoDevolucao motivo, String observacao) {
        int recebido = itensRecebidos.quantidadeRecebida(compraId, produtoId);
        int jaDevolvido = devolucoes.quantidadeJaDevolvida(compraId, produtoId);
        Devolucao d = Devolucao.registrar(devolucoes.proximoNumero(), compraId, produtoId, loteId, quantidade, motivo,
                observacao, LocalDate.now(relogio), recebido, jaDevolvido);
        return devolucoes.salvar(d).getId();
    }

    public void marcarComoEnviada(DevolucaoId id) {
        Devolucao d = buscar(id);
        d.marcarComoEnviada();
        devolucoes.salvar(d);
    }

    public void concluir(DevolucaoId id) {
        Devolucao d = buscar(id);
        d.concluir();
        devolucoes.salvar(d);
    }

    private Devolucao buscar(DevolucaoId id) {
        return devolucoes.buscarPorId(id).orElseThrow(() -> new RegraDeNegocioException("Devolução não encontrada"));
    }
}
