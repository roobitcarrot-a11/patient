package test.controller;

import autumn.annotation.Controller;
import autumn.annotation.UrlMapping;
import autumn.mapping.ModelAndView;

/** Point d'entrée de l'application : affiche le formulaire de connexion. */
@Controller(path = "/")
public class HomeController {
    @UrlMapping(value = "", method = "GET")
    public ModelAndView home() {
        return new ModelAndView("auth/login");
    }
}
