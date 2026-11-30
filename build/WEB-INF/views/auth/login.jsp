<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Connexion</title></head>
<body>
  <h1>Connexion</h1>

  <%-- Message affiche apres une deconnexion ou une erreur de saisie. --%>
  <p>${message}</p>

  <form method="post" action="${pageContext.request.contextPath}/auth/login">
    <input type="hidden" name="redirect" value="${redirect}">
    <label>E-mail <input type="email" name="email" required></label>
    <label>Mot de passe <input type="password" name="password" required></label>
    <button type="submit">Se connecter</button>
  </form>
</body>
</html>
