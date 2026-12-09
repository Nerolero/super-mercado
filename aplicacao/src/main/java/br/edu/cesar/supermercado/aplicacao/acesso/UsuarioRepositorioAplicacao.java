package br.edu.cesar.supermercado.aplicacao.acesso;

import java.util.List;

public interface UsuarioRepositorioAplicacao {
	List<UsuarioResumo> pesquisarResumos();

	boolean existeUsuario();
}
