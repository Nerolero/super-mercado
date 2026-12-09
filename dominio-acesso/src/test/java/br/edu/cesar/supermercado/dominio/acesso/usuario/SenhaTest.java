package br.edu.cesar.supermercado.dominio.acesso.usuario;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SenhaTest {
	@Test
	void senhaNaoGuardaOTexto() {
		var senha = Senha.criar("gerente123");
		assertFalse(senha.getHash().contains("gerente123"));
		assertTrue(senha.confere("gerente123"));
		assertFalse(senha.confere("gerente124"));
		assertFalse(senha.confere(null));
	}

	@Test
	void mesmaSenhaTemHashesDiferentesPorCausaDoSal() {
		assertNotEquals(Senha.criar("gerente123"), Senha.criar("gerente123"));
	}

	@Test
	void senhaReconstruidaDoBancoConfere() {
		var criada = Senha.criar("caixa123");
		var reconstruida = new Senha(criada.getHash(), criada.getSal());
		assertTrue(reconstruida.confere("caixa123"));
	}
}
