package br.edu.cesar.supermercado.dominio.motoredr.regra;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.noNullElements;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.util.List;

/** Gatilho → Condição → Consequência, criada pelo gerente (raiz do agregado Regras EDR). */
public class RegraEdr {
	private final RegraEdrId id;
	private String nome;
	private Gatilho gatilho;
	private List<Condicao> condicoes;
	private TipoConsequencia consequencia;
	private SituacaoRegra situacao;

	public RegraEdr(RegraEdrId id, String nome, Gatilho gatilho, List<Condicao> condicoes,
			TipoConsequencia consequencia, SituacaoRegra situacao) {
		notNull(id, "O id da regra não pode ser nulo");
		notNull(situacao, "A situação da regra não pode ser nula");
		this.id = id;
		this.situacao = situacao;
		alterarDados(nome, gatilho, condicoes, consequencia);
	}

	public void editar(String nome, Gatilho gatilho, List<Condicao> condicoes, TipoConsequencia consequencia) {
		alterarDados(nome, gatilho, condicoes, consequencia);
	}

	public void ativar() {
		if (situacao == SituacaoRegra.ATIVA) {
			throw new IllegalStateException("A regra já está ativa");
		}
		situacao = SituacaoRegra.ATIVA;
	}

	public void desativar() {
		if (situacao == SituacaoRegra.INATIVA) {
			throw new IllegalStateException("A regra já está inativa");
		}
		situacao = SituacaoRegra.INATIVA;
	}

	/** Mesmo gatilho e todas as condições verdadeiras (E). Não olha a situação: serve também para o teste da regra. */
	public boolean condicoesAtendidas(Fato fato) {
		notNull(fato, "Informe o evento");
		return gatilho == fato.getGatilho() && condicoes.stream().allMatch(condicao -> condicao.avaliar(fato));
	}

	/** O Motor só dispara regras ativas. */
	public boolean disparaCom(Fato fato) {
		return situacao == SituacaoRegra.ATIVA && condicoesAtendidas(fato);
	}

	private void alterarDados(String nome, Gatilho gatilho, List<Condicao> condicoes, TipoConsequencia consequencia) {
		notBlank(nome, "O nome da regra não pode ser vazio");
		notNull(gatilho, "Informe o gatilho da regra");
		notNull(condicoes, "As condições da regra não podem ser nulas");
		noNullElements(condicoes, "As condições da regra não podem ser nulas");
		notNull(consequencia, "Informe a consequência da regra");
		for (var condicao : condicoes) {
			isTrue(condicao.getCampo().valePara(gatilho), "A condição " + condicao.getCampo().getNome()
					+ " não vale para o gatilho " + gatilho.getNome());
		}
		this.nome = nome.trim();
		this.gatilho = gatilho;
		this.condicoes = List.copyOf(condicoes);
		this.consequencia = consequencia;
	}

	public RegraEdrId getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public Gatilho getGatilho() {
		return gatilho;
	}

	public List<Condicao> getCondicoes() {
		return condicoes;
	}

	public TipoConsequencia getConsequencia() {
		return consequencia;
	}

	public SituacaoRegra getSituacao() {
		return situacao;
	}
}
