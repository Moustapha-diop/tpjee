

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Ajouter une dépense</title>
    <script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="bg-gray-100 flex items-center justify-center min-h-screen py-8">
<div class="bg-white p-8 rounded-lg shadow-md w-full max-w-lg">
    <h2 class="text-xl font-bold mb-6 text-gray-800">Nouvelle dépense</h2>

    <c:if test="${not empty erreur}">
        <div class="bg-red-100 border border-red-400 text-red-700 px-4 py-2 rounded mb-4">${erreur}</div>
    </c:if>

    <form action="${pageContext.request.contextPath}/depenses/ajouter" method="POST" class="space-y-4">
        <div class="grid grid-cols-2 gap-4">
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Montant (${sessionScope.userDevise}) *</label>
                <input type="number" step="0.01" name="montant" required class="w-full border p-2 rounded focus:ring-2 focus:ring-blue-500">
            </div>
            <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">Date (Vide = Aujourd'hui)</label>
                <input type="date" name="date" class="w-full border p-2 rounded focus:ring-2 focus:ring-blue-500">
            </div>
        </div>

        <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Catégorie *</label>
            <select name="categorieId" required class="w-full border p-2 rounded focus:ring-2 focus:ring-blue-500">
                <option value="">-- Choisir --</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.id}">${cat.nom}</option>
                </c:forEach>
            </select>
        </div>

        <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Description *</label>
            <input type="text" name="description" required placeholder="Ex: Courses mensuelles" class="w-full border p-2 rounded focus:ring-2 focus:ring-blue-500">
        </div>

        <div class="border-t pt-4">
            <p class="text-xs font-semibold text-gray-400 uppercase mb-2">Champs Optionnels</p>
            <div class="grid grid-cols-2 gap-4">
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Lieu</label>
                    <input type="text" name="lieu" placeholder="Ex: Supermarché" class="w-full border p-2 rounded focus:ring-2 focus:ring-blue-500">
                </div>
                <div>
                    <label class="block text-sm font-medium text-gray-700 mb-1">Moyen de paiement</label>
                    <select name="moyenPaiement" class="w-full border p-2 rounded focus:ring-2 focus:ring-blue-500">
                        <option value="">Non spécifié</option>
                        <option value="Espèces">Espèces</option>
                        <option value="Carte">Carte bancaire</option>
                        <option value="Mobile Money">Mobile Money (Wave/Orange)</option>
                    </select>
                </div>
            </div>
        </div>

        <div class="flex justify-end space-x-3 pt-4">
            <a href="${pageContext.request.contextPath}/depenses" class="bg-gray-200 text-gray-700 px-4 py-2 rounded hover:bg-gray-300">Annuler</a>
            <button type="submit" class="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700">Enregistrer</button>
        </div>
    </form>
</div>
</body>
</html>