package br.edu.biblioteca.infrastructure.persistence.jdbc;

import br.edu.biblioteca.infrastructure.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.lang.reflect.Proxy;
import java.lang.reflect.InvocationTargetException;

/** Gerencia conexoes independentes e transacionais. */
public final class JdbcConnectionFactory {

    private final ThreadLocal<Connection> conexaoAtual =
        new ThreadLocal<>();

    private final String url;
    private final String usuario;
    private final String senha;

    /** Utiliza as configuracoes padrao da aplicacao. */
    public JdbcConnectionFactory() {
        this(DatabaseConfig.getUrl(),
             DatabaseConfig.getUser(),
             DatabaseConfig.getPassword());
    }

    /**
     * Permite configurar uma conexao independente.
     *
     * @param url URL JDBC
     * @param usuario usuario do banco
     * @param senha senha do banco
     */
    public JdbcConnectionFactory(
            String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    Connection abrirFisica() throws SQLException {
        return DriverManager.getConnection(
            url,
            usuario,
            senha
        );
    }

    Connection obterTransacao() {
        return conexaoAtual.get();
    }

    void vincular(Connection conexao) {
        conexaoAtual.set(conexao);
    }

    void desvincular() {
        conexaoAtual.remove();
    }

    /**
     * Obtém uma conexão independente ou reutiliza a conexão transacional da thread. O fechamento do proxy transacional é controlado pelo gerenciador da transação.
     * @return conexão JDBC
     * @throws SQLException se não for possível abrir a conexão
     */
    public Connection abrir() throws SQLException {

        Connection atual = conexaoAtual.get();

        if (atual == null) {
            return abrirFisica();
        }

        return (Connection) Proxy.newProxyInstance(
            Connection.class.getClassLoader(),
            new Class<?>[]{Connection.class},
            (proxy, metodo, argumentos) -> {

                if (metodo.getName().equals("close")) {
                    return null;
                }

                try {
                    return metodo.invoke(atual, argumentos);
                } catch (InvocationTargetException e) {
                    throw e.getCause();
                }
            }
        );
    }
}
