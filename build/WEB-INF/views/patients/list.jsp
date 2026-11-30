<%@ page contentType="text/html;charset=UTF-8" %><%@ page import="java.util.List,test.controller.Patient" %>
<%!
  private String esc(Object value) {
    if (value == null) return "";
    return value.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
      .replace("\"", "&quot;").replace("'", "&#39;");
  }
%>
<!DOCTYPE html><html><head><meta charset="UTF-8"><title>Patients</title></head><body>
  <h1>Gestion des patients</h1><p><%= esc(request.getAttribute("message")) %></p>
  <p><a href="${pageContext.request.contextPath}/patients/new">Créer un patient</a> |
     <a href="${pageContext.request.contextPath}/auth/logout">Déconnexion</a></p>
  <table border="1" cellpadding="6"><thead><tr><th>ID</th><th>Nom</th><th>Prénom</th><th>E-mail</th><th>Date de naissance</th><th>Rôle</th><th>Actions</th></tr></thead><tbody>
  <% List<Patient> patients = (List<Patient>) request.getAttribute("patients");
     if (patients != null) for (Patient p : patients) { %>
    <tr><td><a href="${pageContext.request.contextPath}/patients/detail?id=<%= p.getId() %>"><%= p.getId() %></a></td>
      <td><%= esc(p.getNom()) %></td><td><%= esc(p.getPrenom()) %></td><td><%= esc(p.getEmail()) %></td>
      <td><%= esc(p.getDateNaissance()) %></td><td><%= esc(p.getRole()) %></td><td>
        <a href="${pageContext.request.contextPath}/patients/edit?id=<%= p.getId() %>">Modifier</a>
        <form method="post" action="${pageContext.request.contextPath}/patients/delete" style="display:inline">
          <input type="hidden" name="id" value="<%= p.getId() %>"><button type="submit">Supprimer</button>
        </form>
      </td></tr>
  <% } %>
  </tbody></table>
</body></html>
