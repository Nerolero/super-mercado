package br.edu.cesar.supermercado.dominio.motoredr.regra;

/**
 * Sugere repor o SKU com uma requisição ao CD. Enquanto a Reposição (Luís) não tem o agregado SugestaoDeReposicao,
 * a sugestão fica como aviso ao gerente.
 */
// Pattern: Strategy — estratégia concreta
public class CriarSugestaoDeReposicao extends ConsequenciaComNotificacao {
	public CriarSugestaoDeReposicao(NotificacaoRepositorio notificacoes) {
		super(notificacoes);
	}

	@Override
	public TipoConsequencia getTipo() {
		return TipoConsequencia.CRIAR_SUGESTAO_DE_REPOSICAO;
	}

	@Override
	protected TipoNotificacao tipoDaNotificacao() {
		return TipoNotificacao.SUGESTAO_DE_REPOSICAO;
	}

	@Override
	public String descrever(RegraEdr regra, Fato fato) {
		var estoque = fato.getEstoqueDisponivel() == null ? "" : " (estoque " + fato.getEstoqueDisponivel() + ")";
		return "Sugestão: requisitar ao CD o SKU " + fato.getSku().getValor() + estoque + " (regra '" + regra.getNome()
				+ "')";
	}
}
