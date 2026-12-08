package br.edu.cesar.supermercado.dominio.acesso.usuario;

import static org.apache.commons.lang3.Validate.isTrue;
import static org.apache.commons.lang3.Validate.notBlank;
import static org.apache.commons.lang3.Validate.notNull;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Senha do usuário guardada só como hash PBKDF2 (HmacSHA256) com sal aleatório; o texto da senha nunca é
 * guardado. Java puro, sem framework.
 * INV-USUARIO-2 A senha tem ao menos {@value #TAMANHO_MINIMO} caracteres.
 */
public class Senha {
	public static final int TAMANHO_MINIMO = 6;
	private static final int ITERACOES = 65_536;
	private static final int BITS = 256;
	private static final SecureRandom ALEATORIO = new SecureRandom();

	private final String hash;
	private final String sal;

	/** Reconstrói a senha a partir do hash e do sal guardados (Base64). */
	public Senha(String hash, String sal) {
		notBlank(hash, "O hash da senha não pode ser vazio");
		notBlank(sal, "O sal da senha não pode ser vazio");
		this.hash = hash;
		this.sal = sal;
	}

	/** Cria a senha a partir do texto digitado pelo usuário. */
	public static Senha criar(String texto) {
		notNull(texto, "Informe a senha");
		isTrue(texto.length() >= TAMANHO_MINIMO, "A senha deve ter ao menos %d caracteres", TAMANHO_MINIMO);
		var sal = new byte[16];
		ALEATORIO.nextBytes(sal);
		var codificador = Base64.getEncoder();
		return new Senha(codificador.encodeToString(calcular(texto, sal)), codificador.encodeToString(sal));
	}

	public boolean confere(String texto) {
		if (texto == null) {
			return false;
		}
		var calculado = calcular(texto, Base64.getDecoder().decode(sal));
		return MessageDigest.isEqual(calculado, Base64.getDecoder().decode(hash));
	}

	private static byte[] calcular(String texto, byte[] sal) {
		try {
			var especificacao = new PBEKeySpec(texto.toCharArray(), sal, ITERACOES, BITS);
			return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(especificacao).getEncoded();
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("Não foi possível calcular o hash da senha", e);
		}
	}

	public String getHash() {
		return hash;
	}

	public String getSal() {
		return sal;
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof Senha outra && hash.equals(outra.hash) && sal.equals(outra.sal);
	}

	@Override
	public int hashCode() {
		return Objects.hash(hash, sal);
	}

	@Override
	public String toString() {
		return "******";
	}
}
