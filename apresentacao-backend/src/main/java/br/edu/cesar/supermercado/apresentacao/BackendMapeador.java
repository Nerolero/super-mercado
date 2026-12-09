package br.edu.cesar.supermercado.apresentacao;

import org.modelmapper.AbstractConverter;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import br.edu.cesar.supermercado.dominio.compartilhado.LoteId;
import br.edu.cesar.supermercado.dominio.compartilhado.SkuId;

/** Converte os primitivos que chegam na API em ids e VOs do domínio (L12). */
@Component
public class BackendMapeador extends ModelMapper {
	BackendMapeador() {
		addConverter(new AbstractConverter<String, SkuId>() {
			@Override
			protected SkuId convert(String source) {
				return new SkuId(source);
			}
		});
		addConverter(new AbstractConverter<String, LoteId>() {
			@Override
			protected LoteId convert(String source) {
				return new LoteId(source);
			}
		});
	}

	@Override
	public <D> D map(Object source, Class<D> destinationType) {
		return source != null ? super.map(source, destinationType) : null;
	}
}
