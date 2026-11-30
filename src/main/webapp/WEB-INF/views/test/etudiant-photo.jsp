<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Étudiant envoyé</title>
</head>
<body>
    <h1>Étudiant envoyé</h1>
    <p>Nom : ${etudiant.nom}</p>
    <p>Âge : ${etudiant.age}</p>
    <p>E-mail : ${etudiant.email}</p>
    <% if (request.getAttribute("photoDataUri") != null) { %>
        <h2>Photo de ${etudiant.nom}</h2>
        <img src="data:${photoDataUri}" alt="Photo de ${etudiant.nom}" style="max-width: 400px; max-height: 400px;">
    <% } else { %><p>Aucune photo n’a été envoyée.</p><% } %>
    <p><a href="${pageContext.request.contextPath}/dev/binding">Retour aux formulaires</a></p>
</body>
</html>
