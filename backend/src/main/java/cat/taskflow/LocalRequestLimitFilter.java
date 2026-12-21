package cat.taskflow;

import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Límit general de l'única instància local. No confia en capçalera d'IP. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LocalRequestLimitFilter extends OncePerRequestFilter {
    private final RequestBudget budget = new RequestBudget(300, 10);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        long retry = budget.acquire();
        if (retry == 0) {
            chain.doFilter(request, response);
            return;
        }
        response.setStatus(429);
        response.setHeader("Retry-After", Long.toString(retry));
        response.setHeader("Cache-Control", "no-store");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"error\":\"Massa peticions; torna-ho a provar més tard\"}");
    }
}
