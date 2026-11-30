<%@ page contentType="text/html;charset=UTF-8" %><%@ page import="test.controller.Patient" %>
<%!
  private String esc(Object value) {
    if (value == null) return "";
    return value.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
      .replace("\"", "&quot;").replace("'", "&#39;");
  }
%><% Patient patient = (Patient) request.getAttribute("patient"); %>
<!DOCTYPE html><html><head><meta charset="UTF-8"><title>Mon profil</title></head><body>
  <h1>Mon profil patient</h1><p><%= esc(request.getAttribute("message")) %></p>
  <% if (patient != null) { %>
    <p>Nom : <%= esc(patient.getNom()) %></p><p>Prénom : <%= esc(patient.getPrenom()) %></p>
    <p>E-mail : <%= esc(patient.getEmail()) %></p><p>Date de naissance : <%= esc(patient.getDateNaissance()) %></p>
  <% } %>
  <a href="${pageContext.request.contextPath}/auth/logout">Déconnexion</a>
</body></html>
