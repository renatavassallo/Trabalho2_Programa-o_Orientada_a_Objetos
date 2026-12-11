
# Modelagem de Ameaças — Sistema de Biblioteca Acadêmica

## 1. Introdução

Este documento apresenta a modelagem de ameaças de segurança do Sistema de Biblioteca Acadêmica, desenvolvido na disciplina de Programação Orientada a Objetos.

A análise utiliza a metodologia STRIDE para identificar riscos relacionados à autenticação, autorização, integridade, confidencialidade, disponibilidade e rastreabilidade das operações.

O documento registra as ameaças identificadas, as medidas de segurança implementadas e os controles que ainda dependem de validação.

## 2. Escopo da análise

A modelagem considera:

- Interface gráfica Java Swing.
- Autenticação e controle de acesso de usuários.
- Cadastro e consulta de livros.
- Solicitação, aprovação e recusa de empréstimos.
- Devolução de livros e cálculo de multas.
- Persistência de dados por meio de repositórios JDBC, com implementações MySQL.
- Registro de auditoria por meio da classe `MySqlAuditoria` e de operações nos repositórios.
- Configuração de conexão com banco de dados.
- Testes automatizados e documentação JavaDoc.

A análise considera a implementação disponível na branch `renata`, tendo como referência o commit `18e7771`, além das alterações locais de documentação e dos testes executados durante a revisão.

## 3. Metodologia

A metodologia STRIDE classifica ameaças em seis categorias:

- **S — Spoofing:** falsificação de identidade.
- **T — Tampering:** adulteração de dados.
- **R — Repudiation:** negação de ações realizadas.
- **I — Information Disclosure:** divulgação indevida de informações.
- **D — Denial of Service:** indisponibilidade de serviços.
- **E — Elevation of Privilege:** elevação indevida de privilégios.

Para cada ameaça, são identificados o impacto potencial, as medidas de mitigação e o estado de implementação conhecido.

## 4. Identificação de ameaças — STRIDE

| Categoria | Ameaça | Impacto | Mitigação | Situação |
|---|---|---|---|---|
| S — Spoofing | Uso de credenciais de outro usuário | Acesso indevido | Verificação de credenciais e BCrypt | Implementada; testes de autenticação aprovados |
| T — Tampering | Alteração não autorizada de livros e empréstimos | Comprometimento da integridade | Autorização no serviço, consultas parametrizadas e transações JDBC | Controles identificados; integração completa pendente de validação |
| R — Repudiation | Negação de operações administrativas | Falta de rastreabilidade | Registro de auditoria com usuário, ação e detalhes | Implementação identificada; cobertura completa pendente de verificação |
| I — Information Disclosure | Exposição de senhas e dados pessoais | Comprometimento de contas e privacidade | Hash BCrypt, restrição de consultas e proteção de registros | Hash implementado; demais controles pendentes de verificação |
| D — Denial of Service | Tentativas repetidas de login e operações excessivas | Lentidão ou indisponibilidade | Limitação de tentativas e tratamento adequado de recursos | Limitação de tentativas não identificada no serviço analisado |
| E — Elevation of Privilege | Aluno executa operações administrativas | Alteração indevida de cadastros e empréstimos | Controle de sessão e verificação de perfil | Implementada nas quatro operações administrativas analisadas |

## 5. Considerações sobre os riscos

As ameaças descritas representam cenários de risco, não necessariamente vulnerabilidades exploráveis já confirmadas.

A implementação de um controle reduz o risco correspondente, mas não garante sua eliminação.

A presença de mecanismos de autenticação, autorização, auditoria e transações contribui para a segurança do sistema. Entretanto, sua eficácia depende da integração correta entre as camadas e da validação dos fluxos de execução.

Os mecanismos devem ser reavaliados após a integração final das contribuições da equipe e antes da entrega definitiva.

## 6. Análise de segurança do código

### 6.1 Proteção de senhas

**Classes:** `Pessoa.java` e `SenhaService.java`.

**Categorias:** Spoofing (S) e Information Disclosure (I).

**Problema originalmente identificado:** armazenamento de senhas em texto puro e possibilidade de exposição das credenciais originais.

**Correções implementadas:**

- Armazenamento de senhas por hash BCrypt.
- Verificação de credenciais por componente de segurança.
- Utilização de `getSenhaHash()` em vez de recuperar a senha original.
- Testes automatizados de geração e verificação de hashes.
- Preservação do hash BCrypt na reconstrução de usuários pelo `UsuarioMapper`.

**Situação:** mitigação implementada e coberta pelos testes existentes.

**Risco residual:** revisar o tratamento de credenciais na persistência, nos logs, nas interfaces e na configuração do ambiente.

### 6.2 Credenciais administrativas

**Classe:** `SistemaServico.java`.

**Categoria:** Spoofing (S).

**Problema originalmente identificado:** criação de administrador com matrícula `admin` e senha `admin123` diretamente no código-fonte.

**Correções implementadas:**

O administrador inicial passou a depender das variáveis de ambiente:

- `BIBLIOTECA_ADMIN_MATRICULA`
- `BIBLIOTECA_ADMIN_SENHA`

A combinação padrão `admin/admin123` é rejeitada na inicialização.

O cadastro público também impede a criação de objetos do tipo `Administrador`.

**Situação:** mitigação implementada, com testes automatizados para rejeição das credenciais padrão e do cadastro administrativo público.

**Risco residual:** proteger as variáveis de ambiente e revisar o provisionamento de administradores na integração definitiva.

### 6.3 Autenticação e controle de sessão

**Classes:** `SistemaServico.java`, `TelaLogin.java` e `TelaAdministrador.java`.

**Categorias:** Spoofing (S) e Elevation of Privilege (E).

**Medidas implementadas:**

- `realizarLogin()` verifica credenciais sem criar uma sessão.
- `iniciarSessao()` verifica credenciais e perfil de acesso.
- `encerrarSessao()` remove o usuário autenticado da sessão.
- A interface administrativa utiliza autenticação por sessão.
- O logout administrativo encerra a sessão.

**Situação:** implementada, com testes automatizados de autenticação e autorização e verificações manuais previamente realizadas.

**Limitação:** o controle de sessão utiliza um atributo na instância singleton do serviço. Esse desenho deve ser reavaliado caso a aplicação passe a atender múltiplas sessões simultâneas.

### 6.4 Autorização administrativa

**Classe:** `SistemaServico.java`.

**Categoria:** Elevation of Privilege (E).

**Problema originalmente identificado:** operações administrativas podiam ser executadas sem verificar o perfil do usuário.

**Correção implementada:**

Foi criado o método `exigirAdministrador()`, que verifica a existência de uma sessão administrativa ativa.

A verificação é aplicada aos métodos:

- `cadastrarLivro()`
- `aprovarSolicitacao()`
- `negarSolicitacao()`
- `realizarDevolucao()`

Quando não existe administrador autenticado, a operação lança `SecurityException`.

**Situação:** implementada, com testes automatizados de bloqueio de operações não autorizadas.

**Risco residual:** revisar outras operações de consulta e empréstimo, especialmente a validação de identidade do solicitante e a exposição de informações.

### 6.5 Auditoria e rastreabilidade

**Categoria:** Repudiation (R).

**Ameaça:** um usuário nega ter realizado uma operação administrativa.

**Medidas recomendadas:**

- Registrar o identificador do usuário autenticado.
- Registrar o tipo de operação.
- Registrar data, horário e resultado.
- Evitar senhas e informações sensíveis nos registros.
- Proteger os registros contra alterações indevidas.

**Implementação identificada:**

A classe `MySqlAuditoria` realiza inserções na tabela `auditoria` por meio de JDBC e `PreparedStatement`.

O registro utiliza os campos:

- `usuario_matricula`
- `acao`
- `detalhes`

Também foram identificadas operações de auditoria em repositórios JDBC, incluindo o registro de quitação de multas.

**Situação:** mecanismo de auditoria identificado no código.

**Validação pendente:** confirmar se todos os fluxos administrativos relevantes registram suas operações, se a tabela armazena data e horário e se os registros estão protegidos contra alterações indevidas.

### 6.6 Limitação de tentativas de autenticação

**Categorias:** Denial of Service (D) e Spoofing (S).

**Ameaça:** repetidas tentativas de autenticação podem facilitar ataques automatizados ou sobrecarregar o sistema.

**Medidas recomendadas:**

- Limitar tentativas de autenticação.
- Aplicar espera progressiva após falhas repetidas.
- Registrar tentativas suspeitas sem armazenar senhas.
- Evitar bloqueios permanentes que possam ser explorados contra usuários legítimos.

**Situação:** controle não identificado no `SistemaServico.java` analisado.

**Risco residual:** possibilidade de tentativas repetidas de autenticação sem limitação específica.

### 6.7 Persistência e integridade dos dados

**Categorias:** Tampering (T) e Information Disclosure (I).

**Ameaças:** alteração não autorizada de registros, consultas inseguras e inconsistências em operações de empréstimo ou devolução.

**Medidas recomendadas:**

- Utilizar consultas parametrizadas.
- Aplicar transações nas operações que modificam múltiplos registros.
- Validar entradas e regras de negócio.
- Restringir permissões da conta de banco de dados.
- Não armazenar senhas originais.

**Implementação identificada:**

Foram identificadas implementações de repositórios JDBC que utilizam `PreparedStatement` para parametrização das consultas.

Também foram identificadas operações transacionais, incluindo atualizações relacionadas a empréstimos e quitação de multas.

Na quitação de multas, as atualizações dos registros de multas, do saldo acumulado do usuário e da auditoria são executadas em uma transação, com confirmação por `commit()` e tentativa de reversão por `rollback()` em caso de falha SQL.

A configuração de conexão é centralizada nas classes `DatabaseConfig` e `ConnectionFactory`, com leitura de propriedades do arquivo `application.properties`.

**Situação:** mecanismos de persistência, parametrização e transações identificados no código.

**Validação pendente:** confirmar a integração com o banco utilizado na execução final, a consistência dos dados em cenários de falha e as permissões da conta de acesso ao banco.

### 6.8 Inicialização e configuração do banco

**Classes:** `ConnectionFactory.java` e `DatabaseConfig.java`.

**Categorias:** Tampering (T) e Denial of Service (D).

**Funcionamento identificado:**

A classe `ConnectionFactory` estabelece conexões JDBC e executa os scripts `schema.sql` e `seed.sql` durante a primeira inicialização, quando esses arquivos estão disponíveis.

**Risco identificado para revisão:**

A variável `inicializado` é definida como `true` antes da conclusão da execução dos scripts.

Se ocorrer uma falha na inicialização, chamadas posteriores poderão deixar de tentar executar os scripts novamente.

**Situação:** risco de robustez identificado para avaliação pela equipe responsável pela persistência.

**Recomendação:** revisar o tratamento de falhas de inicialização e confirmar que a configuração de acesso ao banco não expõe credenciais em arquivos versionados ou registros de execução.

## 7. Evidências de validação

A revisão foi realizada na branch `renata`, tendo como referência o commit `18e7771`, além das alterações locais efetuadas durante a documentação.

### 7.1 Testes automatizados

O projeto foi validado utilizando Maven:

`mvn -f biblioteca-academica/pom.xml test`

Os relatórios Surefire apresentaram:

- 48 testes executados.
- 0 falhas.
- 0 erros.
- 0 testes ignorados.
- `BUILD SUCCESS`.

Os resultados foram obtidos a partir de seis relatórios XML de testes.

Os testes existentes abrangem funcionalidades de domínio e serviço, incluindo cenários de autenticação, autorização, empréstimos, multas e validações.

### 7.2 Documentação JavaDoc

Foi executado o comando:

`mvn -f biblioteca-academica/pom.xml clean javadoc:javadoc`

**Resultado:** `BUILD SUCCESS`.

Foram revisadas classes de domínio, exceções, interfaces de repositório, implementações de persistência, auditoria, configuração de conexão e mapeadores.

A geração bem-sucedida do JavaDoc não substitui a revisão do conteúdo e da cobertura da documentação.

### 7.3 Limitações da validação

A aprovação dos testes confirma os comportamentos cobertos pelos cenários automatizados, mas não comprova a ausência de vulnerabilidades.

Permanecem necessárias verificações de integração, autorização, auditoria e configuração segura do ambiente.

## 8. Riscos e ações pendentes

| Prioridade | Ação | Justificativa |
|---|---|---|
| Alta | Revisar autorização de solicitações e consultas | Evitar acesso ou operações sobre dados de terceiros |
| Alta | Validar a integração com o banco de dados | Garantir integridade e confidencialidade dos dados persistidos |
| Alta | Revisar a configuração de credenciais do banco | Evitar exposição de informações de acesso |
| Média | Verificar a cobertura da auditoria | Garantir rastreabilidade das operações administrativas |
| Média | Avaliar limitação de tentativas de login | Reduzir ataques automatizados |
| Média | Revisar o encerramento de sessão em todas as telas | Evitar manutenção indevida de sessões |
| Média | Revisar a inicialização transacional e os scripts SQL | Evitar inconsistências após falhas de inicialização |
| Média | Conferir JavaDoc e documentação final | Manter os controles documentados e verificáveis |

## 9. Conclusão

A análise STRIDE permitiu identificar riscos relevantes no Sistema de Biblioteca Acadêmica e relacioná-los às medidas de segurança existentes.

Durante o desenvolvimento, foram implementadas melhorias relacionadas à proteção de senhas com BCrypt, configuração de credenciais administrativas, autenticação por sessão e autorização de operações restritas.

Também foram identificados mecanismos de consultas parametrizadas, transações JDBC e registro de auditoria nas implementações de persistência.

Os 48 testes automatizados aprovados, sem falhas, erros ou testes ignorados, fornecem evidências de funcionamento dos comportamentos cobertos pela suíte de testes.

A documentação JavaDoc também foi gerada com sucesso por meio do Maven.

Entretanto, permanecem necessárias a revisão de outras operações, a validação da persistência integrada, a confirmação da cobertura da auditoria e a avaliação de controles contra tentativas repetidas de autenticação.

A modelagem deverá ser revisada novamente após a integração final das contribuições da equipe, especialmente caso ocorram alterações nas regras de autenticação, autorização ou persistência.
