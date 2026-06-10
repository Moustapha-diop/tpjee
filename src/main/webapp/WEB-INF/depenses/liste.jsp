<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mes Dépenses</title>
    <script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="bg-gray-100 font-sans">
<nav class="bg-white shadow mb-6">
    <div class="max-w-7xl mx-auto px-4 py-4 flex justify-between items-center">
        <h1 class="text-xl font-bold text-gray-800">Tracker de Dépenses</h1>
        <div class="space-x-4 flex items-center">
            <span class="text-gray-600">Bienvenue, <strong class="text-gray-800">${sessionScope.userEmail}</strong></span>
            <a href="${pageContext.request.contextPath}/depenses" class="text-blue-600 font-medium">Dépenses</a>
            <a href="${pageContext.request.contextPath}/categories" class="text-gray-600 hover:text-blue-600 font-medium">Catégories</a>
            <a href="${pageContext.request.contextPath}/logout" class="bg-red-500 text-white px-3 py-1.5 rounded hover:bg-red-600 transition text-sm">Déconnexion</a>
        </div>
    </div>
</nav>

<main class="max-w-7xl mx-auto px-4">
    <div class="bg-white p-4 rounded-lg shadow mb-6">
        <h3 class="text-lg font-semibold mb-3 text-gray-700">Filtres et Recherche</h3>
        <form action="${pageContext.request.contextPath}/depenses" method="GET" class="grid grid-cols-1 md:grid-cols-4 gap-4">
            <div>
                <label class="block text-xs text-gray-500 mb-1">Recherche (Description)</label>
                <input type="text" name="recherche" value="${param.recherche}" placeholder="Mot-clé..." class="w-full text-sm border p-2 rounded">
            </div>
            <div>
                <label class="block text-xs text-gray-500 mb-1">Catégorie</label>
                <select name="categorieId" class="w-full text-sm border p-2 rounded">
                    <option value="">Toutes</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat.id}" ${param.categorieId == cat.id ? 'selected' : ''}>${cat.nom}</option>
                    </c:forEach>
                </select>
            </div>
            <div>
                <label class="block text-xs text-gray-500 mb-1">Date Début</label>
                <input type="date" name="dateDebut" value="${param.dateDebut}" class="w-full text-sm border p-2 rounded">
            </div>
            <div>
                <label class="block text-xs text-gray-500 mb-1">Date Fin</label>
                <input type="date" name="dateFin" value="${param.dateFin}" class="w-full text-sm border p-2 rounded">
            </div>
            <div class="md:col-span-4 flex justify-end space-x-2">
                <a href="${pageContext.request.contextPath}/depenses" class="bg-gray-200 text-gray-700 px-4 py-2 rounded text-sm hover:bg-gray-300">Réinitialiser</a>
                <button type="submit" class="bg-blue-600 text-white px-4 py-2 rounded text-sm hover:bg-blue-700">Filtrer</button>
            </div>
        </form>
    </div>

    <div class="flex justify-between items-center mb-4">
        <h2 class="text-xl font-bold text-gray-800">Historique des dépenses</h2>
        <a href="${pageContext.request.contextPath}/depenses/ajouter" class="bg-blue-600 text-white px-4 py-2 rounded-lg font-medium hover:bg-blue-700 transition">+ Ajouter une dépense</a>
    </div>

    <c:if test="${not empty erreur}">
        <div class="bg-red-100 border-l-4 border-red-500 text-red-700 p-3 mb-4">${erreur}</div>
    </c:if>

    <div class="bg-white rounded-lg shadow overflow-hidden">
        <table class="w-full text-left border-collapse">
            <thead>
            <tr class="bg-gray-50 border-b border-gray-200 text-gray-600 font-semibold text-sm">
                <th class="p-4">Date</th>
                <th class="p-4">Description</th>
                <th class="p-4">Catégorie</th>
                <th class="p-4">Lieu</th>
                <th class="p-4 text-right">Montant (${sessionScope.userDevise})</th>
                <th class="p-4 text-center">Actions</th>
            </tr>
            </thead>
            <tbody class="divide-y divide-gray-100 text-sm text-gray-700">
            <c:choose>
                <c:when test="${empty depenses}">
                    <tr>
                        <td colspan="6" class="p-8 text-center text-gray-400">Aucune dépense enregistrée correspondant à ces critères.</td>
                    </tr>
                </c:when>
                <c:otherwise>
                    <c:forEach var="dep" items="${depenses}">
                        <tr class="hover:bg-gray-50">
                            <td class="p-4"><fmt:formatDate value="${dep.date}" pattern="dd/MM/yyyy" /></td>
                            <td class="p-4 font-medium">${dep.description}</td>
                            <td class="p-4"><span class="bg-gray-100 text-gray-800 px-2 py-1 rounded text-xs">${dep.categorie.nom}</span></td>
                            <td class="p-4 text-gray-500">${not empty dep.lieu ? dep.lieu : '-'}</td>
                            <td class="p-4 text-right font-semibold text-gray-900">
                                <fmt:formatNumber value="${dep.montant}" type="number" maxFractionDigits="2"/>
                            </td>
                            <td class="p-4 text-center">
                                <a href="${pageContext.request.contextPath}/depenses/supprimer?id=${dep.id}" onclick="return confirm('Confirmer la suppression ?')" class="text-red-500 hover:text-red-700 font-medium">Supprimer</a>
                            </td>
                        </tr>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
            </tbody>
        </table>
    </div>
</main>
</body>
</html>