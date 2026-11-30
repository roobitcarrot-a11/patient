<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Connexion reussie</title></head>
<body>
  <h1>Connexion reussie</h1>

  <p>Utilisateur : ${user}</p>
  <p>Rôle : ${role}</p>

  <p>
    <a href="${pageContext.request.contextPath}${redirect}">Continuer</a>
    |
    <a href="${pageContext.request.contextPath}/auth/logout">Se deconnecter</a>
  </p>

</body>
</html>
