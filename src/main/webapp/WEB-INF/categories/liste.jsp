<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mes Catégories</title>
    <script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="bg-gray-100 font-sans">
<nav class="bg-white shadow mb-6">
    <div class="max-w-7xl mx-auto px-4 py-4 flex justify-between items-center">
        <h1 class="text-xl font-bold text-gray-800">Tracker de Dépenses</h1>
        <div class="space-x-4 flex items-center">
            <span class="text-gray-600">Bienvenue, <strong class="text-gray-800">${sessionScope.userEmail}</strong></span>
            <a href="${pageContext.request.contextPath}/depenses" class="text-gray-600 hover:text-blue-600 font-medium">Dépenses</a>
            <a href="${pageContext.request.contextPath}/categories" class="text-blue-600 font-medium">Catégories</a>
            <a href="${pageContext.request.contextPath}/logout" class="bg-red-500 text-white px-3 py-1.5 rounded hover:bg-red-600 transition text-sm">Déconnexion</a>
        </div>
    </div>
</nav>

<main class="max-w-4xl mx-auto px-4">
    <h2 class="text-xl font-bold text-gray-800 mb-6">Gestion des Catégories</h2>

    <div class="bg-white p-4 rounded-lg shadow mb-6">
        <h3 class="text-md font-semibold mb-3 text-gray-700">Créer une catégorie personnalisée</h3>
        <form action="${pageContext.request.contextPath}/categories/ajouter" method="POST" class="flex gap-3">
            <input type="text" name="nom" required placeholder="Nom de la catégorie (Ex: Cadeaux)" class="flex-1 border px-3 py-2 rounded focus:outline-none focus:ring-2 focus:ring-blue-500 text-sm">
            <button type="submit" class="bg-green-600 text-white px-4 py-2 rounded text-sm font-medium hover:bg-green-700">Ajouter</button>
        </form>
    </div>

    <c:if test="${not empty erreur}">
        <div class="bg-red-100 border-l-4 border-red-500 text-red-700 p-4 rounded shadow mb-6 text-sm">
            <strong>Attention :</strong> ${erreur}
        </div>
    </c:if>

    <div class="bg-white rounded-lg shadow overflow-hidden">
        <table class="w-full text-left border-collapse">
            <thead>
            <tr class="bg-gray-50 border-b border-gray-200 text-gray-600 font-semibold text-sm">
                <th class="p-4">Nom de la Catégorie</th>
                <th class="p-4 text-center">Actions</th>
            </tr>
            </thead>
            <tbody class="divide-y divide-gray-100 text-sm text-gray-700">
            <c:forEach var="cat" items="${categories}">
                <tr class="hover:bg-gray-50">
                    <td class="p-4 font-medium text-gray-900">${cat.nom}</td>
                    <td class="p-4 text-center">
                        <a href="${pageContext.request.contextPath}/categories/supprimer?id=${cat.id}" class="text-red-500 hover:text-red-700 font-medium">Supprimer</a>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</main>
</body>
</html>