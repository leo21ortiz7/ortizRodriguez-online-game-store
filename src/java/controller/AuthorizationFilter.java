
package controller;

import business.User;
import java.io.IOException;
import java.util.Map;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class AuthorizationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = uri.substring(contextPath.length());

        HttpSession session = req.getSession(false);

        User myUser = null;
        Map<String, ?> userRoles = null;

        if (session != null) {
            myUser = (User) session.getAttribute("myUser");
            userRoles = (Map<String, ?>) session.getAttribute("userRoles");
        }

        boolean loggedIn = myUser != null && userRoles != null;
        boolean isCustomer = loggedIn && userRoles.containsKey("CUSTOMER");
        boolean isDeveloper = loggedIn && userRoles.containsKey("DEVELOPER");

        // Customer-only controllers and pages
        if (path.equals("/Customer") || path.startsWith("/customer/")) {

            if (!isCustomer) {
                denyAccess(req, res, loggedIn);
                return;
            }
        }

        // Developer-only controllers and pages
        else if (path.equals("/Developer") || path.startsWith("/developer/")) {

            if (!isDeveloper) {
                denyAccess(req, res, loggedIn);
                return;
            }
        }

        // Shared private controller and pages
        else if (path.equals("/Private") || path.startsWith("/private/")) {

            if (!isCustomer && !isDeveloper) {
                denyAccess(req, res, loggedIn);
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private void denyAccess(HttpServletRequest request,
            HttpServletResponse response, boolean loggedIn)
            throws IOException {

        if (!loggedIn) {
            response.sendRedirect(
                    request.getContextPath() + "/Public?action=viewLogin");
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "You do not have permission to access this resource.");
        }
    }

    @Override
    public void destroy() {
    }
}
