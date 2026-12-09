package br.edu.cesar.supermercado.dominio.comercial;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import br.edu.cesar.supermercado.dominio.comercial.preco.ConsultaDePrecoDeVenda;
import br.edu.cesar.supermercado.dominio.comercial.promocao.Promocao;
import br.edu.cesar.supermercado.dominio.comercial.promocao.PromocaoId;
import br.edu.cesar.supermercado.dominio.comercial.promocao.PromocaoRepositorio;
import br.edu.cesar.supermercado.dominio.comercial.promocao.SituacaoPromocao;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Repositório em memória dos testes BDD do contexto Comercial (inclui o preço de venda que viria do Catálogo). */
public class Repositorio implements PromocaoRepositorio, ConsultaDePrecoDeVenda {
	private final Map<PromocaoId, Promocao> promocoes = new LinkedHashMap<>();
	private final Map<SkuId, BigDecimal> precosDeVenda = new HashMap<>();

	@Override
	public void salvar(Promocao promocao) {
		promocoes.put(promocao.getId(), promocao);
	}

	@Override
	public Optional<Promocao> obter(PromocaoId id) {
		return Optional.ofNullable(promocoes.get(id));
	}

	@Override
	public List<Promocao> pesquisarAtivas(SkuId sku) {
		return promocoes.values().stream()
				.filter(p -> p.getSku().equals(sku) && p.getSituacao() == SituacaoPromocao.ATIVA).toList();
	}

	public Optional<Promocao> obterPorNome(String nome) {
		return promocoes.values().stream().filter(p -> p.getNome().equals(nome)).findFirst();
	}

	public void definirPrecoDeVenda(SkuId sku, BigDecimal preco) {
		precosDeVenda.put(sku, preco);
	}

	@Override
	public Optional<BigDecimal> obter(SkuId sku) {
		return Optional.ofNullable(precosDeVenda.get(sku));
	}
}
