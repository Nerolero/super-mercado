# L3 — DDD tactical level (rules only)

## Building blocks
- **Entity**: identity immutable for its whole life; other attributes may change. ID modeled as a VO (`CategoriaId`, `Cpf`).
- **Value Object**: domain concept with no identity, immutable, equality by value (CPF, Telefone, Endereço).
- **Aggregate**: cohesive group with ONE root. Outside objects reference only the root, by ID. Read/write the whole aggregate; change only through the root. Never link a class transitively to everything (anti-pattern).
- **Service**: only for behavior that fits no entity/VO. Anemic model (data-only classes changed by others) is an anti-pattern.
- **Repository**: save/get/remove whole aggregates + queries by condition.
- Events, Factories, Modules: named in L3; rules come from L5.

## Associations
- 1:1 composition: attribute of the "part" type in the "whole", named in the ubiquitous language.
- To-many: avoid bidirectional (anti-pattern). Keep the navigation that matters to the business; if none, navigate many → one. Inverse via repository query. Re-check cardinality inside each bounded context.

## CML syntax (Context Mapper) used in the course
```
Domain Empresa {}
BoundedContext Empresa implements Empresa {
  Aggregate PlanoTrabalho {
    Entity PlanoTrabalho {
      aggregateRoot
      -PlanoTrabalhoId id key
      -Cpf profissional               // other aggregate by ID
      Date mesAno
      -List<ItemPlanoTrabalho> itens
      // INV-PLANO-1: soma dos percentuais = 100 | reject: "A soma dos percentuais deve ser 100"
      def validarPercentual();
      Repository PlanoTrabalhoRepositorio {
        salvar(@PlanoTrabalho plano);
        @PlanoTrabalho obter(@PlanoTrabalhoId id);
      }
    }
    ValueObject ItemPlanoTrabalho { -AtividadeId atividade  BigDecimal percentual }
    ValueObject PlanoTrabalhoId { String codigo }
  }
}
```
`-` = reference to a domain type, `key` = identity, `nullable` = optional, `def` = behavior, `@T` = type in signatures. Hierarchies: child holds `-CategoriaId pai nullable`.

## Checklist
- [ ] One explicit `aggregateRoot` per aggregate; IDs as VOs
- [ ] Cross-aggregate references by ID only; no bidirectional links
- [ ] Behavior in entities/VOs; services justified (D20)
- [ ] One repository per root, with queries replacing removed navigations
- [ ] Every rule has `INV-` ID + rejection message
