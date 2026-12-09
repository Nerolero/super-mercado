# 2026-12-08 — Claude Code (Opus 5.5): Gerenciar Produtos de ponta a ponta

Pedido (Luís): implementar "Gerenciar Produtos" no `dominio-catalogo` com as mesmas regras de Gerenciar Lotes: cadastrar SKU
(GTIN com dígito verificador GS1, descrição, NCM, CEST, unidade, categoria da lista fixa, tags por `TagId`, preço de venda),
editar, inativar em vez de excluir. Sem importação de XML e sem consulta ao CCG (P5). Reescrever o antigo `produtos.feature`.

## Perguntas feitas pela IA e respostas de Luís (docs/decisoes.md D75–D79)
- Mensagens de recusa propostas pela IA → aprovadas.
- O GTIN pode ser editado? → não, é fixo depois do cadastro. O `SkuId` é o próprio GTIN (como o Livro/Isbn do professor).
- SKU inativo → não é editado; inativar duas vezes é recusado; incluir o comando reativar (cenário + endpoint).
- CEST → opcional, 7 dígitos se informado; NCM obrigatório; só dígitos.
- Tags → o SKU guarda a lista de `TagId` sem verificar existência; `TagId` em `dominio.catalogo.tag` (William cria o agregado).
- Categorias → LATICINIOS, GRAOS, CONGELADOS, HORTIFRUTI, LIMPEZA, BEBIDAS (V102); "BRINQUEDOS" no cenário de categoria inexistente.
- GTIN-8, -12, -13 e -14 aceitos.
- Os cenários foram mostrados a Luís antes da automação e o plano foi aprovado.

## O que foi feito
1. CML: agregado Skus com INV-SKU-1..8 e mensagens, `editar/inativar/reativar`, serviço `SkuServico`, repositório só `salvar/obter`.
2. `gerenciar_produtos.feature` (12 cenários, 22 exemplos) em `catalogo/sku`; o antigo `features/produtos.feature` foi removido. RED confirmado (14 falhas de asserção com o esqueleto sem regras).
3. Domínio: VOs `Gtin` (GS1 mod 10), `Ncm`, `Cest`, `CategoriaId`, `TagId`; `Sku`, `Categoria`, `SkuServico`; `GtinTest`. GREEN.
4. Aplicação: `SkuServicoAplicacao` (comandos `@Transactional` + consultas), `SkuResumo`, `CategoriaServicoAplicacao`, `CategoriaResumo`.
5. Infra: `SkuJpa` (`@Embeddable` NCM/CEST, `@ManyToOne` categoria, `@ElementCollection` + `@OrderColumn` tags), `CategoriaJpa`, conversores no `JpaMapeador`, `V102__CATEGORIA.sql`, `V103__SKU.sql`.
6. REST: `backend/sku` (`pesquisa`, `criacao`, `cadastrar`, `{id}/edicao`, `{id}/salvar`, `{id}/inativar`, `{id}/reativar`), `CatalogoConfiguracao`, conversores no `BackendMapeador` (que agora devolve a exceção do domínio em vez do `MappingException` do ModelMapper); `SkuControladorTest`.
7. Tela: `produtos.html` + `js/produtos.js` (p03 lista com filtros; p04n/p04 formulário com Inativar/Reativar).

Verificação: `mvnw test` verde no projeto todo (Lotes e Inventário intactos); aplicação empacotada executada com H2 em memória e endpoints conferidos.
