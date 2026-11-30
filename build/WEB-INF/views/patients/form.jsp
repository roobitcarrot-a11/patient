<%@ page contentType="text/html;charset=UTF-8" %><%@ page import="test.controller.Patient,java.util.List" %>
<%!
  private String esc(Object value) {
    if (value == null) return "";
    return value.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
      .replace("\"", "&quot;").replace("'", "&#39;");
  }
%><%
  Patient patient = (Patient) request.getAttribute("patient");
  String action = (String) request.getAttribute("action");
  boolean create = "create".equals(action);
  List<String> roles = (List<String>) request.getAttribute("roles");
%>
<!DOCTYPE html><html><head><meta charset="UTF-8"><title>Patient</title></head><body>
  <h1><%= create ? "Créer un patient" : "Modifier un patient" %></h1>
  <p><%= esc(request.getAttribute("message")) %></p>
  <form method="post" action="${pageContext.request.contextPath}/patients/<%= esc(action) %>">
    <input type="hidden" name="id" value="<%= patient.getId() %>">
    <label>Nom <input name="nom" required value="<%= esc(patient.getNom()) %>"></label><br>
    <label>Prénom <input name="prenom" required value="<%= esc(patient.getPrenom()) %>"></label><br>
    <label>E-mail <input type="email" name="email" required value="<%= esc(patient.getEmail()) %>"></label><br>
    <label>Mot de passe <input type="password" name="password" <%= create ? "required" : "" %> minlength="8"></label>
    <% if (!create) { %><small>Laisser vide pour conserver le mot de passe actuel.</small><% } %><br>
    <label>Date de naissance <input type="date" name="dateNaissance" required value="<%= esc(patient.getDateNaissance()) %>"></label><br>
    <label>Rôle <select name="role"><% if (roles != null) for (String role : roles) { %>
      <option value="<%= esc(role) %>" <%= role.equals(patient.getRole()) ? "selected" : "" %>><%= esc(role) %></option>
    <% } %></select></label><br>
    <button type="submit">Enregistrer</button>
  </form>
  <p><a href="${pageContext.request.contextPath}/patients">Retour à la liste</a></p>
</body></html>
