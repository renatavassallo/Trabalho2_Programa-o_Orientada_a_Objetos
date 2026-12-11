# Sistema de Gerenciamento de Biblioteca Acadêmica

## Identificação

- **Acadêmica:** Renata Rodrigues Vassalo da Rosa
- **Disciplina:** Programação Orientada a Objetos
- **Trabalho:** Marco 2
- **Modalidade:** Entrega e apresentação individual

## Sobre o Projeto

Um sistema desktop desenvolvido em Java para o gerenciamento de uma biblioteca acadêmica. O projeto foi construído com ênfase nos pilares da **Programação Orientada a Objetos (POO)**, nos princípios **SOLID**, nas práticas de **Clean Code** e na aplicação da **Clean Architecture**.

Esta versão corresponde à continuidade, integração e finalização individual do projeto iniciado no Marco 1, preservando o histórico de desenvolvimento do repositório original.

---

## Funcionalidades

### Autenticação e Perfis

- **Login:** Autenticação por matrícula (String) e senha.
- **Segurança:** Armazenamento de senhas utilizando BCrypt, com fator de custo 12 e salt aleatório.
- **Perfis de Acesso:** Separação de permissões entre `Administrador`, `Aluno` e `Professor`.
- **Cadastro de Usuários:** Criação de novos perfis de alunos e professores com persistência no banco de dados H2.
- **Autorização:** Verificação das permissões administrativas nos casos de uso.

### Gerenciamento de Acervo

- **Cadastro de Livros:** Restrito ao administrador, impedindo códigos duplicados.
- **Listagem Ordenada:** Visualização do acervo em ordem alfabética de título.
- **Busca Flexível:** Pesquisa de livros por código ou título.
- **Disponibilidade:** Atualização da disponibilidade dos livros durante os empréstimos e devoluções.

### Empréstimos e Devoluções

- **Solicitação de Empréstimo:** Alunos e professores podem consultar o catálogo e solicitar livros.
- **Aprovação:** O administrador pode aprovar ou negar solicitações.
- **Meus Empréstimos:** Visualização do histórico, situação e prazos de devolução.
- **Devolução:** O administrador registra a devolução, e o sistema calcula automaticamente os dias de atraso.
- **Controle de Estados:** Utilização de enumerações para representar os estados `SOLICITADO`, `APROVADO`, `NEGADO` e `DEVOLVIDO`.
- **Validação:** Impedimento de solicitações duplicadas, empréstimos acima do limite e solicitações de livros indisponíveis.

### Sistema Financeiro e Multas

- **Cálculo Especializado:** Multas geradas automaticamente na devolução de livros em atraso.
- **Valor Base:** R$ 2,00 por devolução em atraso.
- **Alunos:** Acréscimo de 5% sobre o valor base por dia de atraso.
- **Professores:** Acréscimo de 10% sobre o valor base por dia de atraso.
- **Bloqueio por Inadimplência:** Usuários com multas pendentes são impedidos de solicitar novos livros.
- **Quitação de Multas:** O administrador pode registrar o pagamento integral das multas pendentes.
- **Desbloqueio:** Após a quitação, o usuário pode voltar a solicitar empréstimos.

---

## Regras de Negócio

| Perfil | Limite de empréstimos | Prazo de devolução | Taxa diária da multa |
|---|---:|---:|---:|
| Aluno | 3 livros | 7 dias | 5% |
| Professor | 5 livros | 15 dias | 10% |

### Exemplo de Cálculo de Multa

Para um aluno com cinco dias de atraso:

    Multa = Valor base + (Valor base × Taxa diária × Dias de atraso)

    Multa = 2,00 + (2,00 × 0,05 × 5)

    Multa = R$ 2,50

Não são geradas multas para devoluções realizadas dentro do prazo.

---

## Arquitetura e Estrutura de Pacotes

O sistema utiliza **Clean Architecture**, separando as regras de negócio dos detalhes de infraestrutura, interface gráfica e persistência.

O pacote principal da aplicação é `br.edu.biblioteca`.

    br.edu.biblioteca
    ├── domain
    │   ├── entities
    │   ├── enums
    │   ├── exceptions
    │   └── policies
    ├── application
    │   ├── dto
    │   ├── ports
    │   └── usecases
    ├── adapters
    │   ├── controllers
    │   └── presenters
    └── infrastructure
        ├── config
        ├── persistence
        │   └── jdbc
        ├── security
        └── swing

### Domain

Contém as entidades, enumerações, exceções e políticas de negócio.

Exemplos: `Pessoa`, `Aluno`, `Professor`, `Administrador`, `Livro`, `Emprestimo` e `Multa`.

Essa camada não depende diretamente do banco de dados ou da interface gráfica.

### Application

Contém os casos de uso, interfaces de comunicação com a infraestrutura e objetos de transferência de dados (DTOs).

Exemplos: `SolicitarEmprestimo`, `AprovarEmprestimo`, `DevolverLivro` e `QuitarMultasUsuario`.

### Adapters

Contém os controladores e apresentadores, responsáveis pela comunicação entre a interface gráfica e os casos de uso.

### Infrastructure

Contém as implementações técnicas do sistema:

- Interface gráfica Swing.
- Repositórios JDBC.
- Conexão com o banco de dados.
- Gerenciamento de transações.
- Implementação BCrypt.
- Configuração e inicialização da aplicação.

A classe `ApplicationFactory` é responsável pela composição das dependências utilizadas pelo sistema.

O pacote `biblioteca` permanece no projeto como implementação anterior. A versão atual utiliza o pacote `br.edu.biblioteca`.

---

## Princípios SOLID

### SRP — Single Responsibility Principle

Cada classe possui uma responsabilidade específica.

Exemplos:

- `BCryptPasswordHasher`: geração e verificação de hashes.
- `JdbcLivroRepository`: persistência de livros.
- `SolicitarEmprestimo`: execução da solicitação de empréstimos.

### OCP — Open/Closed Principle

A interface `PoliticaMulta` permite implementar novas políticas de cálculo sem modificar os casos de uso que dependem dessa abstração.

### LSP — Liskov Substitution Principle

As classes `Aluno` e `Professor` são especializações de `Pessoa` e podem ser utilizadas em operações que recebem essa abstração, respeitando os contratos estabelecidos.

### ISP — Interface Segregation Principle

As responsabilidades de persistência são separadas em interfaces específicas:

- `UsuarioRepository`
- `LivroRepository`
- `EmprestimoRepository`
- `MultaRepository`

Também existem interfaces independentes para segurança, auditoria e transações.

### DIP — Dependency Inversion Principle

Os casos de uso dependem de interfaces, e não diretamente das implementações concretas dos repositórios.

As dependências são fornecidas por meio dos construtores, permitindo maior desacoplamento entre as camadas.

---

## Clean Code

O projeto utiliza práticas de organização e legibilidade, como:

- Nomes representativos de classes, atributos e métodos.
- Encapsulamento dos estados internos das entidades.
- Separação de responsabilidades.
- Utilização de enumerações.
- Tratamento de exceções customizadas.
- Reutilização de componentes.
- Redução de duplicações.
- Injeção de dependências.
- Documentação com JavaDoc.

---

## Interface Gráfica

A interface gráfica foi desenvolvida utilizando Java Swing e AWT.

Entre suas principais características estão:

- Identidade visual padronizada.
- Organização das funcionalidades em seções.
- Padronização de cores, fontes e botões.
- Formulários com validação de entradas.
- Mensagens de sucesso e erro.
- Confirmação de operações importantes.
- Suporte a ações pelo teclado.
- Processamento assíncrono com SwingWorker.

O processamento assíncrono permite executar operações sem bloquear a thread responsável pela interface gráfica.

---

## Banco de Dados

O sistema utiliza o banco de dados relacional **H2**, integrado à aplicação por meio de JDBC.

Os dados são armazenados de forma persistente, permanecendo disponíveis após o encerramento do sistema.

### Estrutura do Banco

| Tabela | Responsabilidade |
|---|---|
| usuarios | Cadastro e autenticação dos usuários |
| livros | Armazenamento do acervo |
| emprestimos | Controle de empréstimos e devoluções |
| multas | Registro de multas e pagamentos |
| auditoria | Registro de operações relevantes |

### Scripts SQL

- [Estrutura do banco](biblioteca-academica/database/schema.sql)
- [Dados iniciais](biblioteca-academica/database/seed.sql)
- [Diagrama do banco de dados](biblioteca-academica/docs/diagrama-banco.puml)

O banco de dados é inicializado automaticamente durante a execução da aplicação.

### Consultas Parametrizadas

As operações JDBC utilizam `PreparedStatement`, separando os parâmetros das instruções SQL e reduzindo o risco de SQL Injection.

### Transações

O gerenciamento de transações permite executar operações relacionadas de maneira atômica.

- **Commit:** Confirma as alterações quando todas as operações são concluídas.
- **Rollback:** Desfaz as alterações da transação quando ocorre uma falha.

Por exemplo, durante uma devolução, a atualização do empréstimo, a disponibilidade do livro e a geração de uma eventual multa fazem parte da mesma transação.

---

## Segurança

O sistema possui mecanismos de proteção relacionados à autenticação, autorização e persistência.

### Medidas Implementadas

- Armazenamento de senhas utilizando BCrypt.
- Fator de custo 12 e salt aleatório.
- Verificação de credenciais.
- Controle de acesso por perfil.
- Validação das permissões administrativas nos casos de uso.
- Consultas SQL parametrizadas.
- Validação de entradas.
- Registro de operações em auditoria.
- Gerenciamento de transações.

### Modelagem de Ameaças

A metodologia STRIDE foi utilizada na documentação de segurança para auxiliar na identificação de possíveis ameaças.

[Documentação da modelagem de ameaças](docs/modelagem-ameacas.md)

---

## Testes Automatizados

Os testes automatizados foram desenvolvidos utilizando JUnit 5.

Foram preservados os 48 testes da implementação original e adicionados 28 testes específicos da arquitetura atual.

| Categoria | Quantidade |
|---|---:|
| Testes da implementação original | 48 |
| Entidades e regras de negócio | 16 |
| Segurança BCrypt | 8 |
| Integração e transações JDBC | 4 |
| **Total** | **76** |

### Resultado da Execução

    Tests run: 76
    Failures: 0
    Errors: 0
    Skipped: 0
    BUILD SUCCESS

### Testes Unitários

Verificam comportamentos relacionados a:

- Limites de empréstimos.
- Prazos de devolução.
- Transições de estados.
- Cálculo de multas.
- Quitação de multas.
- Geração de hashes.
- Verificação de senhas.
- Tratamento de credenciais inválidas.

### Testes de Integração

Utilizam JDBC e um banco H2 temporário em memória para verificar:

- Confirmação de operações com commit.
- Rollback após falhas.
- Rollback após erros de SQL.
- Recuperação após falhas em transações.

Os 28 novos testes utilizam implementações reais, sem mocks. Os testes de integração não modificam o banco principal da aplicação.

### Testes Funcionais Manuais

Foi validado pela interface gráfica o seguinte fluxo:

1. Solicitação de empréstimo.
2. Aprovação pelo administrador.
3. Persistência dos dados.
4. Identificação dos dias de atraso.
5. Registro da devolução.
6. Geração automática da multa.
7. Bloqueio de novos empréstimos.
8. Quitação da multa.
9. Liberação de novos empréstimos.

### Executar os Testes

Dentro da pasta `biblioteca-academica`, execute:

    mvn clean test

Os resultados apresentados não representam cobertura integral de todos os cenários possíveis do sistema.

---

## Tecnologias Utilizadas

- **Linguagem:** Java 17 ou superior.
- **Interface Gráfica:** Java Swing e AWT.
- **Gerenciamento de Dependências:** Apache Maven.
- **Banco de Dados:** H2.
- **Persistência:** JDBC.
- **Segurança:** BCrypt.
- **Testes Automatizados:** JUnit 5.
- **Documentação:** JavaDoc e Markdown.
- **Modelagem:** PlantUML.
- **Versionamento:** Git e GitHub.
- **IDE Recomendada:** Visual Studio Code, Eclipse ou IntelliJ IDEA.

---

## Como Executar

### Pré-requisitos

- Java Development Kit (JDK) 17 ou superior.
- Apache Maven.
- Git, caso seja utilizado o clone do repositório.

Verifique as instalações:

    java -version
    mvn -version

### 1. Clonar o Repositório

    git clone -b renata https://github.com/renatavassallo/Programacao-Orientada-a-Objetos-Trabalho-2-Grupo-10.git

O acesso ao repositório privado depende das permissões concedidas.

### 2. Acessar a Pasta do Projeto

    cd Programacao-Orientada-a-Objetos-Trabalho-2-Grupo-10
    cd biblioteca-academica

### 3. Compilar o Projeto

    mvn clean compile

### 4. Executar a Aplicação

    mvn exec:java "-Dexec.mainClass=br.edu.biblioteca.Main"

O banco de dados será inicializado automaticamente.

Não é necessário instalar um servidor MySQL ou configurar um banco externo.

### Credenciais de Demonstração

| Perfil | Matrícula | Senha |
|---|---|---|
| Administrador | admin | 123 |
| Aluno | 2024001 | 1234 |
| Professor | PROF01 | 1234 |

Para cadastrar novos alunos e professores, acesse a área administrativa e selecione a opção de cadastro de usuários.

As credenciais iniciais são destinadas exclusivamente à demonstração acadêmica em ambiente local e não devem ser utilizadas em produção.

---

## Documentação JavaDoc

A documentação HTML apresenta os pacotes, classes, interfaces, construtores e métodos do projeto.

[Consultar documentação JavaDoc](biblioteca-academica/docs/javadoc/index.html)

Após baixar o projeto, abra o arquivo `index.html` no navegador.

Para gerar novamente a documentação, execute dentro da pasta `biblioteca-academica`:

    mvn javadoc:javadoc

---

## Checklist de Programação Orientada a Objetos

| Requisito | Aplicação no Projeto |
|---|---|
| Classes e objetos | Entidades do domínio |
| Atributos e métodos | Estados e comportamentos das entidades |
| Construtores | Inicialização dos objetos |
| Palavra-chave this | Referência aos atributos da instância |
| Modificadores de acesso | Controle de visibilidade |
| Encapsulamento | Proteção dos atributos e estados internos |
| Abstração | Classe abstrata Pessoa |
| Herança | Aluno, Professor e Administrador |
| Polimorfismo | Regras específicas por perfil |
| Palavra-chave super | Inicialização das classes derivadas |
| Interfaces | Repositórios, políticas e serviços |
| Enumerações | TipoUsuario e StatusEmprestimo |
| Exceções customizadas | Tratamento das regras de negócio |
| Organização em pacotes | Separação das camadas |
| Interface gráfica | Java Swing |
| Manipulação de datas | LocalDate |
| Regras de negócio | Entidades e casos de uso |
| Persistência | JDBC e H2 |
| Versionamento | Git e GitHub |

---

## Evolução do Marco 1 para o Marco 2

| Marco 1 | Marco 2 |
|---|---|
| MVC simplificado | Clean Architecture |
| Persistência em memória na interface original | Persistência integrada ao banco H2 |
| Interface gráfica inicial | Interface gráfica padronizada |
| Regras concentradas em serviços | Casos de uso especializados |
| Cálculo de multas em serviço | Política de multas e polimorfismo |
| Autenticação inicial | Integração BCrypt e autorização |
| Testes originais | 28 novos testes automatizados |
| Operações de persistência isoladas | Gerenciamento de transações |
| Documentação inicial | JavaDoc HTML e documentação técnica |

---

## Considerações Finais

O desenvolvimento do Marco 2 permitiu aplicar os conceitos de Programação Orientada a Objetos, SOLID, Clean Code e Clean Architecture em um sistema desktop integrado a um banco de dados relacional.

A separação de responsabilidades, a utilização de abstrações, a segurança, o gerenciamento de transações e os testes automatizados contribuem para a manutenção, confiabilidade e evolução do sistema.

Este projeto possui finalidade acadêmica.

**Responsável pela entrega e apresentação individual:**

Renata Rodrigues Vassalo da Rosa

---

## Capturas de tela do sistema

### Tela de login

![Tela de login](biblioteca-academica/docs/capturas/01-login.png)

### Área do administrador

![Área do administrador](biblioteca-academica/docs/capturas/02-administrador.png)

### Cadastro de usuários

![Cadastro de usuários](biblioteca-academica/docs/capturas/03-cadastro-usuario.png)

### Gerenciamento de livros

![Gerenciamento de livros](biblioteca-academica/docs/capturas/04-gerenciamento-livros.png)

### Gestão de empréstimos

![Gestão de empréstimos](biblioteca-academica/docs/capturas/05-gestao-emprestimos.png)

### Área do aluno

![Área do aluno](biblioteca-academica/docs/capturas/06-area-aluno.png)

### Histórico de empréstimos

![Histórico de empréstimos](biblioteca-academica/docs/capturas/07-meus-emprestimos.png)

### Área do professor

![Área do professor](biblioteca-academica/docs/capturas/08-area-professor.png)

### Gestão de multas

![Gestão de multas](biblioteca-academica/docs/capturas/09-gestao-multas.png)

### Validação de regras de negócio

![Validação de regras de negócio](biblioteca-academica/docs/capturas/10-validacao.png)

### Resultado dos testes automatizados

![Testes automatizados](biblioteca-academica/docs/capturas/11-testes.png)
