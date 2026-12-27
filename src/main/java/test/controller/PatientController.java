package test.controller;

import java.util.Arrays;
import java.util.List;
import autumn.annotation.Auth;
import autumn.annotation.Controller;
import autumn.annotation.UrlMapping;
import autumn.mapping.MapSession;
import autumn.mapping.ModelAndView;

@Controller(path = "/patients")
public class PatientController {
    private final PatientRepository patients = new PatientRepository();

    @UrlMapping(value = "", method = "GET")
    @Auth("ADMIN")
    public ModelAndView list() {
        ModelAndView view = new ModelAndView("patients/list");
        try {
            view.addAttribute("patients", patients.findAll());
        } catch (Exception e) {
            view.addAttribute("message", "Impossible de charger les patients. Vérifiez la base de données.");
        }
        return view;
    }

    @UrlMapping(value = "detail", method = "GET")
    @Auth("ADMIN")
    public ModelAndView detail(String id) {
        try {
            Patient patient = patients.findById(Long.parseLong(id));
            if (patient == null) return notFound();
            PatientQrGenerator.generate(patient);
            ModelAndView view = new ModelAndView("patients/detail");
            view.addAttribute("patient", patient);
            view.addAttribute("qrImageUrl", PatientQrGenerator.publicUrl(patient.getId()));
            return view;
        } catch (Exception e) {
            ModelAndView view = notFound();
            view.addAttribute("message", "Fiche/QR indisponible : " + message(e));
            return view;
        }
    }

    @UrlMapping(value = "new", method = "GET")
    @Auth("ADMIN")
    public ModelAndView newForm() {
        ModelAndView view = new ModelAndView("patients/form");
        view.addAttribute("patient", new Patient());
        view.addAttribute("roles", Arrays.asList("PATIENT", "ADMIN"));
        view.addAttribute("action", "create");
        return view;
    }

    @UrlMapping(value = "create", method = "POST")
    @Auth("ADMIN")
    public ModelAndView create(String nom, String prenom, String email, String password,
            String dateNaissance, String role) {
        long id;
        try {
            validate(nom, prenom, email, dateNaissance, role);
            id = patients.create(nom, prenom, email, password, dateNaissance, role);
        } catch (Exception e) {
            return formError("patients/form", "create", "Création impossible : " + message(e), 0L, nom,
                    prenom, email, dateNaissance, role);
        }
        try {
            PatientQrQueue.publish(id);
            return listWithMessage("Patient créé. La génération du QR a été envoyée à RabbitMQ.");
        } catch (Exception e) {
            return listWithMessage("Patient créé, mais l'envoi à RabbitMQ a échoué. Vérifiez le broker : " + message(e));
        }
    }

    @UrlMapping(value = "edit", method = "GET")
    @Auth("ADMIN")
    public ModelAndView editForm(String id) {
        try {
            Patient patient = patients.findById(Long.parseLong(id));
            if (patient == null) return notFound();
            ModelAndView view = new ModelAndView("patients/form");
            view.addAttribute("patient", patient);
            view.addAttribute("roles", Arrays.asList("PATIENT", "ADMIN"));
            view.addAttribute("action", "update");
            return view;
        } catch (Exception e) {
            return notFound();
        }
    }

    @UrlMapping(value = "update", method = "POST")
    @Auth("ADMIN")
    public ModelAndView update(String id, String nom, String prenom, String email,
            String password, String dateNaissance, String role) {
        long patientId;
        try {
            validate(nom, prenom, email, dateNaissance, role);
            patientId = Long.parseLong(id);
            patients.update(patientId, nom, prenom, email, password, dateNaissance, role);
        } catch (Exception e) {
            long failedId = 0L;
            try { failedId = Long.parseLong(id); } catch (Exception ignored) { }
            return formError("patients/form", "update", "Modification impossible : " + message(e), failedId, nom,
                    prenom, email, dateNaissance, role);
        }
        try {
            PatientQrGenerator.generate(patient(patientId, nom, prenom, email, dateNaissance, role));
            return list();
        } catch (Exception e) {
            return listWithMessage("Patient modifié, mais le QR n'a pas pu être actualisé : " + message(e));
        }
    }

    @UrlMapping(value = "delete", method = "POST")
    @Auth("ADMIN")
    public ModelAndView delete(String id) {
        try {
            long patientId = Long.parseLong(id);
            patients.delete(patientId);
            try {
                PatientQrGenerator.delete(patientId);
                return list();
            } catch (Exception qrError) {
                return listWithMessage("Patient supprimé, mais son fichier QR n'a pas pu être supprimé.");
            }
        } catch (Exception e) {
            ModelAndView view = list();
            view.addAttribute("message", "Suppression impossible.");
            return view;
        }
    }

    @UrlMapping(value = "me", method = "GET")
    @Auth("PATIENT")
    public ModelAndView myProfile(MapSession session) {
        ModelAndView view = new ModelAndView("patients/profile");
        try {
            view.addAttribute("patient", patients.findByEmail(String.valueOf(session.getUserId())));
        } catch (Exception e) {
            view.addAttribute("message", "Impossible de charger votre profil.");
        }
        return view;
    }

    private static void validate(String nom, String prenom, String email, String date, String role) {
        if (blank(nom) || blank(prenom) || blank(email) || blank(date))
            throw new IllegalArgumentException("Tous les champs obligatoires doivent être renseignés.");
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("Adresse e-mail invalide.");
        if (!"ADMIN".equals(role) && !"PATIENT".equals(role))
            throw new IllegalArgumentException("Rôle invalide.");
        java.time.LocalDate.parse(date);
    }

    private static boolean blank(String value) { return value == null || value.trim().isEmpty(); }

    private static Patient patient(long id, String nom, String prenom, String email,
            String dateNaissance, String role) {
        Patient patient = new Patient();
        patient.setId(id); patient.setNom(nom); patient.setPrenom(prenom);
        patient.setEmail(email); patient.setDateNaissance(dateNaissance); patient.setRole(role);
        return patient;
    }

    private ModelAndView listWithMessage(String message) {
        ModelAndView view = list();
        view.addAttribute("message", message);
        return view;
    }

    private static String message(Exception e) {
        if (e instanceof IllegalArgumentException) return e.getMessage();
        if (e instanceof java.sql.SQLException && ((java.sql.SQLException) e).getSQLState() != null
                && ((java.sql.SQLException) e).getSQLState().startsWith("23"))
            return "cette adresse e-mail existe déjà.";
        return "vérifiez les données et la configuration de la base.";
    }

    private ModelAndView formError(String template, String action, String error, long id, String nom,
            String prenom, String email, String date, String role) {
        Patient patient = new Patient();
        patient.setId(id);
        patient.setNom(nom); patient.setPrenom(prenom); patient.setEmail(email);
        patient.setDateNaissance(date); patient.setRole(role);
        ModelAndView view = new ModelAndView(template);
        view.addAttribute("patient", patient);
        view.addAttribute("roles", Arrays.asList("PATIENT", "ADMIN"));
        view.addAttribute("action", action);
        view.addAttribute("message", error);
        return view;
    }

    private ModelAndView notFound() {
        ModelAndView view = new ModelAndView("patients/list");
        view.addAttribute("patients", List.of());
        view.addAttribute("message", "Patient introuvable.");
        return view;
    }
}
