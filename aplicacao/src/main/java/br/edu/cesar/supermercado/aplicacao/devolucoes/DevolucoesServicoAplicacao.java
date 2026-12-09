package br.edu.cesar.supermercado.aplicacao.devolucoes;

import static org.apache.commons.lang3.Validate.notNull;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import br.edu.cesar.supermercado.aplicacao.Identificadores;
import br.edu.cesar.supermercado.dominio.compartilhado.DestinacaoDevolucao;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.ConsultaDeLotesParaDevolucao;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.DevolucaoAoCdId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd.DevolucaoAoCdServico;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.DevolucaoDeClienteId;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.DevolucaoDeClienteServico;
import br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente.MotivoDevolucao;

/** Devoluções de Cliente (B2C) e Devoluções ao CD (B2B). */
public class DevolucoesServicoAplicacao {
	public record ItemSolicitado(String lote, Integer quantidade) {
	}

	private final DevolucaoDeClienteServico devolucaoDeClienteServico;
	private final DevolucaoAoCdServico devolucaoAoCdServico;
	private final DevolucoesRepositorioAplicacao repositorio;
	private final ConsultaDeLotesParaDevolucao lotes;
	private final Clock relogio;

	public DevolucoesServicoAplicacao(DevolucaoDeClienteServico devolucaoDeClienteServico,
			DevolucaoAoCdServico devolucaoAoCdServico, DevolucoesRepositorioAplicacao repositorio,
			ConsultaDeLotesParaDevolucao lotes, Clock relogio) {
		notNull(devolucaoDeClienteServico, "O serviço de devoluções de cliente não pode ser nulo");
		notNull(devolucaoAoCdServico, "O serviço de devoluções ao CD não pode ser nulo");
		notNull(repositorio, "O repositório de consulta de devoluções não pode ser nulo");
		notNull(lotes, "A consulta de lotes não pode ser nula");
		notNull(relogio, "O relógio não pode ser nulo");
		this.devolucaoDeClienteServico = devolucaoDeClienteServico;
		this.devolucaoAoCdServico = devolucaoAoCdServico;
		this.repositorio = repositorio;
		this.lotes = lotes;
		this.relogio = relogio;
	}

	@Transactional
	public String registrarDevolucaoDeCliente(String venda, String lote, int quantidade, String motivo) {
		notNull(venda, "Informe a venda");
		notNull(lote, "Informe o lote devolvido");
		notNull(motivo, "Informe o motivo da devolução");
		var id = Identificadores.novo("DC");
		devolucaoDeClienteServico.registrar(new DevolucaoDeClienteId(id), new VendaId(venda), new LoteId(lote),
				quantidade, MotivoDevolucao.valueOf(motivo), agora());
		return id;
	}

	@Transactional
	public void definirDestinacao(String devolucao, String destinacao) {
		notNull(destinacao, "Escolha a destinação da devolução");
		devolucaoDeClienteServico.definirDestinacao(new DevolucaoDeClienteId(devolucao),
				DestinacaoDevolucao.valueOf(destinacao), agora());
	}

	@Transactional
	public String abrirDevolucaoAoCd(String motivo, List<ItemSolicitado> itens) {
		notNull(itens, "Escolha ao menos um lote");
		var quantidades = new LinkedHashMap<LoteId, Integer>();
		itens.forEach(item -> quantidades.put(new LoteId(item.lote()), item.quantidade()));
		var id = Identificadores.novo("DV");
		devolucaoAoCdServico.abrir(new DevolucaoAoCdId(id), motivo, quantidades, agora());
		return id;
	}

	@Transactional
	public void enviarAoCd(String devolucao) {
		devolucaoAoCdServico.enviar(new DevolucaoAoCdId(devolucao), agora());
	}

	@Transactional
	public void concluirDevolucaoAoCd(String devolucao) {
		devolucaoAoCdServico.concluir(new DevolucaoAoCdId(devolucao), agora());
	}

	public List<DevolucaoDeClienteResumo> pesquisarDevolucoesDeCliente() {
		return repositorio.pesquisarDevolucoesDeCliente();
	}

	public List<DevolucaoAoCdResumo> pesquisarDevolucoesAoCd() {
		return repositorio.pesquisarDevolucoesAoCd();
	}

	public List<LoteEmQuarentenaResumo> pesquisarLotesEmQuarentena() {
		return lotes.pesquisarEmQuarentena().stream().map(lote -> new LoteEmQuarentenaResumo(lote.id().getValor(),
				lote.numero(), lote.sku().getValor(), lote.quantidade())).toList();
	}

	private LocalDateTime agora() {
		return LocalDateTime.now(relogio);
	}
}
