
package biblioteca.infrastructure.persistence.connection;

import biblioteca.infrastructure.config.DatabaseConfig;
import org.h2.tools.RunScript;

import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica responsável por criar conexões JDBC com o banco de dados.
 *
 * <p>Utiliza as configurações fornecidas pela classe
 * {@link DatabaseConfig} para estabelecer as conexões.</p>
 *
 * <p>Na primeira conexão, executa os scripts SQL de criação
 * da estrutura e inserção dos dados iniciais, quando
 * esses arquivos estiverem disponíveis.</p>
 *
 * <p>O método de obtenção de conexão é sincronizado para
 * controlar o processo de inicialização do banco.</p>
 */
public final class ConnectionFactory {

    /**
     * Indica se a inicialização dos scripts SQL já foi iniciada.
     */
    private static boolean inicializado = false;

    /**
     * Impede a criação de instâncias desta classe utilitária.
     */
    private ConnectionFactory() {
    }

    /**
     * Obtém uma conexão JDBC com o banco de dados.
     *
     * <p>As informações de conexão são recuperadas por meio
     * da classe {@link DatabaseConfig}.</p>
     *
     * <p>Na primeira chamada, realiza a inicialização do banco
     * por meio dos scripts schema.sql e seed.sql, caso existam.</p>
     *
     * @return conexão JDBC estabelecida com o banco de dados
     * @throws SQLException se ocorrer uma falha ao estabelecer
     *                      a conexão com o banco
     */
    public static synchronized Connection getConnection()
            throws SQLException {

        Connection conn = DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUser(),
                DatabaseConfig.getPassword()
        );

        if (!inicializado) {
            inicializado = true;
            inicializarBanco(conn);
        }

        return conn;
    }

    /**
     * Executa os scripts SQL necessários para inicializar
     * a estrutura e os dados do banco.
     *
     * <p>O arquivo schema.sql contém a definição da estrutura,
     * enquanto seed.sql contém os dados iniciais.</p>
     *
     * <p>Os scripts são executados somente quando os respectivos
     * arquivos existem nos caminhos esperados.</p>
     *
     * @param conn conexão JDBC utilizada na execução dos scripts
     * @throws RuntimeException caso ocorra uma falha durante
     *                          a execução dos scripts SQL
     */
    private static void inicializarBanco(Connection conn) {
        try {
            Path schemaPath = resolverCaminho("database/schema.sql");
            Path seedPath = resolverCaminho("database/seed.sql");

            if (Files.exists(schemaPath)) {
                RunScript.execute(
                        conn,
                        new FileReader(
                                schemaPath.toFile(),
                                StandardCharsets.UTF_8
                        )
                );
            }

            if (Files.exists(seedPath)) {
                RunScript.execute(
                        conn,
                        new FileReader(
                                seedPath.toFile(),
                                StandardCharsets.UTF_8
                        )
                );
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erro ao executar scripts SQL iniciais: "
                            + e.getMessage(), e
            );
        }
    }

    /**
     * Resolve o caminho de um arquivo utilizado na
     * inicialização do banco.
     *
     * <p>Primeiro verifica o caminho relativo informado.
     * Caso não exista, utiliza o diretório
     * biblioteca-academica como referência.</p>
     *
     * @param relativo caminho relativo do arquivo
     * @return caminho resolvido para o arquivo solicitado
     */
    private static Path resolverCaminho(String relativo) {

        Path direto = Path.of(relativo);

        if (Files.exists(direto)) {
            return direto;
        }

        return Path.of("biblioteca-academica", relativo);
    }
}
