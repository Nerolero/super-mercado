# Super Mercado - Gerenciamento de Supermercado

Projeto baseado em **DDD + Clean Architecture + Spring Boot**, organizado como **monólito modular Maven**.

## Domínios (Bounded Contexts)

- `super-dominio-produtos`
- `super-dominio-estoque`
- `super-dominio-fornecedores`
- `super-dominio-promocao`
- `super-dominio-administrativo`
- `super-dominio-relatorio`

## Módulos de suporte

- `super-pai` — Parent com Spring Boot 3.5.x
- `super-comum` — Shared Kernel (Value Objects, exceções base)
- `super-aplicacao` — Application Services / Use Cases
- `super-infraestrutura` — JPA, mensageria, config
- `super-apresentacao` — Controllers REST, OpenAPI

## Build

```bash
mvn clean install
```

## Execução

```bash
mvn -pl super-apresentacao spring-boot:run
```