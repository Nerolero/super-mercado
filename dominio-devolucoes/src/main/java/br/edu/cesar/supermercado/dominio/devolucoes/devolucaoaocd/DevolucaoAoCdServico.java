package br.edu.cesar.supermercado.dominio.devolucoes.devolucaoaocd;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notEmpty;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;

import br.edu.cesar.supermercado.dominio.compartilhado.EventoBarramento;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;

/**
 * Gerenciar Devoluções ao CD (B2B).
 * INV-DEVCD-3 Só lote em quarentena vai para o CD, sem passar da quantidade do lote.
 * INV-DEVCD-4 Um lote não fica em duas devoluções ao CD abertas.
 */
public class DevolucaoAoCdServico {
	private final DevolucaoAoCdRepositorio repositorio;
	private final ConsultaDeLotesParaDevolucao lotes;
	private final EventoBarramento barramento;

	public DevolucaoAoCdServico(DevolucaoAoCdRepositorio repositorio, ConsultaDeLotesParaDevolucao lotes,
			EventoBarramento barramento) {
		notNull(repositorio, "O repositório de devoluções ao CD não pode ser nulo");
		notNull(lotes, "A consulta de lotes não pode ser nula");
		notNull(barramento, "O barramento de eventos não pode ser nulo");
		this.repositorio = repositorio;
		this.lotes = lotes;
		this.barramento = barramento;
	}

	/** Abre a devolução com a quantidade de cada lote (na ordem escolhida). */
	public void abrir(DevolucaoAoCdId id, String motivo, Map<LoteId, Integer> quantidades, LocalDateTime agora) {
		notNull(id, "O id da devolução ao CD não pode ser nulo");
		notNull(agora, "A data não pode ser nula");
		notEmpty(quantidades, "Escolha ao menos um lote");
		isTrue(repositorio.obter(id).isEmpty(), "Já existe uma devolução ao CD com este id");

		var abertas = repositorio.pesquisarAbertas();
		var itens = new ArrayList<ItemDevolucaoAoCd>();
		for (var entrada : quantidades.entrySet()) {
			var loteId = entrada.getKey();
			var quantidade = entrada.getValue() == null ? 0 : entrada.getValue();
			var lote = lotes.obter(loteId)
					.orElseThrow(() -> new IllegalArgumentException("Lote não encontrado: " + loteId));
			isTrue(lote.emQuarentena(), "O lote %s não está em quarentena", lote.numero());
			isTrue(quantidade > 0, "A quantidade do lote %s deve ser maior que zero", lote.numero());
			isTrue(quantidade <= lote.quantidade(), "A quantidade passa da quantidade do lote %s (%d)", lote.numero(),
					lote.quantidade());
			abertas.stream().filter(outra -> outra.temLote(loteId)).findFirst().ifPresent(outra -> {
				throw new IllegalArgumentException(
						"O lote " + lote.numero() + " já está na devolução ao CD " + outra.getId());
			});
			itens.add(new ItemDevolucaoAoCd(loteId, lote.sku(), quantidade));
		}
		repositorio.salvar(new DevolucaoAoCd(id, motivo, itens, agora));
	}

	public void enviar(DevolucaoAoCdId id, LocalDateTime agora) {
		var devolucao = obter(id);
		var evento = devolucao.enviar(agora);
		repositorio.salvar(devolucao);
		barramento.postar(evento);
	}

	public void concluir(DevolucaoAoCdId id, LocalDateTime agora) {
		var devolucao = obter(id);
		devolucao.concluir(agora);
		repositorio.salvar(devolucao);
	}

	private DevolucaoAoCd obter(DevolucaoAoCdId id) {
		notNull(id, "O id da devolução ao CD não pode ser nulo");
		return repositorio.obter(id).orElseThrow(() -> new IllegalArgumentException("Devolução ao CD não encontrada"));
	}
}
