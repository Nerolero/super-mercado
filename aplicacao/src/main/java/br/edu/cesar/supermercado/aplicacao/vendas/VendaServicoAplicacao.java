package br.edu.cesar.supermercado.aplicacao.vendas;

import static org.apache.commons.lang3.Validate.notNull;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import br.edu.cesar.supermercado.aplicacao.Identificadores;
import br.edu.cesar.supermercado.dominio.compartilhado.Gtin;
import br.edu.cesar.supermercado.dominio.compartilhado.UsuarioId;
import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;
import br.edu.cesar.supermercado.dominio.vendas.venda.FormaPagamento;
import br.edu.cesar.supermercado.dominio.vendas.venda.VendaServico;

/** PDV Frente de Caixa: comandos vão para o VendaServico (domínio); consultas devolvem VendaResumo. */
public class VendaServicoAplicacao {
	private final VendaServico servico;
	private final VendaRepositorioAplicacao repositorio;
	private final Clock relogio;

	public VendaServicoAplicacao(VendaServico servico, VendaRepositorioAplicacao repositorio, Clock relogio) {
		notNull(servico, "O serviço de vendas não pode ser nulo");
		notNull(repositorio, "O repositório de consulta de vendas não pode ser nulo");
		notNull(relogio, "O relógio não pode ser nulo");
		this.servico = servico;
		this.repositorio = repositorio;
		this.relogio = relogio;
	}

	@Transactional
	public String abrir(String operador) {
		var id = Identificadores.novo("V");
		servico.abrir(new VendaId(id), new UsuarioId(operador), agora());
		return id;
	}

	@Transactional
	public void adicionarItem(String venda, String gtin, int quantidade) {
		servico.adicionarItem(new VendaId(venda), new Gtin(gtin), quantidade, agora());
	}

	@Transactional
	public void cancelarItem(String venda, int indice) {
		servico.cancelarItem(new VendaId(venda), indice);
	}

	@Transactional
	public void fechar(String venda, String formaPagamento) {
		notNull(formaPagamento, "Escolha a forma de pagamento para fechar a venda");
		servico.fechar(new VendaId(venda), FormaPagamento.valueOf(formaPagamento), agora());
	}

	@Transactional
	public void cancelar(String venda) {
		servico.cancelar(new VendaId(venda));
	}

	public BigDecimal consultarPreco(String gtin) {
		return servico.consultarPreco(new Gtin(gtin), agora());
	}

	public VendaResumo obter(String venda) {
		return repositorio.obterResumo(venda).orElseThrow(() -> new IllegalArgumentException("Venda não encontrada"));
	}

	public List<VendaResumo> pesquisar(LocalDate inicio, LocalDate fim) {
		notNull(inicio, "Informe o início do período");
		notNull(fim, "Informe o fim do período");
		return repositorio.pesquisarPorPeriodo(inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay());
	}

	private LocalDateTime agora() {
		return LocalDateTime.now(relogio);
	}
}
