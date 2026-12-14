package com.agrilink.demo.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bounded Jakarta Servlet demonstrating init, doGet, and destroy lifecycle.
 */
public class ProductLookupServlet extends HttpServlet {
    private static final Logger log = LoggerFactory.getLogger(ProductLookupServlet.class);
    private static final Map<String, String> SAMPLES = Map.of(
            "11111111-1111-1111-1111-111111111111", "{\"name\":\"White Magna Teff\",\"price\":9800.00}",
            "22222222-2222-2222-2222-222222222222", "{\"name\":\"White Maize\",\"price\":4200.00}"
    );

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        log.info("ProductLookupServlet initialized.");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String id = request.getParameter("id");
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        if (id == null || !id.matches("[0-9a-fA-F-]{36}")) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"code\":\"VALIDATION_ERROR\",\"message\":\"Valid UUID parameter 'id' is required\"}");
            return;
        }
        String payload = SAMPLES.get(id.toLowerCase());
        if (payload == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("{\"code\":\"NOT_FOUND\",\"message\":\"Sample product not found\"}");
            return;
        }
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write(payload);
    }

    @Override
    public void destroy() {
        log.info("ProductLookupServlet destroyed.");
    }
}
