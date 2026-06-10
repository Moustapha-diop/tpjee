<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Inscription - Gestion des Dépenses</title>
    <script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="bg-gray-50 flex items-center justify-center h-screen">
<div class="bg-white p-8 rounded-lg shadow-md w-full max-w-md">
    <h2 class="text-2xl font-bold mb-6 text-center text-gray-800">Créer un compte</h2>

    <c:if test="${not empty erreur}">
        <div class="bg-red-100 border border-red-400 text-red-700 px-4 py-2 rounded mb-4">${erreur}</div>
    </c:if>

    <form action="${pageContext.request.contextPath}/register" method="POST" class="space-y-4">
        <div>
            <label class="block text-gray-700 font-medium mb-1">Nom d'affichage</label>
            <input type="text" name="nom" required class="w-full border border-gray-300 px-3 py-2 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500">
        </div>
        <div>
            <label class="block text-gray-700 font-medium mb-1">Email</label>
            <input type="email" name="email" required class="w-full border border-gray-300 px-3 py-2 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500">
        </div>
        <div>
            <label class="block text-gray-700 font-medium mb-1">Mot de passe</label>
            <input type="password" name="password" required class="w-full border border-gray-300 px-3 py-2 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500">
        </div>
        <button type="submit" class="w-full bg-green-600 text-white py-2 rounded-lg font-semibold hover:bg-green-700 transition">S'inscrire</button>
    </form>
    <p class="mt-4 text-center text-sm text-gray-600">
        Déjà inscrit ? <a href="${pageContext.request.contextPath}/login" class="text-blue-600 hover:underline">Se connecter</a>
    </p>
</div>
</body>
</html>