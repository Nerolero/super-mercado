package br.edu.cesar.supermercado.apresentacao.comercial;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.edu.cesar.supermercado.aplicacao.comercial.PrecoDeVendaAdaptador;
import br.edu.cesar.supermercado.aplicacao.comercial.PrecoFinalAdaptador;
import br.edu.cesar.supermercado.aplicacao.comercial.PromocaoRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.comercial.PromocaoServicoAplicacao;
import br.edu.cesar.supermercado.dominio.catalogo.sku.SkuRepositorio;
import br.edu.cesar.supermercado.dominio.comercial.preco.ConsultaDePrecoDeVenda;
import br.edu.cesar.supermercado.dominio.comercial.preco.PrecoServico;
import br.edu.cesar.supermercado.dominio.comercial.promocao.PromocaoRepositorio;
import br.edu.cesar.supermercado.dominio.comercial.promocao.PromocaoServico;
import br.edu.cesar.supermercado.dominio.vendas.venda.ConsultaDePrecoFinal;

/** Monta o Comercial (William): promoções e o preço final (Decorator) que o PDV usa. */
@Configuration
class ComercialConfiguracao {
	@Bean
	PromocaoServico promocaoServico(PromocaoRepositorio repositorio) {
		return new PromocaoServico(repositorio);
	}

	@Bean
	ConsultaDePrecoDeVenda consultaDePrecoDeVenda(SkuRepositorio skus) {
		return new PrecoDeVendaAdaptador(skus);
	}

	@Bean
	PrecoServico precoServico(PromocaoRepositorio repositorio, ConsultaDePrecoDeVenda precosDeVenda) {
		return new PrecoServico(repositorio, precosDeVenda);
	}

	// Porta do PDV (Tomás): substitui o PrecoFinalProvisorio (D95)
	@Bean
	ConsultaDePrecoFinal consultaDePrecoFinal(PrecoServico precoServico) {
		return new PrecoFinalAdaptador(precoServico);
	}

	@Bean
	PromocaoServicoAplicacao promocaoServicoAplicacao(PromocaoServico promocaoServico, PrecoServico precoServico,
			PromocaoRepositorioAplicacao repositorio, Clock relogio) {
		return new PromocaoServicoAplicacao(promocaoServico, precoServico, repositorio, relogio);
	}
}
