package br.edu.cesar.supermercado.apresentacao.acesso;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import br.edu.cesar.supermercado.aplicacao.acesso.UsuarioRepositorioAplicacao;
import br.edu.cesar.supermercado.aplicacao.acesso.UsuarioServicoAplicacao;
import br.edu.cesar.supermercado.dominio.acesso.usuario.UsuarioRepositorio;
import br.edu.cesar.supermercado.dominio.acesso.usuario.UsuarioServico;

/** Monta o contexto Acesso (Tomás) e cria o primeiro gerente quando o banco está vazio. */
@Configuration
@PropertySource("classpath:acesso.properties")
class AcessoConfiguracao {
	@Bean
	UsuarioServico usuarioServico(UsuarioRepositorio repositorio) {
		return new UsuarioServico(repositorio);
	}

	@Bean
	UsuarioServicoAplicacao usuarioServicoAplicacao(UsuarioServico servico, UsuarioRepositorioAplicacao repositorio) {
		return new UsuarioServicoAplicacao(servico, repositorio);
	}

	@Bean
	ApplicationRunner gerenteInicial(UsuarioServicoAplicacao servico,
			@Value("${acesso.gerente-inicial.login}") String login, @Value("${acesso.gerente-inicial.nome}") String nome,
			@Value("${acesso.gerente-inicial.senha}") String senha) {
		return argumentos -> servico.garantirGerenteInicial(login, nome, senha);
	}
}
