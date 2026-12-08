package br.edu.cesar.supermercado.dominio.vendas.venda;

import static org.apache.commons.lang3.Validate.notNull;

import java.time.LocalDateTime;
import java.util.Objects;

import br.edu.cesar.supermercado.dominio.compartilhado.VendaId;

/** Cupom: comprovante da venda, sem valor fiscal nesta versão. É emitido quando a venda é fechada. */
public class Cupom {
	private final VendaId venda;
	private final LocalDateTime emitidoEm;

	public Cupom(VendaId venda, LocalDateTime emitidoEm) {
		notNull(venda, "A venda do cupom não pode ser nula");
		notNull(emitidoEm, "A data de emissão do cupom não pode ser nula");
		this.venda = venda;
		this.emitidoEm = emitidoEm;
	}

	public VendaId getVenda() {
		return venda;
	}

	public LocalDateTime getEmitidoEm() {
		return emitidoEm;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof Cupom outro && venda.equals(outro.venda) && emitidoEm.equals(outro.emitidoEm);
	}

	@Override
	public int hashCode() {
		return Objects.hash(venda, emitidoEm);
	}

	@Override
	public String toString() {
		return "Cupom da venda " + venda + " emitido em " + emitidoEm;
	}
}
