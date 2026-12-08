package br.edu.cesar.supermercado.aplicacao.relatorios;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import br.edu.cesar.supermercado.aplicacao.devolucoes.DevolucaoDeClienteResumo;
import br.edu.cesar.supermercado.aplicacao.devolucoes.DevolucoesRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.rastreabilidade.recall.RecallRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.relatorios.RelatorioDeDevolucoes.Contagem;
import br.edu.cesar.supermercado.aplicacao.relatorios.RelatorioDeDevolucoes.RecallAberto;
import br.edu.cesar.supermercado.aplicacao.relatorios.RelatorioDeVendas.SkuVendido;
import br.edu.cesar.supermercado.aplicacao.relatorios.RelatorioDeVendas.TotalPorDia;
import br.edu.cesar.supermercado.aplicacao.relatorios.RelatorioDeVendas.TotalPorForma;
import br.edu.cesar.supermercado.aplicacao.vendas.VendaRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.vendas.VendaResumo;

/** Consultar Relatórios (só leitura, P1a): vendas, devoluções e recalls de um período. */
public class RelatorioServicoAplicacao {
	private static final String CONCLUIDA = "CONCLUIDA";

	private final VendaRepositorioAplicacao vendas;
	private final DevolucoesRepositorioAplicacao devolucoes;
	private final RecallRepositorioAplicacao recalls;

	public RelatorioServicoAplicacao(VendaRepositorioAplicacao vendas, DevolucoesRepositorioAplicacao devolucoes,
			RecallRepositorioAplicacao recalls) {
		notNull(vendas, "O repositório de vendas não pode ser nulo");
		notNull(devolucoes, "O repositório de devoluções não pode ser nulo");
		notNull(recalls, "O repositório de recalls não pode ser nulo");
		this.vendas = vendas;
		this.devolucoes = devolucoes;
		this.recalls = recalls;
	}

	public RelatorioDeVendas vendas(LocalDate inicio, LocalDate fim) {
		validarPeriodo(inicio, fim);
		var todas = vendas.pesquisarPorPeriodo(inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay());
		var concluidas = todas.stream().filter(v -> CONCLUIDA.equals(v.situacao())).toList();
		var canceladas = (int) todas.stream().filter(v -> "CANCELADA".equals(v.situacao())).count();
		var total = somar(concluidas);
		var ticket = concluidas.isEmpty() ? BigDecimal.ZERO.setScale(2)
				: total.divide(BigDecimal.valueOf(concluidas.size()), 2, RoundingMode.HALF_EVEN);

		var porForma = concluidas.stream().collect(Collectors.groupingBy(VendaResumo::formaPagamento, TreeMap::new,
				Collectors.toList()));
		var totaisPorForma = porForma.entrySet().stream()
				.map(e -> new TotalPorForma(e.getKey(), e.getValue().size(), somar(e.getValue()))).toList();

		var porDia = concluidas.stream().collect(Collectors.groupingBy(v -> v.cupomEmitidoEm().toLocalDate(),
				TreeMap::new, Collectors.toList()));
		var totaisPorDia = porDia.entrySet().stream()
				.map(e -> new TotalPorDia(e.getKey(), e.getValue().size(), somar(e.getValue()))).toList();

		var itens = concluidas.stream().flatMap(v -> v.itens().stream()).toList();
		var porSku = itens.stream().collect(Collectors.groupingBy(i -> i.sku(), Collectors.toList()));
		var maisVendidos = porSku.values().stream().map(lista -> new SkuVendido(lista.get(0).sku(),
				lista.get(0).descricao(), lista.stream().mapToInt(i -> i.quantidade()).sum(),
				lista.stream().map(i -> i.subtotal()).reduce(BigDecimal.ZERO, BigDecimal::add)))
				.sorted(Comparator.comparingInt(SkuVendido::quantidade).reversed().thenComparing(SkuVendido::sku))
				.limit(10).toList();

		return new RelatorioDeVendas(inicio, fim, concluidas.size(), canceladas, total, ticket, totaisPorForma,
				totaisPorDia, maisVendidos);
	}

	public RelatorioDeDevolucoes devolucoes(LocalDate inicio, LocalDate fim) {
		validarPeriodo(inicio, fim);
		var doPeriodo = devolucoes.pesquisarDevolucoesDeCliente(inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay());
		var unidades = doPeriodo.stream().mapToInt(DevolucaoDeClienteResumo::quantidade).sum();
		var porMotivo = contar(doPeriodo, DevolucaoDeClienteResumo::motivo);
		var porDestinacao = contar(doPeriodo,
				d -> Objects.requireNonNullElse(d.destinacao(), "AGUARDANDO_DESTINACAO"));

		var aoCd = devolucoes.pesquisarDevolucoesAoCd();
		var situacoes = aoCd.stream().collect(Collectors.groupingBy(d -> d.situacao(), Collectors.counting()));

		var abertos = recalls.pesquisarResumos().stream().filter(r -> !"ENCERRADO".equals(r.etapa()))
				.map(r -> new RecallAberto(r.id(), r.sku(), r.etapa(),
						r.tarefas().stream().mapToInt(t -> t.quantidadeARecolher()).sum(),
						r.tarefas().stream().mapToInt(t -> t.quantidadeRecolhida()).sum()))
				.toList();

		return new RelatorioDeDevolucoes(inicio, fim, doPeriodo.size(), unidades, porMotivo, porDestinacao,
				situacoes.getOrDefault("ABERTA", 0L).intValue(), situacoes.getOrDefault("ENVIADA_AO_CD", 0L).intValue(),
				situacoes.getOrDefault("CONCLUIDA", 0L).intValue(), abertos);
	}

	private static List<Contagem> contar(List<DevolucaoDeClienteResumo> lista,
			Function<DevolucaoDeClienteResumo, String> chave) {
		Map<String, List<DevolucaoDeClienteResumo>> grupos = lista.stream()
				.collect(Collectors.groupingBy(chave, TreeMap::new, Collectors.toList()));
		return grupos.entrySet().stream().map(e -> new Contagem(e.getKey(), e.getValue().size(),
				e.getValue().stream().mapToInt(DevolucaoDeClienteResumo::quantidade).sum())).toList();
	}

	private static BigDecimal somar(List<VendaResumo> lista) {
		return lista.stream().map(VendaResumo::total).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2,
				RoundingMode.HALF_EVEN);
	}

	private static void validarPeriodo(LocalDate inicio, LocalDate fim) {
		notNull(inicio, "Informe o início do período");
		notNull(fim, "Informe o fim do período");
		isTrue(!inicio.isAfter(fim), "O início do período não pode ser depois do fim");
	}
}
