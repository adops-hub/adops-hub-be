package adops.adops_hub.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;

/** 403 as RFC 9457 JSON, for denials raised by the filter chain. */
public class ProblemDetailAccessDeniedHandler implements AccessDeniedHandler {

    private static final String BODY = """
            {"title":"Access denied","status":403,"detail":"You do not have permission to perform this action"}""";

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException exception) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/problem+json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(BODY);
    }
}