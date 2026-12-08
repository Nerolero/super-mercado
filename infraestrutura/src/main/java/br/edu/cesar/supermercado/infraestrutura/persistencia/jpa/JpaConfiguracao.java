package br.edu.cesar.supermercado.infraestrutura.persistencia.jpa;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** A aplicação Spring fica em apresentacao; as entidades e repositórios JPA ficam neste pacote. */
@Configuration
@EntityScan
@EnableJpaRepositories
class JpaConfiguracao {
}
