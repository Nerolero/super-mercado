package br.edu.cesar.supermercado.dominio.motoredr.regra;

import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDateTime;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Aviso na tela do gerente gerado por uma consequência. Guarda SKU e lote para a tela abrir a ação sugerida. */
public class Notificacao {
	private final String id;
	private final TipoNotificacao tipo;
	private final String texto;
	private final RegraEdrId regra;
	private final SkuId sku;
	private final LoteId lote;
	private final LocalDateTime criadaEm;

	public Notificacao(String id, TipoNotificacao tipo, String texto, RegraEdrId regra, SkuId sku, LoteId lote,
			LocalDateTime criadaEm) {
		notBlank(id, "O id da notificação não pode ser vazio");
		notNull(tipo, "O tipo da notificação não pode ser nulo");
		notBlank(texto, "O texto da notificação não pode ser vazio");
		notNull(regra, "A regra da notificação não pode ser nula");
		notNull(sku, "O SKU da notificação não pode ser nulo");
		notNull(criadaEm, "A data da notificação não pode ser nula");
		this.id = id;
		this.tipo = tipo;
		this.texto = texto;
		this.regra = regra;
		this.sku = sku;
		this.lote = lote;
		this.criadaEm = criadaEm;
	}

	public String getId() {
		return id;
	}

	public TipoNotificacao getTipo() {
		return tipo;
	}

	public String getTexto() {
		return texto;
	}

	public RegraEdrId getRegra() {
		return regra;
	}

	public SkuId getSku() {
		return sku;
	}

	public LoteId getLote() {
		return lote;
	}

	public LocalDateTime getCriadaEm() {
		return criadaEm;
	}
}
