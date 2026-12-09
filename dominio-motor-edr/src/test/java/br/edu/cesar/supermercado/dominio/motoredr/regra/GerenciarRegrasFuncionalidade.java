package br.edu.cesar.supermercado.dominio.motoredr.regra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.motoredr.Repositorio;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class GerenciarRegrasFuncionalidade {
	private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
	private static final ZoneId ZONA = ZoneId.of("America/Recife");
	private final Repositorio repositorio = new Repositorio();
	private RegraEdrServico servico;
	private RuntimeException excecao;
	private ResultadoDoTeste resultado;

	@Dado("que agora é {word} às {word}")
	public void queAgoraE(String data, String hora) {
		var agora = LocalDateTime.parse(data + " " + hora, DATA_HORA);
		var relogio = Clock.fixed(agora.atZone(ZONA).toInstant(), ZONA);
		servico = new RegraEdrServico(repositorio, repositorio, List.of(new NotificarGerente(repositorio),
				new SugerirPromocao(repositorio), new CriarSugestaoDeReposicao(repositorio)), relogio);
	}

	@Quando("o gerente cria a regra {string} com gatilho {string}, consequência {string} e as condições:")
	public void criaARegra(String nome, String gatilho, String consequencia, List<Map<String, String>> linhas) {
		executar(() -> servico.criar(nome, Gatilho.valueOf(gatilho), linhas.stream().map(this::condicao).toList(),
				TipoConsequencia.valueOf(consequencia)));
	}

	@Dado("que existe a regra {string} com gatilho {string}, consequência {string} e a condição {string} {string} {string}")
	public void existeARegra(String nome, String gatilho, String consequencia, String campo, String operador,
			String valor) {
		servico.criar(nome, Gatilho.valueOf(gatilho), List.of(condicao(campo, operador, valor)),
				TipoConsequencia.valueOf(consequencia));
	}

	@Dado("que a regra {string} está {string}")
	public void queARegraEsta(String nome, String situacao) {
		if (SituacaoRegra.valueOf(situacao) == SituacaoRegra.INATIVA) {
			servico.desativar(regra(nome).getId());
		}
	}

	@Quando("o gerente edita a regra {string} para consequência {string} e a condição {string} {string} {string}")
	public void editaARegra(String nome, String consequencia, String campo, String operador, String valor) {
		var regra = regra(nome);
		executar(() -> servico.editar(regra.getId(), nome, regra.getGatilho(), List.of(condicao(campo, operador, valor)),
				TipoConsequencia.valueOf(consequencia)));
	}

	@Quando("o gerente desativa a regra {string}")
	public void desativa(String nome) {
		executar(() -> servico.desativar(regra(nome).getId()));
	}

	@Quando("o gerente ativa a regra {string}")
	public void ativa(String nome) {
		executar(() -> servico.ativar(regra(nome).getId()));
	}

	@Quando("o gerente testa a regra {string} com o lote {string} do SKU {string}, tags {string} e {int} dias para vencer")
	public void testa(String nome, String lote, String sku, String tags, int dias) {
		var regra = regra(nome);
		resultado = servico.testar(regra.getId(),
				new Fato(regra.getGatilho(), new SkuId(sku), new LoteId(lote), tags(tags), null, dias));
	}

	@Quando("chega o evento {string} do lote {string} do SKU {string} com tags {string} e estoque {int}")
	public void chegaOEvento(String gatilho, String lote, String sku, String tags, int estoque) {
		servico.avaliar(new Fato(Gatilho.valueOf(gatilho), new SkuId(sku), new LoteId(lote), tags(tags), estoque, null));
	}

	@Então("a regra {string} fica {string} com gatilho {string}, consequência {string} e {int} condições")
	public void aRegraFica(String nome, String situacao, String gatilho, String consequencia, int condicoes) {
		assertNull(excecao, () -> "Operação recusada: " + excecao.getMessage());
		var regra = regra(nome);
		assertEquals(SituacaoRegra.valueOf(situacao), regra.getSituacao());
		assertEquals(Gatilho.valueOf(gatilho), regra.getGatilho());
		assertEquals(TipoConsequencia.valueOf(consequencia), regra.getConsequencia());
		assertEquals(condicoes, regra.getCondicoes().size());
	}

	@Então("a ação na regra é recusada com a mensagem {string}")
	public void recusada(String mensagem) {
		assertNotNull(excecao, "A ação deveria ter sido recusada");
		assertEquals(mensagem, excecao.getMessage());
		excecao = null;
	}

	@Então("o teste diz que a regra dispararia com a consequência {string}")
	public void dispararia(String consequencia) {
		assertTrue(resultado.dispararia(), "A regra deveria disparar");
		assertEquals(consequencia, resultado.consequencia());
	}

	@Então("o teste diz que a regra não dispararia com a consequência {string}")
	public void naoDispararia(String consequencia) {
		assertTrue(!resultado.dispararia(), "A regra não deveria disparar");
		assertNull(resultado.consequencia());
	}

	@Então("nenhuma notificação foi criada")
	public void nenhumaNotificacao() {
		assertTrue(repositorio.notificacoes.isEmpty(), "Não deveria haver notificação");
	}

	@Então("nenhuma execução foi registrada")
	public void nenhumaExecucao() {
		assertTrue(repositorio.execucoes.isEmpty(), "Não deveria haver execução");
	}

	@Então("o gerente recebe a notificação {string} com o texto {string}")
	public void recebeANotificacao(String tipo, String texto) {
		assertEquals(1, repositorio.notificacoes.size());
		var notificacao = repositorio.notificacoes.get(0);
		assertEquals(TipoNotificacao.valueOf(tipo), notificacao.getTipo());
		assertEquals(texto, notificacao.getTexto());
	}

	@Então("fica registrada a execução da regra {string} em {word} às {word} com o evento {string}")
	public void ficaRegistrada(String nome, String data, String hora, String evento) {
		assertEquals(1, repositorio.execucoes.size());
		var execucao = repositorio.execucoes.get(0);
		assertEquals(nome, execucao.getNomeDaRegra());
		assertEquals(LocalDateTime.parse(data + " " + hora, DATA_HORA), execucao.getDataHora());
		assertEquals(evento, execucao.getEvento());
		assertEquals(repositorio.notificacoes.get(0).getTexto(), execucao.getConsequencia());
	}

	private RegraEdr regra(String nome) {
		return repositorio.obterPorNome(nome).orElseThrow(() -> new AssertionError("Regra não existe: " + nome));
	}

	private Condicao condicao(Map<String, String> linha) {
		return condicao(linha.get("campo"), linha.get("operador"), linha.get("valor"));
	}

	private static Condicao condicao(String campo, String operador, String valor) {
		return new Condicao(CampoCondicao.valueOf(campo), Operador.valueOf(operador), valor);
	}

	private void executar(Runnable comando) {
		try {
			comando.run();
		} catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
			excecao = e;
		}
	}

	private static List<String> tags(String celula) {
		return Arrays.stream(celula.split(",")).map(String::trim).filter(t -> !t.isEmpty()).toList();
	}
}
