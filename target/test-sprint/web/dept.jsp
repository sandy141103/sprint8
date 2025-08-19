<%@ page import="model.Personne" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=>, initial-scale=1.0">
    <title>Document</title>
</head>
<body>
    <%
        Personne personne = (Personne)request.getAttribute("personne");
        String nom = (String)request.getAttribute("nom");
        String age = (String)request.getAttribute("age");
    %>
    <h1>BONJOUR a tous</h1>
    <p> Voici : <%= nom %></p>
    <p>Il a <%= age %> ans.</p>
    <p>numero : <%= personne.getNumero() %></p>
    <p>naissance : <%= personne.getNaissance() %></p>
</body>
</html>