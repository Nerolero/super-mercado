# language: pt
Funcionalidade: Gerenciar categorias
  Cada produto pertence a uma só categoria. A categoria agrupa os produtos que
  recebem as mesmas tarefas recorrentes.

  Cenário: Criar categoria
    Quando o gerente cria a categoria "Hortifrúti" com descrição "Frutas, legumes e verduras"
    Então a categoria "Hortifrúti" fica cadastrada

  Cenário: Recusar nome repetido
    Dado que existe a categoria "Laticínios"
    Quando o gerente cria a categoria "Laticínios" com descrição "Leite e derivados"
    Então a operação é recusada com a mensagem "Já existe uma categoria com este nome"

  Cenário: Não excluir categoria com produtos
    Dado que existe a categoria "Laticínios"
    E que existe o produto "Leite Integral 1L" com código "7891000100103" na categoria "Laticínios"
    Quando o gerente tenta excluir a categoria "Laticínios"
    Então a operação é recusada com a mensagem "Categoria com produtos não pode ser excluída"

  Cenário: Produto pertence a uma só categoria
    Dado que existe a categoria "Laticínios"
    E que existe a categoria "Grãos"
    E que existe o produto "Leite Integral 1L" com código "7891000100103" na categoria "Laticínios"
    Quando o gerente muda a categoria do produto "Leite Integral 1L" para "Grãos"
    Então o produto "Leite Integral 1L" pertence somente à categoria "Grãos"
