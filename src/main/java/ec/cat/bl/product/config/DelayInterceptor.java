package ec.cat.bl.product.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class DelayInterceptor implements HandlerInterceptor {

    private final long delayMs;

    public DelayInterceptor(@Value("${app.delay-ms:0}") long delayMs) {
        this.delayMs = delayMs;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) {
        if (delayMs > 0) {
            log.debug("Aplicando retardo simulado de {} ms a {} {}",
                    delayMs, request.getMethod(), request.getRequestURI());
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupción durante el retardo simulado", e);
            }
        }
        return true;
    }

}
