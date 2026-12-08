# Setup no Windows — Claude Code + repositório super-mercado (Luís)

Premissas: Windows 10/11, GitHub Desktop instalado, nada mais instalado. Editor: VS Code. Banco: H2 (sem Docker).

## 1. Instalar as ferramentas (uma vez)

Abra o **PowerShell** (menu Iniciar → "PowerShell"; o prompt começa com `PS C:\`).

**1.1 Veja o que já está instalado** (instale só o que faltar):

```powershell
git --version
java -version
echo $env:JAVA_HOME
code --version
claude --version
```

| Resultado | O que fazer |
|---|---|
| `git version 2.x` | Já tem Git: pule |
| `java -version` mostra **21** ou maior **e** `JAVA_HOME` vazio ou apontando para essa mesma versão | Já tem Java: pule |
| `java -version` mostra **8, 11 ou 17**, ou `JAVA_HOME` aponta para outra versão | Instale o JDK 21 e corrija o `JAVA_HOME` (passo 1.3) |
| `code --version` mostra uma versão | Já tem VS Code: pule |
| algum comando "não é reconhecido" | Instale aquele item |

**1.2 Instale o que faltou:**

```powershell
winget install Git.Git
winget install Microsoft.OpenJDK.21
winget install Microsoft.VisualStudioCode
irm https://claude.ai/install.ps1 | iex
```

Se você rodar `winget install` em algo que já existe: quando o programa foi instalado por um instalador normal, o winget o reconhece e só oferece atualizar, sem prejuízo. O risco é o **Java**: um JDK antigo instalado de outro jeito (zip, Oracle) não é reconhecido, e você fica com dois JDKs, e o Maven usa o que estiver no `JAVA_HOME`, que pode ser o antigo. Por isso o passo 1.3.

**1.3 Só se tiver mais de um Java:** depois de instalar o JDK 21, aponte o `JAVA_HOME` para ele (rode no PowerShell e depois feche e abra o terminal):

```powershell
$jdk = (Get-ChildItem "C:\Program Files\Microsoft\jdk-21*" | Select-Object -First 1).FullName
[Environment]::SetEnvironmentVariable("JAVA_HOME", $jdk, "User")
```

Se o `java -version` continuar mostrando a versão antiga, a pasta do Java antigo está antes no `PATH`: em "Editar as variáveis de ambiente do sistema", mova `%JAVA_HOME%\bin` (ou a pasta `...\jdk-21...\bin`) para o topo do `Path`.

- **Git for Windows**: o Claude Code usa o Git Bash para rodar comandos (sem ele, usa PowerShell, que funciona pior com Maven e scripts).
- **JDK 21**: Java para compilar e rodar o projeto.
- **Maven não precisa ser instalado**: o projeto terá o Maven Wrapper (`mvnw.cmd`), que baixa o Maven sozinho.
- **Docker não precisa**: o banco será H2 em arquivo, dentro do projeto. PostgreSQL com Docker (como no exemplo do professor) fica opcional para depois.

**1.4 Feche o PowerShell e abra outro.** Confira (Java deve mostrar 21):

```powershell
git --version
java -version
claude --version
claude doctor
```

Se `claude` não for reconhecido, reinicie o computador ou veja a página de problemas de instalação do Claude Code.

### Extensões do VS Code

Instale pela aba **Extensions** (Ctrl+Shift+X), buscando pelo nome.

| Extensão | Obrigatória? | Para quê |
|---|---|---|
| **Claude Code** (Anthropic) | Sim | Claude num painel do editor, com as alterações em diff para aceitar ou rejeitar. Mesmo login do plano Pro. Também dá para rodar `claude` no terminal integrado. |
| **Extension Pack for Java** (Microsoft) | Sim | Suporte à linguagem (Red Hat), debugger, executor de testes JUnit, Maven e gerenciador de projetos |
| **Spring Boot Extension Pack** | Sim | Rodar a aplicação com um clique (Spring Boot Dashboard) e completar o `application.properties` |
| **Cucumber** (oficial, CucumberOpen) | Sim | Sintaxe dos `.feature` e navegação do passo `Dado/Quando/Então` até o método Java |
| **Context Mapper** | Sim | Editar e validar o `lotetag.cml` e gerar os diagramas (mapa de contextos e agregados), requisito do professor |
| **Markdown Preview Mermaid Support** | Não | Ver o diagrama do mapa de contextos no preview do `dominio.md` |
| **Live Preview** (Microsoft) | Não | Abrir o `prototipo-lotes.html` dentro do VS Code enquanto desmembra as páginas |

Não precisa de GitLens (o Git é pelo GitHub Desktop), nem de extensões de Docker ou banco (o H2 tem console próprio no navegador).

Dicas:
- Abra no VS Code a **pasta raiz** `C:\dev\super-mercado`, não um módulo isolado, para a extensão Java reconhecer todos os módulos Maven.
- Na primeira abertura a extensão Java indexa o projeto por alguns minutos; é normal.
- Use o Claude Code **ou** pela extensão **ou** pelo terminal: duas sessões abertas ao mesmo tempo dividem o limite de uso.

## 2. Clonar o repositório (GitHub Desktop)

1. GitHub Desktop → **File → Clone repository** → `Nerolero/super-mercado`.
2. Pasta: **`C:\dev\super-mercado`**. Evite OneDrive, Área de Trabalho e caminhos com espaço ou acento: o Maven e o Java se confundem.
3. Crie um branch: **Branch → New branch** → `luis/refatoracao-dominio`.

## 3. Colocar a governança no repositório

1. Descompacte `super-mercado.zip` dentro de `C:\dev\super-mercado` e aceite substituir `docs\dominio.md`.
2. Salve esta conversa do Claude em `ia\2026-12-08-claude-governanca-e-dominio.md` (exigência do professor).
3. GitHub Desktop: confira os arquivos alterados → commit `docs: domínio consolidado e governança do Claude Code` → **Push origin**.
4. **Publish/Create Pull Request** e faça o merge na `main` logo, para William e Tomás já começarem do documento novo.

## 4. Abrir o Claude Code no projeto

GitHub Desktop → **Repository → Open in Command Prompt** (ou no VS Code: **Terminal → New Terminal**). Na pasta do projeto:

```powershell
claude
```

- Na primeira vez abre o navegador para login: entre com a conta do **plano Pro**.
- Ele pergunta se confia na pasta: confirme.
- **Acesso ao repositório:** o Claude Code trabalha nos arquivos da sua pasta local. Ele não precisa de permissão no GitHub; quem envia para o GitHub é você, pelo GitHub Desktop.
- A cada edição ou comando ele pede permissão. **Shift+Tab** alterna os modos: normal (pergunta tudo), aceitar edições automaticamente e **Plan mode** (só planeja, não altera nada).

## 5. Aplicar as mudanças (uma etapa por vez)

Fluxo de cada etapa: prompt em Plan mode → ler o plano → aprovar → conferir as mudanças no GitHub Desktop → commit → `/clear` no Claude Code antes da próxima etapa.

**Etapa A — limpeza do modelo antigo** (Plan mode)
> Read CLAUDE.md and docs/dominio.md. Plan the cleanup: list every file that still describes the old LoteTag model and what to do with each (delete, mark obsolete, or rewrite), and the changes needed in modelagem/lotetag.cml to match docs/dominio.md. Do not touch other people's .feature files except deleting compras, fornecedores and tarefas-recorrentes. Don't edit yet.

**Etapa B — esqueleto Maven** (Plan mode)
> Read docs/claude/architecture.md and docs/claude/decisions.md. Create the Maven multi-module skeleton following the professor's structure (pai, dominio-compartilhado, one dominio module per bounded context in docs/dominio.md, aplicacao, infraestrutura, apresentacao-backend, apresentacao-frontend), with Maven Wrapper, Java 21, H2 file database and Flyway. Only empty modules plus a Spring Boot main class and one passing test. Goal: `mvnw.cmd -q test` passes.

Faça o commit e **o merge na `main` antes de começar suas funcionalidades**: William e Tomás criam os branches deles a partir desse esqueleto, e assim ninguém cria um `pom.xml` diferente.

**Etapa C — suas funcionalidades** (um branch e uma sessão por funcionalidade: `luis/lotes`, `luis/produtos`, `luis/inventario`)
> Implement the feature "Gerenciar Lotes" following the workflow in CLAUDE.md: CML first, then the .feature (ask me for concrete examples), then domain until green, then JPA, REST and the static page. Ask before any open decision.

## 6. Economia de uso (plano Pro)
- Uma funcionalidade por sessão; `/clear` entre etapas.
- Plan mode antes de mudanças grandes.
- Respostas curtas: peça "only list conflicts", "no recap".
- Se o limite acabar, espere a renovação; o estado fica salvo no repositório e em `docs/claude/decisions.md`.

Fonte da instalação: documentação oficial do Claude Code, página "Advanced setup" (code.claude.com/docs/en/setup).
