package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import br.edu.cesar.supermercado.aplicacao.rastreabilidade.lote.ConsultaDeSkuExistente;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SituacaoSku;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuRepositorio;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Responde à Rastreabilidade sobre o SKU usando o repositório do Catálogo. */
@Repository
class ConsultaDeSkuExistenteImpl implements ConsultaDeSkuExistente {
	@Autowired
	SkuRepositorio skus;

	@Override
	public boolean existe(SkuId sku) {
		return skus.obter(sku).isPresent();
	}

	@Override
	public boolean ativo(SkuId sku) {
		return skus.obter(sku).map(s -> s.getSituacao() == SituacaoSku.ATIVO).orElse(false);
	}
}
