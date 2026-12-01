<%@ page contentType="text/html;charset=UTF-8" %><%@ page import="test.controller.Patient" %>
<%!
  private String esc(Object value) {
    if (value == null) return "";
    return value.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
      .replace("\"", "&quot;").replace("'", "&#39;");
  }
%><% Patient patient = (Patient) request.getAttribute("patient"); %>
<!DOCTYPE html><html><head><meta charset="UTF-8"><title>Fiche patient</title></head><body>
  <h1>Fiche patient</h1>
  <% if (patient != null) { %>
    <dl>
      <dt>Identifiant</dt><dd><%= patient.getId() %></dd>
      <dt>Nom</dt><dd><%= esc(patient.getNom()) %></dd>
      <dt>Prénom</dt><dd><%= esc(patient.getPrenom()) %></dd>
      <dt>E-mail</dt><dd><%= esc(patient.getEmail()) %></dd>
      <dt>Date de naissance</dt><dd><%= esc(patient.getDateNaissance()) %></dd>
      <dt>Rôle</dt><dd><%= esc(patient.getRole()) %></dd>
    </dl>
    <h2>Code QR</h2>
    <img src="<%= esc(request.getAttribute("qrImageUrl")) %>" width="300" height="300" alt="QR code du patient">
    <p>Le QR contient l'identifiant, le nom, le prénom, l'e-mail et la date de naissance.</p>
    <p><a href="${pageContext.request.contextPath}/patients/edit?id=<%= patient.getId() %>">Modifier</a></p>
  <% } else { %>
    <p><%= esc(request.getAttribute("message")) %></p>
  <% } %>
  <p><a href="${pageContext.request.contextPath}/patients">Retour à la liste</a></p>
</body></html>
