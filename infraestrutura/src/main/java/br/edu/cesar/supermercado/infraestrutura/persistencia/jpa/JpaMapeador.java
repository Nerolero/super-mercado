package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa;

import org.modelmapper.AbstractConverter;
import org.modelmapper.ModelMapper;
import org.modelmapper.config.Configuration.AccessLevel;
import org.springframework.stereotype.Component;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;
import br.edu.cesar.supermercado.dominio.rastreabilidade.lote.Lote;

/** Converte entre o modelo de domínio e o modelo de persistência (L10). Jpa → domínio passa pelo construtor. */
@Component
class JpaMapeador extends ModelMapper {
	JpaMapeador() {
		getConfiguration().setFieldMatchingEnabled(true).setFieldAccessLevel(AccessLevel.PRIVATE);

		addConverter(new AbstractConverter<LoteJpa, Lote>() {
			@Override
			protected Lote convert(LoteJpa source) {
				return new Lote(new LoteId(source.id), source.numero, new SkuId(source.sku), source.validade,
						source.quantidade);
			}
		});
		addConverter(new AbstractConverter<Lote, LoteJpa>() {
			@Override
			protected LoteJpa convert(Lote source) {
				var jpa = new LoteJpa();
				jpa.id = source.getId().getValor();
				jpa.numero = source.getNumero();
				jpa.sku = source.getSku().getValor();
				jpa.validade = source.getValidade();
				jpa.quantidade = source.getQuantidade();
				return jpa;
			}
		});
	}

	@Override
	public <D> D map(Object source, Class<D> destinationType) {
		return source != null ? super.map(source, destinationType) : null;
	}
}
