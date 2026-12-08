package br.edu.cesar.supermercado.infraestrutura;

import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.context.annotation.Configuration;

/**
 * Inclui o pacote da infraestrutura nos pacotes de auto-configuração do Spring Boot, para as entidades JPA e os
 * repositórios Spring Data daqui serem encontrados (a classe principal fica em outro pacote). Pode ser repetida
 * por outros módulos sem conflito.
 */
@Configuration
@AutoConfigurationPackage
public class InfraestruturaConfiguracao {
}
