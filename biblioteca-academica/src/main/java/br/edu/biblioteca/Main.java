package br.edu.biblioteca;

import br.edu.biblioteca.infrastructure.config.ApplicationFactory;
import br.edu.biblioteca.infrastructure.persistence.jdbc.*;
import br.edu.biblioteca.infrastructure.security.BCryptPasswordHasher;
import br.edu.biblioteca.domain.policies.PoliticaMultaPadrao;

import org.h2.tools.RunScript;
import java.sql.Connection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

/** Ponto de entrada do sistema academico de biblioteca. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {

        JdbcConnectionFactory conexoes =
            new JdbcConnectionFactory();

        try (Connection conn = conexoes.abrir()) {

            try (var schema = Files.newBufferedReader(
                    Path.of("database/schema.sql"),
                    StandardCharsets.UTF_8)) {

                RunScript.execute(conn, schema);
            }

            try (var seed = Files.newBufferedReader(
                    Path.of("database/seed.sql"),
                    StandardCharsets.UTF_8)) {

                RunScript.execute(conn, seed);
            }
        }

        var usuarios = new JdbcUsuarioRepository(conexoes);
        var livros = new JdbcLivroRepository(conexoes);

        var emprestimos = new JdbcEmprestimoRepository(
            conexoes, usuarios, livros);

        var multas = new JdbcMultaRepository(conexoes);
        var auditoria = new JdbcAuditoriaRepository(conexoes);
        var hasher = new BCryptPasswordHasher();
        var politicaMulta = new PoliticaMultaPadrao();
        var transacao = new JdbcTransacao(conexoes);

        new ApplicationFactory(
            usuarios,
            livros,
            emprestimos,
            multas,
            hasher,
            auditoria,
            politicaMulta,
            transacao
        ).iniciar();
    }
}
