package test.controller;

import autumn.annotation.Controller;
import autumn.annotation.UrlMapping;
import autumn.mapping.MapSession;
import autumn.mapping.ModelAndView;

@Controller(path = "/auth")
public class AuthController {
    private final PatientRepository patients = new PatientRepository();

    @UrlMapping(value = "login", method = "GET")
    public ModelAndView loginForm(String redirect) {
        ModelAndView view = new ModelAndView("auth/login");
        view.addAttribute("redirect", redirect == null ? "" : redirect);
        return view;
    }

    @UrlMapping(value = "login", method = "POST")
    public ModelAndView login(String email, String password, String redirect, MapSession session) {
        ModelAndView view = new ModelAndView("auth/login");
        try {
            Patient patient = patients.authenticate(email == null ? "" : email,
                    password == null ? "" : password);
            if (patient == null) {
                view.addAttribute("message", "Adresse e-mail ou mot de passe incorrect.");
                view.addAttribute("redirect", redirect == null ? "" : redirect);
                return view;
            }
            session.login(patient.getEmail(), patient.getRole());
            ModelAndView success = new ModelAndView("auth/login-ok");
            success.addAttribute("user", patient.getEmail());
            success.addAttribute("role", patient.getRole());
            success.addAttribute("redirect", "ADMIN".equals(patient.getRole())
                    ? "/patients" : "/patients/me");
            return success;
        } catch (Exception e) {
            view.addAttribute("message", "Connexion à la base impossible. Vérifiez la configuration JDBC.");
            view.addAttribute("redirect", redirect == null ? "" : redirect);
            return view;
        }
    }

    @UrlMapping(value = "logout", method = "GET")
    public ModelAndView logout(MapSession session) {
        session.logout();
        ModelAndView view = new ModelAndView("auth/login");
        view.addAttribute("message", "Vous êtes déconnecté.");
        return view;
    }
}
