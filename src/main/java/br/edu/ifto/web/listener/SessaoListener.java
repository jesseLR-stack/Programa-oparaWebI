package br.edu.ifto.web.listener;

import java.util.concurrent.atomic.AtomicInteger;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

/**
 * Mantém no ServletContext (atributo "sessoesAtivas") a quantidade de sessões ativas.
 * Várias requisições podem criar/destruir sessões ao mesmo tempo, por isso o contador
 * é um AtomicInteger (incremento/decremento atômicos, sem perder atualizações).
 */
public class SessaoListener implements HttpSessionListener {
    public static final String ATRIBUTO = "sessoesAtivas";

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        contador(se.getSession().getServletContext()).incrementAndGet();
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        // nunca fica negativo
        contador(se.getSession().getServletContext()).updateAndGet(v -> v > 0 ? v - 1 : 0);
    }

    /** Obtém o contador do contexto, criando-o uma única vez (bloco sincronizado). */
    static AtomicInteger contador(ServletContext contexto) {
        Object atual = contexto.getAttribute(ATRIBUTO);
        if (atual instanceof AtomicInteger) return (AtomicInteger) atual;
        synchronized (SessaoListener.class) {
            atual = contexto.getAttribute(ATRIBUTO);
            if (atual instanceof AtomicInteger) return (AtomicInteger) atual;
            AtomicInteger novo = new AtomicInteger(0);
            contexto.setAttribute(ATRIBUTO, novo);
            return novo;
        }
    }
}
