# language: pt
Funcionalidade: Autenticação e Perfis
  Cada usuário entra com login e senha e recebe o seu perfil: o Gerente acessa tudo; o Operador de
  Caixa só acessa o PDV. O Gerente cadastra os usuários, muda nome e perfil, redefine a senha e
  inativa quem saiu da loja (usuário não é excluído). A loja tem sempre ao menos um gerente ativo.

  Contexto:
    Dado que existem os usuários:
      | id     | login   | nome       | perfil  | senha      | situação |
      | U-0001 | gerente | Ana Souza  | GERENTE | gerente123 | ATIVO    |
      | U-0002 | caixa1  | Bruno Lima | CAIXA   | caixa123   | ATIVO    |
      | U-0003 | caixa2  | Carla Dias | CAIXA   | caixa456   | INATIVO  |

  Esquema do Cenário: Entrar com login e senha
    Quando o usuário entra com o login "<login>" e a senha "<senha>"
    Então o usuário entra como "<nome>" com o perfil "<perfil>"

    Exemplos:
      | login   | senha      | nome       | perfil  |
      | gerente | gerente123 | Ana Souza  | GERENTE |
      | CAIXA1  | caixa123   | Bruno Lima | CAIXA   |

  Esquema do Cenário: Login ou senha errados não entram
    Quando o usuário entra com o login "<login>" e a senha "<senha>"
    Então o acesso é recusado com a mensagem "Login ou senha inválidos"

    Exemplos:
      | login   | senha    |
      | caixa1  | caixa999 |
      | caixa9  | caixa123 |
      |         | caixa123 |

  Cenário: Usuário inativo não entra
    Quando o usuário entra com o login "caixa2" e a senha "caixa456"
    Então o acesso é recusado com a mensagem "Usuário inativo"

  Cenário: Gerente cadastra um operador de caixa
    Quando o gerente cadastra o usuário "U-0004" com o login "caixa3", o nome "Diego Alves", o perfil "CAIXA" e a senha "caixa789"
    Então o usuário "U-0004" fica ativo com o perfil "CAIXA"
    E o usuário entra com o login "caixa3" e a senha "caixa789"
    E o usuário entra como "Diego Alves" com o perfil "CAIXA"

  Cenário: O login é único
    Quando o gerente cadastra o usuário "U-0004" com o login "Caixa1", o nome "Diego Alves", o perfil "CAIXA" e a senha "caixa789"
    Então o acesso é recusado com a mensagem "Já existe um usuário com este login"

  Cenário: Senha curta é recusada
    Quando o gerente cadastra o usuário "U-0004" com o login "caixa3", o nome "Diego Alves", o perfil "CAIXA" e a senha "12345"
    Então o acesso é recusado com a mensagem "A senha deve ter ao menos 6 caracteres"

  Cenário: Gerente promove um operador de caixa
    Quando o gerente muda o usuário "U-0002" para o nome "Bruno Lima" e o perfil "GERENTE"
    Então o usuário "U-0002" fica ativo com o perfil "GERENTE"

  Cenário: O último gerente ativo não é inativado
    Quando o gerente inativa o usuário "U-0001"
    Então o acesso é recusado com a mensagem "A loja precisa de ao menos um gerente ativo"

  Cenário: O último gerente ativo não perde o perfil
    Quando o gerente muda o usuário "U-0001" para o nome "Ana Souza" e o perfil "CAIXA"
    Então o acesso é recusado com a mensagem "A loja precisa de ao menos um gerente ativo"

  Cenário: Inativar e reativar um operador de caixa
    Quando o gerente inativa o usuário "U-0002"
    E o usuário entra com o login "caixa1" e a senha "caixa123"
    Então o acesso é recusado com a mensagem "Usuário inativo"
    Quando o gerente reativa o usuário "U-0002"
    E o usuário entra com o login "caixa1" e a senha "caixa123"
    Então o usuário entra como "Bruno Lima" com o perfil "CAIXA"

  Cenário: Gerente redefine a senha
    Quando o gerente redefine a senha do usuário "U-0002" para "novaSenha1"
    E o usuário entra com o login "caixa1" e a senha "caixa123"
    Então o acesso é recusado com a mensagem "Login ou senha inválidos"
    Quando o usuário entra com o login "caixa1" e a senha "novaSenha1"
    Então o usuário entra como "Bruno Lima" com o perfil "CAIXA"
