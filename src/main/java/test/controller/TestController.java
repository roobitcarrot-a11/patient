package test.controller;

import java.util.ArrayList;
import java.util.List;

import autumn.annotation.Controller;
import autumn.annotation.UrlMapping;
import autumn.annotation.WebApiRest;
import autumn.mapping.ModelAndView;
import autumn.mapping.MapFile;
import autumn.mapping.MapSession;

@Controller(path = "/dev")
public class TestController {

    // @UrlMapping(value="test", method="GET")
    // public void test1() {
    // System.out.println("Test GET Ok");
    // }

    // @UrlMapping(value="test", method="POST")
    // public void test2() {
    // System.out.println("Test POST Ok");
    // }

    // @UrlMapping(value = "error", method = "GET")
    // public void error() {
    // System.out.println("Test Error Ok");
    // }

    // @UrlMapping(value = "print", method = "GET")
    // public void print() {
    // System.out.println("Test Print Ok");
    // }

    // @UrlMapping(value = "hello", method = "GET")
    // public String hello() {
    // return "Hello World";
    // }

    @UrlMapping(value = "json-object", method = "GET")
    @WebApiRest
    public TestResponse jsonObject() {
        return new TestResponse("voilà", 3);
    }

    @UrlMapping(value = "json-string", method = "GET")
    @WebApiRest
    public String jsonString() {
        return "String voila";
    }

    @UrlMapping(value = "binding", method = "GET")
    public ModelAndView bindingForms() {
        ModelAndView view = new ModelAndView();
        view.setUrl("test/binding");
        return view;
    }

    @UrlMapping(value = "binding-string", method = "POST")
    @WebApiRest
    public String receiveString(String message) {
        return message;
    }

    @UrlMapping(value = "binding-etudiant", method = "POST")
    public ModelAndView receiveEtudiant(Etudiant etudiant) {
        ModelAndView view = new ModelAndView();
        view.addAttribute("etudiant", etudiant);
        if (etudiant.getPhoto() != null) {
            MapFile photo = etudiant.getPhoto();
            String mimeType = "image/jpeg";
            if ("png".equalsIgnoreCase(photo.getExtension()))
                mimeType = "image/png";
            else if ("gif".equalsIgnoreCase(photo.getExtension()))
                mimeType = "image/gif";
            else if ("webp".equalsIgnoreCase(photo.getExtension()))
                mimeType = "image/webp";
            view.addAttribute("photoDataUri",
                    mimeType + ";base64," + java.util.Base64.getEncoder().encodeToString(photo.getContenu()));
        }
        view.setUrl("test/etudiant-photo");
        return view;
    }

    @UrlMapping(value = "binding-etudiants", method = "POST")
    @WebApiRest
    public List<Etudiant> receiveEtudiants(List<Etudiant> etudiants) {
        return etudiants;
    }

    @UrlMapping(value = "list", method = "GET")
    public ModelAndView fruit() {
        ModelAndView m = new ModelAndView();

        List<String> list = new ArrayList<>();
        list.add("pomme");
        list.add("poire");
        list.add("cerise");

        m.addAttribute("list", list);
        m.setUrl("test/list");

        return m;
    }

    @UrlMapping(value = "test-session", method = "GET")
    public String testSession(MapSession mapSession) {
        mapSession.getHttpSession().setAttribute("message", "Session OK");
        return (String) mapSession.getHttpSession().getAttribute("message");
    }

    @UrlMapping(value = "lire-session", method = "GET")
public String lireSession(MapSession mapSession) {
    Object message = mapSession.getHttpSession().getAttribute("message");
    return message == null ? "Aucune session trouvée" : message.toString();
}
}
