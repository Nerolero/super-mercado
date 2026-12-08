package br.edu.cesar.supermercado.apresentacao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "br.edu.cesar.supermercado")
public class BackendAplicacao {
	public static void main(String[] args) {
		SpringApplication.run(BackendAplicacao.class, args);
	}
}
