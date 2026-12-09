package br.edu.cesar.supermercado.dominio.devolucoes.devolucaodecliente;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;
import static org.apache.commons.lang3.Validate.validState;

import java.time.LocalDateTime;

import br.edu.cesar.supermercado.dominio.compartilhado.DestinacaoDevolucao;
import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;

/**
 * Gerenciar Devoluções de Cliente (B2C).
 * INV-DEVCLI-3 Só venda concluída tem devolução, e só de lote que está na venda.
 * INV-DEVCLI-4 A quantidade não passa do vendido menos o já devolvido daquele lote na venda.
 */
public class DevolucaoDeClienteServico {
	private final DevolucaoDeClienteRepositorio repositorio;
	private final ConsultaDeVendaOriginal vendas;
	private final EventoBarramento barramento;

	public DevolucaoDeClienteServico(DevolucaoDeClienteRepositorio repositorio, ConsultaDeVendaOriginal vendas,
			EventoBarramento barramento) {
		notNull(repositorio, "O repositório de devoluções não pode ser nulo");
		notNull(vendas, "A consulta de vendas não pode ser nula");
		notNull(barramento, "O barramento de eventos não pode ser nulo");
		this.repositorio = repositorio;
		this.vendas = vendas;
		this.barramento = barramento;
	}

	public void registrar(DevolucaoDeClienteId id, VendaId vendaId, LoteId lote, int quantidade,
			MotivoDevolucao motivo, LocalDateTime agora) {
		notNull(id, "O id da devolução não pode ser nulo");
		notNull(vendaId, "Informe a venda");
		notNull(lote, "Informe o lote devolvido");
		notNull(motivo, "Informe o motivo da devolução");
		notNull(agora, "A data da devolução não pode ser nula");
		isTrue(quantidade > 0, "A quantidade devolvida deve ser maior que zero");
		isTrue(repositorio.obter(id).isEmpty(), "Já existe uma devolução com este id");

		var venda = vendas.obter(vendaId).orElseThrow(() -> new IllegalArgumentException("Venda não encontrada"));
		validState(venda.concluida(), "Só venda concluída tem devolução");
		var limite = venda.data().plusDays(DevolucaoDeCliente.PRAZO_EM_DIAS);
		validState(!agora.toLocalDate().isAfter(limite), "O prazo de devolução é de %d dias após a venda",
				DevolucaoDeCliente.PRAZO_EM_DIAS);

		var vendida = venda.quantidadeVendida(lote);
		isTrue(vendida > 0, "O lote %s não está na venda %s", lote, vendaId);
		var jaDevolvida = repositorio.pesquisarPorVenda(vendaId).stream().filter(d -> d.getLote().equals(lote))
				.mapToInt(DevolucaoDeCliente::getQuantidade).sum();
		var podeDevolver = vendida - jaDevolvida;
		isTrue(quantidade <= podeDevolver, "A quantidade passa do vendido menos o já devolvido (%d)", podeDevolver);

		repositorio.salvar(
				new DevolucaoDeCliente(id, vendaId, venda.skuDoLote(lote), lote, quantidade, motivo, agora));
	}

	public void definirDestinacao(DevolucaoDeClienteId id, DestinacaoDevolucao destinacao, LocalDateTime agora) {
		notNull(id, "O id da devolução não pode ser nulo");
		var devolucao = repositorio.obter(id)
				.orElseThrow(() -> new IllegalArgumentException("Devolução não encontrada"));
		var evento = devolucao.definirDestinacao(destinacao, agora);
		repositorio.salvar(devolucao);
		barramento.postar(evento);
	}
}
