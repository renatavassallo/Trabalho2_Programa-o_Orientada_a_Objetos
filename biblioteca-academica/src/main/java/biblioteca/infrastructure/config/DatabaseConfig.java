
package biblioteca.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Centraliza a leitura das configurações de conexão com o banco
 * de dados da biblioteca.
 *
 * <p>As configurações são carregadas do arquivo
 * application.properties, localizado nos recursos
 * da aplicação.</p>
 *
 * <p>Permite acessar a URL, o usuário e a senha do banco
 * sem manter essas informações diretamente nas classes
 * responsáveis pela persistência.</p>
 */
public final class DatabaseConfig {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = DatabaseConfig.class.getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "Arquivo application.properties não encontrado.");
            }

            PROPERTIES.load(input);

        } catch (IOException e) {
            throw new ExceptionInInitializerError(
                    "Erro ao carregar application.properties: "
                            + e.getMessage());
        }
    }

    /**
     * Impede a criação de instâncias desta classe utilitária.
     */
    private DatabaseConfig() {
    }

    /**
     * Obtém a URL de conexão configurada.
     *
     * @return URL JDBC do banco de dados
     */
    public static String getUrl() {
        return PROPERTIES.getProperty("db.url");
    }

    /**
     * Obtém o usuário configurado para conexão.
     *
     * @return usuário de acesso ao banco
     */
    public static String getUser() {
        return PROPERTIES.getProperty("db.user");
    }

    /**
     * Obtém a senha configurada para conexão.
     *
     * @return senha de acesso ao banco
     */
    public static String getPassword() {
        return PROPERTIES.getProperty("db.password");
    }
}