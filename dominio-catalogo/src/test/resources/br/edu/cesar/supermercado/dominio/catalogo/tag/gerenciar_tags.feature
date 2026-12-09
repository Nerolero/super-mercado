# language: pt
Funcionalidade: Gerenciar tags
  O gerente cria tags customizadas para rotular os SKUs (ex.: ALTO_LUCRO) e as usa nas condições
  das Regras EDR. As tags base (ex.: PERECIVEL) são do sistema: não podem ser editadas nem apagadas.
  O nome da tag é o seu id e não muda depois de criada; editar altera a descrição.

  Contexto:
    Dado que existem as tags:
      | nome      | descricao                     | base |
      | PERECIVEL | Produto com validade curta    | sim  |
      | ALTO_GIRO | Produto que vende muito rápido | sim  |

  Cenário: Criar uma tag customizada
    Quando o gerente cria a tag "ALTO_LUCRO" com a descrição "Margem acima da média"
    Então a tag "ALTO_LUCRO" existe com a descrição "Margem acima da média" e base "não"

  Esquema do Cenário: Criação recusada
    Quando o gerente cria a tag "<nome>" com a descrição "<descricao>"
    Então a ação na tag é recusada com a mensagem "<mensagem>"

    Exemplos:
      | nome         | descricao     | mensagem                                                                    |
      | PERECIVEL    | Outra         | Já existe uma tag com este nome                                             |
      |              | Sem nome      | O nome da tag não pode ser vazio                                            |
      | alto lucro   | Minúsculas    | O nome da tag deve ter até 30 letras maiúsculas, números ou _ (ex.: ALTO_LUCRO) |
      | PROMO_LOCAL  |               | A descrição da tag não pode ser vazia                                       |

  Cenário: Editar a descrição de uma tag customizada
    Dado que o gerente criou a tag "PROMO_LOCAL" com a descrição "Promoção da loja"
    Quando o gerente edita a tag "PROMO_LOCAL" para a descrição "Promoção só desta loja"
    Então a tag "PROMO_LOCAL" existe com a descrição "Promoção só desta loja" e base "não"

  Cenário: Apagar uma tag customizada
    Dado que o gerente criou a tag "PROMO_LOCAL" com a descrição "Promoção da loja"
    Quando o gerente apaga a tag "PROMO_LOCAL"
    Então a tag "PROMO_LOCAL" não existe

  Cenário: Tag base não pode ser editada
    Quando o gerente edita a tag "PERECIVEL" para a descrição "Qualquer"
    Então a ação na tag é recusada com a mensagem "Tag base não pode ser editada"
    E a tag "PERECIVEL" existe com a descrição "Produto com validade curta" e base "sim"

  Cenário: Tag base não pode ser apagada
    Quando o gerente apaga a tag "PERECIVEL"
    Então a ação na tag é recusada com a mensagem "Tag base não pode ser apagada"
    E a tag "PERECIVEL" existe com a descrição "Produto com validade curta" e base "sim"

  Cenário: Tag usada por produto não pode ser apagada
    Dado que o gerente criou a tag "PROMO_LOCAL" com a descrição "Promoção da loja"
    E que o produto com GTIN "7891000100103" usa a tag "PROMO_LOCAL"
    Quando o gerente apaga a tag "PROMO_LOCAL"
    Então a ação na tag é recusada com a mensagem "Tag usada por produto não pode ser apagada"
    E a tag "PROMO_LOCAL" existe com a descrição "Promoção da loja" e base "não"
