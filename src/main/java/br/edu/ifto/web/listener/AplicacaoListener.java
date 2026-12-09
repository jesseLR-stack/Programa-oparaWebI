package br.edu.ifto.web.listener;

import br.edu.ifto.web.config.ConnectionFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

/**
 * Na inicialização da aplicação:
 * - registra no ServletContext o atributo "inicioAplicacao";
 * - testa a conexão com o PostgreSQL ("bancoDisponivel").
 */
public class AplicacaoListener implements ServletContextListener {
    private static final Logger LOG = Logger.getLogger(AplicacaoListener.class.getName());
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext contexto = sce.getServletContext();

        String inicio = LocalDateTime.now().format(FORMATO);
        contexto.setAttribute("inicioAplicacao", inicio);

        // Garante que o contador exista mesmo antes da primeira sessão
        SessaoListener.contador(contexto);

        boolean ok = ConnectionFactory.testarConexao();
        contexto.setAttribute("bancoDisponivel", ok);
        if (ok) {
            LOG.info("Conexão com o PostgreSQL OK: " + ConnectionFactory.getUrl());
        } else {
            LOG.severe("Não foi possível conectar ao PostgreSQL: " + ConnectionFactory.getUrl());
        }
        LOG.info("Aplicação iniciada em " + inicio);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOG.info("Aplicação finalizada.");
    }
}
