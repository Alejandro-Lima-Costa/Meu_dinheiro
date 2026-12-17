# Meu Dinheiro (Java 21 + Spring Boot)

Projeto completo de **controle financeiro mensal** desenvolvido em **Java 21** com **Spring Boot**, com interface web (Thymeleaf) e API REST simples. O projeto foi estruturado para ser fácil de rodar localmente e para demonstrar conceitos de **Programação Orientada a Objetos (POO)** em um trabalho acadêmico.

## 1. Objetivo do sistema

O **Meu Dinheiro** é um gerenciador financeiro mensal que ajuda o usuário a organizar sua vida financeira, permitindo acompanhar receitas, despesas, saldo e orçamento por categoria, além de simular conexão bancária e controle de bloqueio/segurança da aplicação.

## 2. Funcionalidades

- **Autenticação de usuários**
  - Cadastro com nome, e-mail, senha e confirmação
  - Senha armazenada como hash BCrypt
  - Verificação de e-mail por código de 6 dígitos (expiração, limite de tentativas e reenvio)
  - Login por e-mail, mostrar/ocultar senha, logout e proteção das telas do sistema
  - Recuperação de senha em 3 etapas (e-mail → código → nova senha)
  - Envio real por SMTP ou caixa de demonstração local (`/email-demo`)
- **Visão geral mensal (dashboard)**
  - Resumo de receitas do mês
  - Resumo de despesas do mês
  - Saldo do mês
  - Saldo geral acumulado
  - Lista de transações do mês
  - Acompanhamento visual do orçamento (percentual utilizado e saldo restante)
- **Transações (receitas e despesas)**
  - Cadastro de transação (receita ou despesa)
  - Listagem de transações
  - Filtro/consulta por mês, categoria e tipo
  - Remoção de transação
- **Orçamento mensal**
  - Definição de limite/meta por mês e categoria
  - Acompanhamento do gasto por categoria
  - Exibição de percentual utilizado, saldo restante e status (dentro do limite/estourado)
- **Conexão bancária (simulação)**
  - Cadastro de conta bancária
  - Conectar / desconectar conta
  - Sincronizar conta (simulação com atualização de status e horário)
  - Remoção de conta
- **Segurança e bloqueio**
  - Alternar estado bloqueado/desbloqueado da aplicação
  - Configurações de proteção por senha/PIN e alerta de gastos
  - Quando bloqueada, a aplicação impede cadastro/remoção de transações e alterações de orçamento
- **API REST (bônus)**
  - Endpoints para resumo, transações e orçamentos (`/api/...`)

## 3. Stack utilizada

- **Java 21**
- **Spring Boot 3.3.5**
  - Spring Web
  - Spring Data JPA
  - Bean Validation
  - Thymeleaf
  - Spring Security (autenticação/proteção das rotas)
  - Spring Mail (envio de códigos por SMTP)
- **Banco de dados:** PostgreSQL (padrão) — com opção de fallback H2
- **Maven** (build/execução)

## 4. Como executar (passo a passo)

### Pré-requisitos
- **Java 21** instalado (`java -version`)
- **Maven 3.9+** instalado (`mvn -v`)
- **PostgreSQL** instalado e rodando (padrão do projeto)

### 4.1 Preparar o banco PostgreSQL (uma vez)
Crie o banco `meudinheiro` (exemplo via `psql`):

```sql
CREATE DATABASE meudinheiro;
```

> As credenciais padrão do projeto são `postgres` / `postgres` em `localhost:5432` (veja `.env.example`). Ajuste o `.env` se o seu PostgreSQL usar outras credenciais.

### 4.2 Comandos (Windows / PowerShell)
No diretório do projeto:

```powershell
# 1) Entrar na pasta do projeto
cd "C:\Users\rando\Documents\Projeto Padrão"

# 2) (Opcional) carregar variáveis do .env na sessão atual do PowerShell
Get-Content .env | ForEach-Object {
  if ($_ -match '^\s*([^#=]+)=(.*)$') { [Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), 'Process') }
}

# 3) Compilar
mvn clean package

# 4) Rodar a aplicação
mvn spring-boot:run
```

Alternativa (executar o JAR gerado):

```powershell
mvn clean package -DskipTests
java -jar target/meu-dinheiro-1.0.0.jar
```

> **Observação (Windows):** se o projeto estiver em um caminho com caracteres acentuados e o `mvn spring-boot:run` falhar com `ClassNotFoundException` por problema de encoding do classpath, execute pelo JAR (`java -jar target/meu-dinheiro-1.0.0.jar`) ou mova a pasta para um caminho sem acentos. O código e a compilação permanecem válidos.

### Acessar no navegador
- Aplicação (interface web): **http://localhost:8080**

### Como parar
- Pressione `Ctrl + C` no terminal onde a aplicação estiver rodando.

## 5. Configuração por variáveis de ambiente (.env)

O projeto inclui:
- `.env.example` (**versionado**) — modelo com as chaves de configuração
- `.env` (**não versionado**, ignorado pelo `.gitignore`) — configuração local

O `application.properties` já possui **valores padrão**, então o projeto roda mesmo sem carregar `.env` (desde que o PostgreSQL local esteja compatível com os defaults). As variáveis (quando definidas no ambiente) sobrescrevem os padrões:

| Variável | Padrão | Descrição |
|---|---|---|
| `SERVER_PORT` | `8080` | Porta HTTP da aplicação |
| `DB_URL` | `jdbc:postgresql://localhost:5432/meudinheiro` | URL JDBC do banco |
| `DB_DRIVER` | `org.postgresql.Driver` | Driver JDBC |
| `DB_USERNAME` | `postgres` | Usuário do banco |
| `DB_PASSWORD` | `postgres` | Senha do banco |
| `JPA_DDL_AUTO` | `update` | Estratégia DDL do Hibernate |
| `JPA_SHOW_SQL` | `false` | Exibe SQL no log |
| `APP_MAIL_SMTP_ENABLED` | `false` | `true` envia e-mails por SMTP; `false` usa a caixa demo |
| `MAIL_HOST` | `localhost` | Servidor SMTP |
| `MAIL_PORT` | `587` | Porta SMTP |
| `MAIL_USERNAME` | vazio | Usuário SMTP |
| `MAIL_PASSWORD` | vazio | Senha/senha de app SMTP |
| `APP_MAIL_FROM` | `meudinheiro@local` | Remetente dos e-mails |
| `APP_MAIL_SMTP_AUTH` | `false` | Autenticação SMTP |
| `APP_MAIL_STARTTLS` | `true` | STARTTLS SMTP |
| `APP_AUTH_CODIGO_MINUTOS` | `10` | Validade do código de verificação |
| `APP_AUTH_RESET_MINUTOS` | `15` | Validade do código de recuperação |

> O Spring Boot não carrega automaticamente arquivos `.env`; por isso o `application.properties` usa a sintaxe `${VAR:default}`. Para usar o `.env`, exporte/carregue as variáveis no terminal antes de executar (comando de exemplo na seção 4).

## 6. Dados iniciais (seed) para demonstração

Ao iniciar, a aplicação carrega automaticamente dados de exemplo (se o banco estiver vazio), incluindo:
- receitas e despesas do mês atual e do mês anterior
- orçamentos por categoria
- contas bancárias (uma conectada/sincronizada e outra desconectada)
- configuração de segurança

Isso facilita a gravação do vídeo e a apresentação do trabalho. Implementação: `config/DadosIniciaisConfig.java` (CommandLineRunner).

## 7. Onde os conceitos de POO estão aplicados (nomes reais do projeto)

### 7.1 Classes e Objetos
- **Classes de domínio (entidades/objetos de negócio):**
  - `domain/MovimentacaoFinanceira` (classe base abstrata)
  - `domain/Receita` e `domain/Despesa` (especializações concretas)
  - `domain/OrcamentoMensal`
  - `domain/ContaBancaria`
  - `domain/SegurancaConfig`
- **Classes de serviço (regras/orquestração):**
  - `service/FinanceiroService`
  - `service/OrcamentoService`
  - `service/ContaBancariaService`
  - `service/SegurancaService`
  - `service/ResumoFinanceiroServiceImpl`
- **Controllers (camada web/API):** `controller/DashboardController`, `controller/TransacaoController`, `controller/OrcamentoController`, `controller/ContaBancariaController`, `controller/SegurancaController`, `controller/ApiController`, `controller/GlobalExceptionHandler`
- **Repositórios (persistência):** `repository/MovimentacaoFinanceiraRepository`, `repository/OrcamentoMensalRepository`, `repository/ContaBancariaRepository`, `repository/SegurancaConfigRepository`

**Objetos** são instanciados em tempo de execução (ex.: no seed `config/DadosIniciaisConfig` cria objetos `Receita`, `Despesa`, `OrcamentoMensal`, `ContaBancaria` e `SegurancaConfig` e os salva no banco; os serviços também criam objetos de domínio ao registrar transações/contas).

### 7.2 Encapsulamento
- Atributos das classes de domínio são **`private`** (com acesso controlado por getters/setters).
- **Validações/regras dentro das classes** (estado consistente):
  - `MovimentacaoFinanceira.setValor(...)` impede valor nulo/menor ou igual a zero.
  - `OrcamentoMensal.setLimite(...)` valida o limite; métodos `calcularPercentualUtilizado(...)`, `calcularSaldoRestante(...)` e `estourado(...)` encapsulam as regras de orçamento.
  - `ContaBancaria` controla o próprio estado com métodos `conectar()`, `sincronizar()`, `desconectar()` e impede sincronizar conta desconectada (lança `IllegalStateException`).
  - `SegurancaConfig` controla o estado de bloqueio com `bloquear()`, `desbloquear()` e `alternarBloqueio()` (o atributo `bloqueado` não é alterado livremente por regra externa).

### 7.3 Herança
- `MovimentacaoFinanceira` é uma **classe abstrata base** (anotada com `@Entity` + `@Inheritance(SINGLE_TABLE)`).
- `Receita` e `Despesa` **herdam** de `MovimentacaoFinanceira`.
- O JPA diferencia as subclasses pela coluna discriminadora `tipo_movimentacao` (`RECEITA` / `DESPESA`).

### 7.4 Polimorfismo
- O método abstrato `impactoNoSaldo()` (definido na base/contrato) é sobrescrito de formas diferentes:
  - `Receita.impactoNoSaldo()` retorna o valor **positivo** (soma no saldo).
  - `Despesa.impactoNoSaldo()` retorna o valor **negativo** (subtrai do saldo).
- `ResumoFinanceiroServiceImpl.calcularSaldo(...)` percorre uma lista de `MovimentacaoFinanceira` e chama `impactoNoSaldo()` sem precisar saber se o objeto é `Receita` ou `Despesa` (**polimorfismo em tempo de execução**).
- Também há polimorfismo em `getTipo()` e `getDescricaoDetalhada()` (sobrescritos nas subclasses).

### 7.5 Abstração e Interfaces (baixo acoplamento)
- **Interface `domain/ImpactoFinanceiro`** define o contrato de impacto financeiro (`impactoNoSaldo()`, `getTipo()`).
- **Interface `service/ResumoFinanceiroService`** define o contrato de cálculo de resumo (`calcularTotalReceitas`, `calcularTotalDespesas`, `calcularSaldo`, `mesAtual`).
- `service/ResumoFinanceiroServiceImpl` implementa `ResumoFinanceiroService`.
- `service/FinanceiroService` depende da abstração `ResumoFinanceiroService` (injeção por construtor), reduzindo acoplamento e facilitando troca da implementação.

## 8. Conexão com banco de dados (PostgreSQL)

- **Conexão:** configurada em `src/main/resources/application.properties` via Spring Datasource (`spring.datasource.*`), com valores padrão para PostgreSQL e suporte a sobrescrita por variáveis de ambiente (`.env`).
- **ORM:** Spring Data JPA + Hibernate mapeiam as entidades do domínio para tabelas automaticamente (`spring.jpa.hibernate.ddl-auto=update`).
- **Tabelas principais:** `movimentacoes` (Receita/Despesa em SINGLE_TABLE), `orcamentos`, `contas_bancarias`, `seguranca_config`, `usuarios`, `tokens_recuperacao_senha`, `emails_demo`.
- **Acesso a dados:** repositórios (`JpaRepository`) em `repository/` fazem o CRUD.

### Fallback opcional para H2 (sem instalar PostgreSQL)
Se quiser rodar sem PostgreSQL, ajuste o `.env` para H2 (modelo comentado no `.env.example`) e use o driver H2 no `pom.xml`.

## 9. Estrutura do projeto (pacotes)

```text
src/
  main/
    java/com/meudinheiro/
      MeuDinheiroApplication.java
      config/
        DadosIniciaisConfig.java
        SegurancaSenhaConfig.java       (BCrypt)
        SegurancaWebConfig.java         (rotas protegidas)
        UsuarioInicialConfig.java       (usuário demo)
      controller/
        AuthController.java
        DashboardController.java
        TransacaoController.java
        OrcamentoController.java
        ContaBancariaController.java
        SegurancaController.java
        ApiController.java
        GlobalExceptionHandler.java
      domain/
        ImpactoFinanceiro.java          (interface)
        MovimentacaoFinanceira.java     (classe abstrata base)
        Receita.java                    (herança + polimorfismo)
        Despesa.java                    (herança + polimorfismo)
        OrcamentoMensal.java
        ContaBancaria.java
        SegurancaConfig.java
        Usuario.java                    (autenticação)
        TokenRecuperacaoSenha.java      (recuperação)
        EmailDemo.java                  (caixa demo)
      repository/
        MovimentacaoFinanceiraRepository.java
        OrcamentoMensalRepository.java
        ContaBancariaRepository.java
        SegurancaConfigRepository.java
        UsuarioRepository.java
        TokenRecuperacaoSenhaRepository.java
        EmailDemoRepository.java
      service/
        ResumoFinanceiroService.java    (interface)
        ResumoFinanceiroServiceImpl.java
        FinanceiroService.java
        OrcamentoService.java
        ContaBancariaService.java
        SegurancaService.java
        AuthService.java
        EmailService.java
        UsuarioDetailsService.java
    resources/
      application.properties
      static/css/style.css
      static/css/auth.css
      static/js/auth.js
      templates/
        auth/                 (login, cadastro, verificar, recuperação, caixa demo)
        index.html
        transacoes.html
        orcamentos.html
        contas.html
        seguranca.html
        erro.html
```

## 10. Autenticação, verificação de e-mail e recuperação de senha

O projeto agora possui um fluxo completo de autenticação protegendo todas as telas do sistema (exceto login, cadastro, verificação, recuperação e arquivos estáticos).

### Usuário de demonstração
- **E-mail:** `demo@meudinheiro.com`
- **Senha:** `Demo@123`
- Criado automaticamente na primeira execução (`config/UsuarioInicialConfig`) já com e-mail verificado.

### Telas/fluxos disponíveis
- `/login` — login com e-mail e senha, campo de senha com mostrar/ocultar, link “Esqueci minha senha” e link de cadastro.
- `/cadastro` — nome completo, e-mail, senha e confirmação; valida e-mail duplicado e senhas; salva senha com hash BCrypt.
- `/verificar` — código de 6 dígitos enviado por e-mail (10 minutos, máximo de 5 tentativas, reenvio disponível). O acesso ao sistema fica bloqueado até a verificação.
- `/recuperar` → `/recuperar/codigo` → `/recuperar/nova-senha` — recuperação em 3 etapas (solicitação, código de 6 dígitos válido por 15 minutos, nova senha).
- `/email-demo` — caixa de entrada local usada no **modo demonstração** (quando não há SMTP configurado).

### Envio de e-mail (SMTP + modo demo)
- Configuração em `application.properties` / `.env`:
  - `APP_MAIL_SMTP_ENABLED=true` para envio real via SMTP.
  - `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `APP_MAIL_FROM`.
- Quando `APP_MAIL_SMTP_ENABLED=false` (padrão), o sistema salva os e-mails na tabela `emails_demo` e permite visualizar os códigos em `/email-demo?email=...`.

### Segurança
- Spring Security com login por e-mail, BCrypt, sessão e logout.
- Usuários não verificados não conseguem autenticar (`service/UsuarioDetailsService`).
- Tokens de recuperação são armazenados como hash SHA-256 (`domain/TokenRecuperacaoSenha`).

## 11. Endpoints úteis (web e API)

> Todas as rotas abaixo exigem login, exceto `/login`, `/cadastro`, `/verificar`, `/recuperar/**` e `/email-demo`. A API REST também usa a sessão autenticada.

### Interface Web (Thymeleaf)

#### Autenticação (públicas)
- `GET /login` / `POST /login` - entrar com e-mail e senha
- `GET /cadastro` / `POST /cadastro` - criar conta
- `GET /verificar` / `POST /verificar` / `POST /verificar/reenviar` - verificar e-mail
- `GET /recuperar` / `POST /recuperar` - solicitar código de recuperação
- `GET /recuperar/codigo` / `POST /recuperar/codigo` - conferir código
- `GET /recuperar/nova-senha` / `POST /recuperar/nova-senha` - definir nova senha
- `GET /email-demo` - caixa local de e-mails (apenas no modo demonstração)
- `POST /logout` - encerrar sessão

#### Área protegida
- `GET /` - visão geral mensal
- `GET /transacoes` - listagem/filtro de transações
- `POST /transacoes` - cadastrar transação
- `POST /transacoes/{id}/excluir` - remover transação
- `GET /orcamentos` - orçamento mensal
- `POST /orcamentos` - salvar orçamento
- `POST /orcamentos/{id}/excluir` - remover orçamento
- `GET /contas` - conexão bancária
- `GET /seguranca` - segurança e bloqueio

### API REST (exemplos)
- `GET /api/resumo?mes=2026-03`
- `GET /api/transacoes?mes=2026-03&tipo=DESPESA&categoria=Moradia`
- `POST /api/transacoes`
- `DELETE /api/transacoes/{id}`
- `GET /api/orcamentos?mes=2026-03`

Exemplo de payload para `POST /api/transacoes`:

```json
{
  "tipo": "DESPESA",
  "descricao": "Farmácia",
  "valor": 89.90,
  "data": "2026-03-10",
  "categoria": "Saúde"
}
```

## 12. Sugestão de roteiro para o vídeo (POO + demo)

1. Mostrar a tela inicial com dados carregados (visão geral mensal).
2. Cadastrar uma **receita** e uma **despesa** em Transações e voltar ao dashboard para ver o saldo mudar.
3. Mostrar filtro por categoria/tipo/mês.
4. Criar/atualizar um orçamento e mostrar percentual/saldo restante.
5. Simular conexão bancária (conectar/sincronizar/desconectar).
6. Bloquear a aplicação em Segurança e tentar cadastrar/remover (mostrar validação).
7. Mostrar no código:
   - `MovimentacaoFinanceira` (abstrata) + `Receita`/`Despesa` (herança/polimorfismo)
   - `ImpactoFinanceiro` e `ResumoFinanceiroService` (interfaces/abstração)
   - encapsulamento nas entidades (`private` + validações/métodos)
   - `DadosIniciaisConfig` criando objetos do domínio (seed)
8. Mostrar a conexão com o banco PostgreSQL (`application.properties`/`.env` + tabelas criadas pelo JPA).
