package br.edu.cesar.supermercado.dominio.comercial.promocao;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/**
 * Desconto percentual sobre um SKU ou um lote, com vigência (raiz do agregado Promoções). Outros agregados só por id.
 * O alvo não muda depois de criada; enquanto ativa, nome, desconto e vigência podem ser editados.
 */
public class Promocao {
	private final PromocaoId id;
	private String nome;
	private final AlvoPromocao alvo;
	private final SkuId sku;
	private final LoteId lote; // só quando o alvo é LOTE
	private BigDecimal percentual;
	private LocalDate inicio;
	private LocalDate fim;
	private SituacaoPromocao situacao;

	public Promocao(PromocaoId id, String nome, AlvoPromocao alvo, SkuId sku, LoteId lote, BigDecimal percentual,
			LocalDate inicio, LocalDate fim, SituacaoPromocao situacao) {
		notNull(id, "O id da promoção não pode ser nulo");
		notNull(alvo, "Informe o alvo da promoção");
		notNull(sku, "Informe o SKU da promoção");
		if (alvo == AlvoPromocao.LOTE) {
			notNull(lote, "Informe o lote da promoção");
		} else {
			isTrue(lote == null, "Promoção de SKU não tem lote");
		}
		notNull(situacao, "A situação da promoção não pode ser nula");
		this.id = id;
		this.alvo = alvo;
		this.sku = sku;
		this.lote = lote;
		this.situacao = situacao;
		alterarDados(nome, percentual, inicio, fim);
	}

	public void editar(String nome, BigDecimal percentual, LocalDate inicio, LocalDate fim) {
		if (situacao == SituacaoPromocao.ENCERRADA) {
			throw new IllegalStateException("Promoção encerrada não pode ser editada");
		}
		alterarDados(nome, percentual, inicio, fim);
	}

	public void encerrar() {
		if (situacao == SituacaoPromocao.ENCERRADA) {
			throw new IllegalStateException("A promoção já está encerrada");
		}
		situacao = SituacaoPromocao.ENCERRADA;
	}

	/** Ativa e com o dia dentro da vigência (início e fim inclusos). */
	public boolean vigenteEm(LocalDate dia) {
		return situacao == SituacaoPromocao.ATIVA && !dia.isBefore(inicio) && !dia.isAfter(fim);
	}

	/** Mesmo alvo (o mesmo SKU inteiro ou o mesmo lote), ativa e com vigência que se cruza com [inicio, fim]. */
	public boolean conflitaCom(AlvoPromocao outroAlvo, SkuId outroSku, LoteId outroLote, LocalDate outroInicio,
			LocalDate outroFim) {
		var mesmoAlvo = alvo == outroAlvo && (alvo == AlvoPromocao.SKU ? sku.equals(outroSku) : lote.equals(outroLote));
		return situacao == SituacaoPromocao.ATIVA && mesmoAlvo && !outroInicio.isAfter(fim) && !outroFim.isBefore(inicio);
	}

	private void alterarDados(String nome, BigDecimal percentual, LocalDate inicio, LocalDate fim) {
		notBlank(nome, "O nome da promoção não pode ser vazio");
		TetoDeDesconto.verificar(percentual);
		notNull(inicio, "Informe o início da vigência");
		notNull(fim, "Informe o fim da vigência");
		isTrue(!fim.isBefore(inicio), "O fim da vigência não pode ser antes do início");
		this.nome = nome.trim();
		this.percentual = percentual;
		this.inicio = inicio;
		this.fim = fim;
	}

	public PromocaoId getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public AlvoPromocao getAlvo() {
		return alvo;
	}

	public SkuId getSku() {
		return sku;
	}

	/** null quando o alvo é o SKU inteiro. */
	public LoteId getLote() {
		return lote;
	}

	public BigDecimal getPercentual() {
		return percentual;
	}

	public LocalDate getInicio() {
		return inicio;
	}

	public LocalDate getFim() {
		return fim;
	}

	public SituacaoPromocao getSituacao() {
		return situacao;
	}
}
