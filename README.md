# Supermercado Cooperado (EDR)

Sistema para uma loja participante de uma cooperativa de supermercados. Todo o abastecimento vem do CD da cooperativa.
Usuários: Gerente e Operador de Caixa. O diferencial é o Motor EDR (Gatilho → Condição → Consequência) sobre lotes rastreados (FEFO e recall).

| Caminho | Conteúdo | Exigência do professor |
|---|---|---|
| `docs/dominio.md` | **Fonte única do domínio**: visão, subdomínios, mapa de contextos, linguagem onipresente, funcionalidades, distribuição | Descrição do domínio com linguagem onipresente |
| `modelagem/lotetag.cml` | Subdomínios, contextos, agregados e mapa de contextos | Modelo no Context Mapper |
| `src/test/resources/features/` | Cenários BDD em português (cada dono reescreve os seus a partir de `docs/dominio.md`) | Cenários BDD |
| `docs/padroes.md` | Padrões de projeto por funcionalidade | 4 ou mais padrões de projeto |
| `docs/arquitetura.md` | Módulos, regra de dependência, contratos entre pessoas | Arquitetura limpa |
| `docs/decisoes.md` | Registro de decisões do grupo | — |
| `prototipo/` | Protótipo navegável (ainda do modelo antigo) | Protótipo de alta fidelidade |
| `ia/` | Interações com IA, com data no nome | Declaração de uso de IA |

Obsoletos (modelo antigo LoteTag): `docs/mapa-historias.*`, `prototipo/`, `lotes.feature`, `produtos.feature` e os `.feature` ainda não reescritos.
