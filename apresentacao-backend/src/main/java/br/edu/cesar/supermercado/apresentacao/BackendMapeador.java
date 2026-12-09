package br.edu.cesar.supermercado.apresentacao;

import org.modelmapper.AbstractConverter;
import org.modelmapper.MappingException;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import br.edu.cesar.supermercado.dominio.catalogo.categoria.CategoriaId;
import br.edu.cesar.supermercado.dominio.catalogo.sku.Cest;
import br.edu.cesar.supermercado.dominio.compartilhado.Gtin;
import br.edu.cesar.supermercado.dominio.catalogo.sku.Ncm;
import br.edu.cesar.supermercado.dominio.catalogo.tag.TagId;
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
		addConverter(new AbstractConverter<String, Gtin>() {
			@Override
			protected Gtin convert(String source) {
				return new Gtin(source);
			}
		});
		addConverter(new AbstractConverter<String, Ncm>() {
			@Override
			protected Ncm convert(String source) {
				return new Ncm(source);
			}
		});
		// O CEST é opcional (D76): campo vazio no formulário = sem CEST
		addConverter(new AbstractConverter<String, Cest>() {
			@Override
			protected Cest convert(String source) {
				return source.isBlank() ? null : new Cest(source);
			}
		});
		addConverter(new AbstractConverter<String, CategoriaId>() {
			@Override
			protected CategoriaId convert(String source) {
				return new CategoriaId(source);
			}
		});
		addConverter(new AbstractConverter<String, TagId>() {
			@Override
			protected TagId convert(String source) {
				return new TagId(source);
			}
		});
	}

	@Override
	public <D> D map(Object source, Class<D> destinationType) {
		if (source == null) {
			return null;
		}
		try {
			return super.map(source, destinationType);
		} catch (MappingException e) {
			// O ModelMapper embrulha a recusa do VO; devolve a exceção do domínio para virar HTTP 400 com a mensagem
			if (e.getCause() instanceof RuntimeException recusa) {
				throw recusa;
			}
			throw e;
		}
	}
}
