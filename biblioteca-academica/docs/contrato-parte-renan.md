# Contrato da parte do Renan (casos de uso, controllers e telas)

Este documento lista **o que o código da camada `application`, `adapters` e `infrastructure/swing`
espera encontrar** no `domain`, nas portas e nas implementações dos colegas. A parte do Renan só
depende de **interfaces e entidades**; nenhuma classe dela conhece SQL, MySQL ou JDBC.

Pacote base: `br.edu.biblioteca`.

## 1. Domain (Ezequiel)

| Classe | O que é usado |
|---|---|
| `domain.enums.TipoUsuario` | `ALUNO`, `PROFESSOR`, `ADMINISTRADOR` |
| `domain.enums.StatusEmprestimo` | `SOLICITADO`, `APROVADO`, `NEGADO`, `DEVOLVIDO` |
| `domain.entities.Pessoa` (abstrata) | `getMatricula()`, `getNome()`, `getSenhaHash()`, `getTipo()`, `limiteEmprestimos()` |
| `Aluno`, `Professor`, `Administrador` | construtor `(int matricula, String nome, String senhaHash)` |
| `domain.entities.Livro` | construtor `(int codigo, String titulo, String autor)`; `getCodigo()`, `getTitulo()`, `getAutor()`, `isDisponivel()`, `emprestar()`, `devolver()` |
| `domain.entities.Emprestimo` | construtor `(Pessoa usuario, Livro livro)` (nasce `SOLICITADO`); `getId()`, `getUsuario()`, `getLivro()`, `getStatus()`, `getDataPrevistaDevolucao()` (`LocalDate`, nulo até aprovar), `diasDeAtraso()` (`long`, 0 se não houver), `aprovar()`, `negar()`, `devolver()` |
| `domain.entities.Multa` | construtor `(Emprestimo emprestimo, BigDecimal valor)` |
| `domain.policies.PoliticaMulta` | `BigDecimal calcular(long diasDeAtraso)` |
| `domain.exceptions.RegraNegocioException` | construtor `(String mensagem)`; pode ser checked ou unchecked |
| `LivroIndisponivelException`, `LimiteEmprestimoException`, `UsuarioBloqueadoException` | estendem `RegraNegocioException`, construtor `(String mensagem)` |

Regras que o código **assume que ficam na entidade**:

* `Emprestimo.aprovar()` só funciona em `SOLICITADO` (define o prazo de devolução e muda para `APROVADO`);
  `negar()` só em `SOLICITADO`; `devolver()` só em `APROVADO`. Fora disso, lançam `RegraNegocioException`
  com mensagem clara. **Não** alteram o `Livro`: quem chama `livro.emprestar()` / `livro.devolver()` é o caso de uso.
* `Emprestimo.diasDeAtraso()` devolve 0 quando o empréstimo não está em andamento ou ainda está no prazo.
* `Pessoa.limiteEmprestimos()` é a regra de limite por perfil (aluno x professor); os casos de uso apenas a consultam.

## 2. Portas em `application.ports` (Ezequiel define, Diogo implementa)

Nenhum método declara exceção verificada (falhas de banco devem virar exceção não verificada).

```java
interface UsuarioRepository {
    void salvar(Pessoa usuario);
    Optional<Pessoa> buscarPorMatricula(int matricula);
    boolean existePorMatricula(int matricula);
}
interface LivroRepository {
    void salvar(Livro livro);
    void atualizar(Livro livro);                 // persiste a disponibilidade
    Optional<Livro> buscarPorCodigo(int codigo);
    List<Livro> listarTodos();
    List<Livro> buscarPorTitulo(String trecho);  // sem diferenciar maiúsculas/minúsculas
    boolean existePorCodigo(int codigo);
}
interface EmprestimoRepository {
    void salvar(Emprestimo emprestimo);          // deve preencher o id gerado no objeto
    void atualizar(Emprestimo emprestimo);       // persiste status e prazo
    Optional<Emprestimo> buscarPorId(int id);
    List<Emprestimo> listarPorUsuario(int matricula);   // de qualquer situação
    List<Emprestimo> listarPorStatus(StatusEmprestimo status);
}
interface MultaRepository {
    void salvar(Multa multa);
    boolean existePendentePorUsuario(int matricula);    // multa não paga, de qualquer empréstimo do usuário
}
interface PasswordHasher {                        // Renata
    String gerarHash(String senha);
    boolean confere(String senha, String hash);
}
interface AuditoriaPort {                         // Renata + Diogo
    void registrar(int matriculaAutor, String acao, String detalhe);
}
```

Ações registradas na auditoria: `LOGIN_SUCESSO`, `LOGIN_FALHA`, `USUARIO_CADASTRADO`, `LIVRO_CADASTRADO`,
`EMPRESTIMO_SOLICITADO`, `EMPRESTIMO_APROVADO`, `EMPRESTIMO_NEGADO`, `LIVRO_DEVOLVIDO`.

## 3. Ponto de integração

`infrastructure.config.ApplicationFactory` recebe as implementações concretas e abre a tela de login:

```java
new ApplicationFactory(
        usuarioRepository, livroRepository, emprestimoRepository, multaRepository,
        passwordHasher, auditoria, politicaMulta).iniciar();
```

Esse é o único lugar em que o Swing "encontra" o MySQL: basta a `Main` (ou a `DatabaseConfig`) criar as
implementações do Diogo e da Renata e passá-las aqui.

## 4. Segurança e regras já cobertas por esta parte

* Operações administrativas (cadastrar usuário/livro, aprovar, negar, devolver, listar solicitações) verificam o
  perfil `ADMINISTRADOR` no próprio caso de uso (`ExigirAdministrador`), e não apenas escondendo botões na tela.
* Login usa a mesma mensagem para matrícula inexistente e senha errada.
* Senha mínima de 6 caracteres; a senha em texto puro nunca chega ao repositório (só o hash).
* Solicitar empréstimo valida: usuário e livro existem, multa pendente, disponibilidade, solicitação duplicada, limite do perfil.
* Devolução atrasada gera `Multa` usando `PoliticaMulta`; enquanto houver multa pendente, o usuário não solicita novos empréstimos.

## 5. Fora do escopo desta entrega

* Casos de uso `CalcularMulta` e `RegistrarPagamento` (listados na árvore, mas não na divisão do Renan).
  `DevolverLivro` já gera a multa; falta quem a marque como paga.
* Atomicidade entre `emprestimos.atualizar` e `livros.atualizar` (aprovação/devolução gravam em dois repositórios):
  depende de transação do Diogo; hoje cada chamada é independente.
