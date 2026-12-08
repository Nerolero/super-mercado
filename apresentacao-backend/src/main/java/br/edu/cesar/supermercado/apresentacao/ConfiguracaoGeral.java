package br.edu.cesar.supermercado.apresentacao;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Beans comuns a todos os contextos: um único relógio injetado (D17/D49). */
@Configuration
class ConfiguracaoGeral {
	@Bean
	Clock relogio() {
		return Clock.systemDefaultZone();
	}
}
