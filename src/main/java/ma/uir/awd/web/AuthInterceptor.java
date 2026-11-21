package ma.uir.awd.web;

import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.AbstractInterceptor;

import java.util.Map;

/**
 * Protège les espaces /client, /agent et /admin :
 * - pas connecté          -> page de connexion
 * - connecté, mauvais rôle -> page « accès interdit »
 * Le rôle attendu est donné dans struts.xml (param « role »).
 */
public class AuthInterceptor extends AbstractInterceptor {

    private String role;

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String intercept(ActionInvocation invocation) throws Exception {
        Map<String, Object> session = invocation.getInvocationContext().getSession();
        if (session == null || session.get(BaseAction.SESSION_ID) == null) {
            return "login";
        }
        if (role != null && !role.equals(session.get(BaseAction.SESSION_ROLE))) {
            return "interdit";
        }
        return invocation.invoke();
    }
}
