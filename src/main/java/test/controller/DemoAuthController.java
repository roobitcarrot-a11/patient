package test.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import autumn.annotation.Auth;
import autumn.annotation.Controller;
import autumn.annotation.UrlMapping;
import autumn.annotation.WebApiRest;
import autumn.mapping.MapSession;

/**
 * Cas de test de l'annotation @Auth.
 *
 * <ul>
 *   <li>GET /demo/connecte : connecte obligatoire</li>
 *   <li>GET /demo/patient : role PATIENT obligatoire</li>
 *   <li>GET /demo/admin : role ADMIN ou PATIENT obligatoire</li>
 *   <li>GET /demo/admin-json : API JSON, role ADMIN obligatoire</li>
 * </ul>
 */
@Controller(path = "/demo")
public class DemoAuthController {

    @UrlMapping(value = "connecte", method = "GET")
    @Auth
    public String connecte(MapSession mapSession) {
        return "OK, vous etes connecte : " + mapSession.getUserId();
    }

    @UrlMapping(value = "patient", method = "GET")
    @Auth("PATIENT")
    public String espacePatient(MapSession mapSession) {
        return "OK, espace patient pour " + mapSession.getUserId();
    }

    @UrlMapping(value = "admin", method = "GET")
    @Auth({"ADMIN", "PATIENT"})
    public String espaceAdmin() {
        return "OK, espace admin";
    }

    @UrlMapping(value = "admin-json", method = "GET")
    @WebApiRest
    @Auth("ADMIN")
    public Map<String, Object> espaceAdminJson() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Espace admin");
        body.put("role", "ADMIN");
        return body;
    }
}
