# LoteTag — artefatos de modelagem e protótipo

Gestão de lotes e validade para uma loja associada a uma cooperativa de supermercados (compras aos CDs da cooperativa),
com dois usuários: Gerente e Caixa.

| Pasta | Conteúdo | Exigência do professor |
|---|---|---|
| `docs/glossario.md` | Linguagem onipresente, por subdomínio | Descrição do domínio com linguagem onipresente |
| `docs/dominio.md` | Descrição do domínio: subdomínios e fluxos | Descrição do domínio |
| `docs/mapa-historias.pdf` (e `.html`) | Personas Gerente e Caixa, 7 atividades, 36 histórias, 3 releases | Mapa da história do usuário |
| `prototipo/` | Protótipo navegável (`prototipo-lotes.html`) e PDF com todas as telas | Protótipo de alta fidelidade |
| `modelagem/lotetag.cml` | Subdomínios, 3 contextos, agregados e mapa de contextos | Modelo no Context Mapper |
| `src/test/resources/features/` | 10 arquivos `.feature` em português, 59 cenários | Cenários BDD |
| `docs/padroes.md` | 4 padrões (+ Iterator de reserva), com classe e justificativa | 4 ou mais padrões de projeto |
| `docs/arquitetura.md` | Módulos, regra de dependência, contratos entre pessoas, convenções | Arquitetura limpa |
| `docs/decisoes.md` | 32 decisões, com o que está a confirmar e o que ficou fora do escopo | — |
| `referencia-dominio/` | Código de referência das regras de negócio (não é o projeto oficial) | — |
| `ia/` | Onde salvar as interações com IA | Declaração de uso de IA |

Protótipo: abrir `prototipo/prototipo-lotes.html` no navegador. Na tela de login, escolher "Entrar como Gerente" ou
"Entrar como Caixa". Os botões "Mostrar regras" e "Mostrar validações" exibem as regras de negócio e as mensagens de erro.

Pendências do grupo: abrir o `.cml` no Context Mapper e gerar os diagramas; automatizar os cenários no projeto oficial
(back-end); salvar as interações com IA em `ia/`; confirmar com o professor as decisões marcadas como "a confirmar".
