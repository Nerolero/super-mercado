package br.edu.cesar.supermercado.dominio.rastreabilidade.lote;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import java.util.function.Consumer;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/**
 * Gerenciar Lotes: cadastro manual (INV-LOTE-6..8) e ordem de saída FEFO, com o relógio injetado (D49).
 * Controle de Inventário: ajuste e baixa por perda de um lote existente.
 * Reações a Vendas, Recall e Devoluções (D60): baixa da venda, quarentena, descarte, devolução ao CD e retorno.
 */
public class LoteServico {
	private final LoteRepositorio repositorio;
	private final Clock relogio;

	public LoteServico(LoteRepositorio repositorio, Clock relogio) {
		notNull(repositorio, "O repositório de lotes não pode ser nulo");
		notNull(relogio, "O relógio não pode ser nulo");
		this.repositorio = repositorio;
		this.relogio = relogio;
	}

	public LoteId registrar(SkuId sku, String numero, LocalDate validade, int quantidade) {
		notNull(sku, "O SKU do lote não pode ser nulo");
		notBlank(numero, "O número do lote não pode ser vazio");
		notNull(validade, "A validade do lote não pode ser nula");
		if (quantidade <= 0) {
			throw new IllegalArgumentException("A quantidade do lote deve ser maior que zero");
		}
		if (validade.isBefore(hoje())) {
			throw new IllegalArgumentException("A validade do lote não pode estar no passado");
		}
		if (repositorio.existePorNumero(numero, sku)) {
			throw new IllegalStateException("Já existe um lote com este número para o SKU");
		}
		var lote = new Lote(new LoteId(UUID.randomUUID().toString()), numero, sku, validade, quantidade);
		repositorio.salvar(lote);
		return lote.getId();
	}

	public OrdemDeSaida ordemDeSaida(SkuId sku) {
		notNull(sku, "O SKU não pode ser nulo");
		return new OrdemDeSaida(sku, repositorio.pesquisarPorSku(sku), hoje());
	}

	public void ajustarQuantidade(LoteId id, int quantidadeContada) {
		alterar(id, lote -> lote.ajustarQuantidade(quantidadeContada));
	}

	public void baixarPorPerda(LoteId id, int quantidade, MotivoPerda motivo) {
		alterar(id, lote -> lote.baixarPorPerda(quantidade, motivo));
	}

	public void darBaixa(LoteId id, int quantidade) {
		alterar(id, lote -> lote.darBaixa(quantidade));
	}

	public void colocarEmQuarentena(LoteId id) {
		alterar(id, Lote::colocarEmQuarentena);
	}

	public void retirarDaQuarentena(LoteId id) {
		alterar(id, Lote::retirarDaQuarentena);
	}

	public void descartar(LoteId id) {
		alterar(id, Lote::descartar);
	}

	public void devolverAoCd(LoteId id, int quantidade) {
		alterar(id, lote -> lote.devolverAoCd(quantidade));
	}

	public void retornarAoEstoque(LoteId id, int quantidade) {
		alterar(id, lote -> lote.retornarAoEstoque(quantidade));
	}

	private void alterar(LoteId id, Consumer<Lote> alteracao) {
		var lote = obter(id);
		alteracao.accept(lote);
		repositorio.salvar(lote);
	}

	private Lote obter(LoteId id) {
		notNull(id, "O id do lote não pode ser nulo");
		return repositorio.obter(id).orElseThrow(() -> new IllegalStateException("Lote não encontrado"));
	}

	private LocalDate hoje() {
		return LocalDate.now(relogio);
	}
}
