package br.edu.cesar.supermercado.apresentacao.motoredr;

import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.cesar.supermercado.aplicacao.motoredr.NotificacaoResumo;
import br.edu.cesar.supermercado.aplicacao.motoredr.RegraEdrResumo;
import br.edu.cesar.supermercado.aplicacao.motoredr.RegraEdrServicoAplicacao;
import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.motoredr.regra.CampoCondicao;
import br.edu.cesar.supermercado.dominio.motoredr.regra.Condicao;
import br.edu.cesar.supermercado.dominio.motoredr.regra.Gatilho;
import br.edu.cesar.supermercado.dominio.motoredr.regra.Operador;
import br.edu.cesar.supermercado.dominio.motoredr.regra.RegraEdrId;
import br.edu.cesar.supermercado.dominio.motoredr.regra.ResultadoDoTeste;
import br.edu.cesar.supermercado.dominio.motoredr.regra.TipoConsequencia;

/** Motor EDR / Regras (William). Leituras são GET; escritas são POST com verbo no caminho. */
@RestController
@RequestMapping("backend/regra-edr")
class RegraEdrControlador {
	private @Autowired RegraEdrServicoAplicacao servico;

	public static class CondicaoDto {
		public CampoCondicao campo;
		public Operador operador;
		public String valor;
	}

	public static class RegraDto {
		public String nome;
		public Gatilho gatilho;
		public List<CondicaoDto> condicoes = new ArrayList<>();
		public TipoConsequencia consequencia;
	}

	public static class TesteDto {
		public String sku;
		public String lote;
		public List<String> tags;
		public Integer estoque;
		public Integer diasParaVencer;
	}

	public record Opcao(String id, String nome) {
	}

	public record CampoOpcao(String id, String nome, List<String> gatilhos, List<String> operadores) {
	}

	/** Listas do formulário vindas do domínio: a tela não decide qual campo vale para qual gatilho. */
	public record RegraFormulario(List<Opcao> gatilhos, List<CampoOpcao> campos, List<Opcao> operadores,
			List<Opcao> consequencias) {
	}

	@RequestMapping(method = GET, path = "pesquisa")
	List<RegraEdrResumo> pesquisar(@RequestParam(required = false) String situacao) {
		return servico.pesquisarResumos(situacao);
	}

	@RequestMapping(method = GET, path = "formulario")
	RegraFormulario formulario() {
		var gatilhos = Arrays.stream(Gatilho.values()).map(g -> new Opcao(g.name(), g.getNome())).toList();
		var campos = Arrays.stream(CampoCondicao.values()).map(c -> new CampoOpcao(c.name(), c.getNome(),
				Arrays.stream(Gatilho.values()).filter(c::valePara).map(Gatilho::name).toList(),
				Arrays.stream(Operador.values()).filter(c::aceita).map(Operador::name).toList())).toList();
		var operadores = Arrays.stream(Operador.values()).map(o -> new Opcao(o.name(), o.getSimbolo())).toList();
		var consequencias = Arrays.stream(TipoConsequencia.values()).map(t -> new Opcao(t.name(), t.getNome())).toList();
		return new RegraFormulario(gatilhos, campos, operadores, consequencias);
	}

	@RequestMapping(method = GET, path = "{id}/edicao")
	RegraEdrResumo edicao(@PathVariable String id) {
		return servico.obterResumo(id).orElseThrow(() -> new IllegalStateException("Regra não encontrada"));
	}

	@RequestMapping(method = GET, path = "notificacoes")
	List<NotificacaoResumo> notificacoes() {
		return servico.pesquisarNotificacoes();
	}

	@RequestMapping(method = POST, path = "criacao")
	String criar(@RequestBody RegraDto dto) {
		return servico.criar(dto.nome, dto.gatilho, condicoes(dto), dto.consequencia).getValor();
	}

	@RequestMapping(method = POST, path = "{id}/salvar")
	void salvar(@PathVariable String id, @RequestBody RegraDto dto) {
		servico.editar(new RegraEdrId(id), dto.nome, dto.gatilho, condicoes(dto), dto.consequencia);
	}

	@RequestMapping(method = POST, path = "{id}/ativar")
	void ativar(@PathVariable String id) {
		servico.ativar(new RegraEdrId(id));
	}

	@RequestMapping(method = POST, path = "{id}/desativar")
	void desativar(@PathVariable String id) {
		servico.desativar(new RegraEdrId(id));
	}

	/** Usa a estratégia da consequência para dizer o que aconteceria, sem executar (Strategy fora dos testes). */
	@RequestMapping(method = POST, path = "{id}/testar")
	ResultadoDoTeste testar(@PathVariable String id, @RequestBody TesteDto dto) {
		if (dto.sku == null || dto.sku.isBlank()) {
			throw new IllegalArgumentException("Informe o SKU do evento de teste");
		}
		var lote = dto.lote == null || dto.lote.isBlank() ? null : new LoteId(dto.lote);
		return servico.testar(new RegraEdrId(id), new SkuId(dto.sku.trim()), lote, dto.tags, dto.estoque,
				dto.diasParaVencer);
	}

	private static List<Condicao> condicoes(RegraDto dto) {
		if (dto.condicoes == null) {
			return List.of();
		}
		return dto.condicoes.stream().map(c -> new Condicao(c.campo, c.operador, c.valor)).toList();
	}
}
