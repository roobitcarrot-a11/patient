<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Tests de binding</title>
</head>
<body>
    <h1>Tests du binding des formulaires</h1>

    <section>
        <h2>Binding vers une String</h2>
        <form method="post" action="${pageContext.request.contextPath}/dev/binding-string">
            <label for="message">Message</label>
            <input id="message" name="message" type="text" required>
            <button type="submit">Envoyer la String</button>
        </form>
    </section>

    <section>
        <h2>Binding vers un objet Etudiant</h2>
        <form method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/dev/binding-etudiant">
            <label for="nom">Nom</label>
            <input id="nom" name="nom" type="text" required>

            <label for="age">Âge</label>
            <input id="age" name="age" type="number" min="0" required>

            <label for="email">E-mail</label>
            <input id="email" name="email" type="email" required>

            <label for="photo">Photo</label>
            <input id="photo" name="photo" type="file" accept="image/*">

            <button type="submit">Envoyer l'étudiant</button>
        </form>
    </section>

    <section>
        <h2>Binding vers une liste d'Etudiant</h2>
        <p>Les indices commencent à 0 et les champs suivent la forme etudiants[index].attribut.</p>
        <form method="post" action="${pageContext.request.contextPath}/dev/binding-etudiants">
            <fieldset>
                <legend>Étudiant 1</legend>
                <label for="etudiant0-nom">Nom</label>
                <input id="etudiant0-nom" name="etudiants[0].nom" type="text" required>
                <label for="etudiant0-age">Âge</label>
                <input id="etudiant0-age" name="etudiants[0].age" type="number" min="0" required>
                <label for="etudiant0-email">E-mail</label>
                <input id="etudiant0-email" name="etudiants[0].email" type="email" required>
            </fieldset>
            <fieldset>
                <legend>Étudiant 2</legend>
                <label for="etudiant1-nom">Nom</label>
                <input id="etudiant1-nom" name="etudiants[1].nom" type="text" required>
                <label for="etudiant1-age">Âge</label>
                <input id="etudiant1-age" name="etudiants[1].age" type="number" min="0" required>
                <label for="etudiant1-email">E-mail</label>
                <input id="etudiant1-email" name="etudiants[1].email" type="email" required>
            </fieldset>
            <button type="submit">Envoyer la liste</button>
        </form>
    </section>
</body>
</html>
