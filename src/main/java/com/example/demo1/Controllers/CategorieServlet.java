package com.example.demo1.Controllers;

import com.example.demo1.DAO.CategorieDao;
import com.example.demo1.DAO.DepenseDao;
import com.example.demo1.Models.Categorie;
import com.example.demo1.Models.Utilisateur;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "CategorieServlet", urlPatterns = {"/categories", "/categories/ajouter", "/categories/supprimer"})
public class CategorieServlet extends HttpServlet {

    private final CategorieDao categorieDao = new CategorieDao();
    private final DepenseDao depenseDao = new DepenseDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Long userId = (Long) session.getAttribute("userId");
        String action = request.getServletPath();

        if ("/categories/supprimer".equals(action)) {
            String idStr = request.getParameter("id");
            if (idStr != null) {
                Long catId = Long.parseLong(idStr);

                // RÈGLE MÉTIER : Empêcher la suppression si elle est utilisée
                long nbDepenses = depenseDao.compterParCategorie(catId, userId);
                if (nbDepenses > 0) {
                    request.setAttribute("erreur", "Impossible de supprimer la catégorie : elle contient " + nbDepenses + " dépenses liées."); //
                    request.setAttribute("categories", categorieDao.listerParUtilisateur(userId));
                    request.getRequestDispatcher("/WEB-INF/categories/liste.jsp").forward(request, response);
                    return;
                } else {
                    categorieDao.supprimer(catId);
                }
            }
            response.sendRedirect(request.getContextPath() + "/categories?deleted=true");

        } else {
            // Action par défaut : Lister
            List<Categorie> liste = categorieDao.listerParUtilisateur(userId);
            request.setAttribute("categories", liste);
            request.getRequestDispatcher("/WEB-INF/categories/liste.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        Long userId = (Long) session.getAttribute("userId");
        String nom = request.getParameter("nom");

        if (nom == null || nom.trim().isEmpty()) {
            request.setAttribute("erreur", "Le nom de la catégorie ne peut pas être vide.");
            request.setAttribute("categories", categorieDao.listerParUtilisateur(userId));
            request.getRequestDispatcher("/WEB-INF/categories/liste.jsp").forward(request, response);
            return;
        }

        Utilisateur u = new Utilisateur();
        u.setId(userId);

        Categorie c = new Categorie();
        c.setNom(nom.trim());
        c.setUtilisateur(u);

        categorieDao.ajouter(c);
        response.sendRedirect(request.getContextPath() + "/categories?success=true");
    }
}