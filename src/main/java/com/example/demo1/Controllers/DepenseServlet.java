package com.example.demo1.Controllers;

import com.example.demo1.DAO.CategorieDao;
import com.example.demo1.DAO.DepenseDao;
import com.example.demo1.Models.Categorie;
import com.example.demo1.Models.Depense;
import com.example.demo1.Models.Utilisateur;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@WebServlet(name = "DepenseServlet", urlPatterns = {"/depenses", "/depenses/ajouter", "/depenses/modifier", "/depenses/supprimer"})
public class DepenseServlet extends HttpServlet {

    private final DepenseDao depenseDao = new DepenseDao();
    private final CategorieDao categorieDao = new CategorieDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Contrôle d'accès systématique (Isolation des données)
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Long userId = (Long) session.getAttribute("userId");
        String action = request.getServletPath();

        if ("/depenses/ajouter".equals(action)) {
            // Envoyer la liste des catégories de l'utilisateur pour le champ <select>
            request.setAttribute("categories", categorieDao.listerParUtilisateur(userId));
            request.getRequestDispatcher("/WEB-INF/depenses/formulaire.jsp").forward(request, response);

        } else if ("/depenses/supprimer".equals(action)) {
            String idStr = request.getParameter("id");
            if (idStr != null) {
                // Le DAO n'exécute la suppression que si l'élément appartient à l'utilisateur
                depenseDao.supprimer(Long.parseLong(idStr));
            }
            response.sendRedirect(request.getContextPath() + "/depenses?deleted=true");

        } else {
            // Lister les dépenses avec Pagination, Tri, Recherche et Filtres [cite: 21, 22]
            try {
                int page = request.getParameter("page") != null ? Integer.parseInt(request.getParameter("page")) : 1;
                String tri = request.getParameter("tri") != null ? request.getParameter("tri") : "date"; // [cite: 21]
                String ordre = request.getParameter("ordre") != null ? request.getParameter("ordre") : "desc";

                String recherche = request.getParameter("recherche"); // [cite: 21]
                Long catId = (request.getParameter("categorieId") != null && !request.getParameter("categorieId").isEmpty())
                        ? Long.parseLong(request.getParameter("categorieId")) : null; // [cite: 22]

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Date dateDebut = (request.getParameter("dateDebut") != null && !request.getParameter("dateDebut").isEmpty())
                        ? sdf.parse(request.getParameter("dateDebut")) : null; // [cite: 22]
                Date dateFin = (request.getParameter("dateFin") != null && !request.getParameter("dateFin").isEmpty())
                        ? sdf.parse(request.getParameter("dateFin")) : null; // [cite: 22]

                Double mMin = (request.getParameter("montantMin") != null && !request.getParameter("montantMin").isEmpty())
                        ? Double.parseDouble(request.getParameter("montantMin")) : null; // [cite: 22]
                Double mMax = (request.getParameter("montantMax") != null && !request.getParameter("montantMax").isEmpty())
                        ? Double.parseDouble(request.getParameter("montantMax")) : null; // [cite: 22]

                List<Depense> liste = depenseDao.obtenirDepensesFiltrees(
                        userId, page, 10, tri, ordre, recherche, catId, dateDebut, dateFin, mMin, mMax // [cite: 21, 22]
                );

                request.setAttribute("depenses", liste);
                request.setAttribute("categories", categorieDao.listerParUtilisateur(userId));
                request.getRequestDispatcher("/WEB-INF/depenses/liste.jsp").forward(request, response);
            } catch (Exception e) {
                request.setAttribute("erreur", "Erreur de filtrage : " + e.getMessage());
                request.getRequestDispatcher("/WEB-INF/depenses/liste.jsp").forward(request, response);
            }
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

        String montantStr = request.getParameter("montant");
        String dateStr = request.getParameter("date");
        String description = request.getParameter("description");
        String categorieIdStr = request.getParameter("categorieId");

        // Attributs optionnels [cite: 18]
        String lieu = request.getParameter("lieu");
        String moyenPaiement = request.getParameter("moyenPaiement");

        // --- VALIDATIONS DES RÈGLES MÉTIER --- [cite: 40]
        if (montantStr == null || description == null || description.trim().isEmpty() || categorieIdStr == null) {
            request.setAttribute("erreur", "Les champs Montant, Description et Catégorie sont obligatoires."); // [cite: 42]
            request.setAttribute("categories", categorieDao.listerParUtilisateur(userId));
            request.getRequestDispatcher("/WEB-INF/depenses/formulaire.jsp").forward(request, response);
            return;
        }

        double montant;
        try {
            montant = Double.parseDouble(montantStr);
            if (montant <= 0) { // Règle métier : montant strictement > 0 [cite: 41]
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            request.setAttribute("erreur", "Le montant doit être un nombre strictement supérieur à 0."); // [cite: 25, 41]
            request.setAttribute("categories", categorieDao.listerParUtilisateur(userId));
            request.getRequestDispatcher("/WEB-INF/depenses/formulaire.jsp").forward(request, response);
            return;
        }

        Date dateDepense = new Date(); // Date par défaut : aujourd'hui [cite: 26]
        if (dateStr != null && !dateStr.trim().isEmpty()) {
            try {
                dateDepense = new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
            } catch (Exception e) {
                request.setAttribute("erreur", "Format de date invalide.");
                request.setAttribute("categories", categorieDao.listerParUtilisateur(userId));
                request.getRequestDispatcher("/WEB-INF/depenses/formulaire.jsp").forward(request, response);
                return;
            }
        }

        // Vérification que la catégorie appartient bien à l'utilisateur connecté [cite: 27]
        Long catId = Long.parseLong(categorieIdStr);
        Categorie categorie = categorieDao.trouverParIdEtUser(catId, userId);
        if (categorie == null) {
            request.setAttribute("erreur", "Catégorie invalide ou non autorisée."); // [cite: 27]
            request.setAttribute("categories", categorieDao.listerParUtilisateur(userId));
            request.getRequestDispatcher("/WEB-INF/depenses/formulaire.jsp").forward(request, response);
            return;
        }

        // Création de l'objet et persistance
        Utilisateur u = new Utilisateur();
        u.setId(userId);

        Depense d = new Depense();
        d.setMontant(montant);
        d.setDate(dateDepense);
        d.setDescription(description.trim());
        d.setCategorie(categorie);
        d.setUtilisateur(u);
        d.setLieu(lieu);
        d.setMoyenPaiement(moyenPaiement);

        depenseDao.ajouter(d);
        response.sendRedirect(request.getContextPath() + "/depenses?success=true");
    }
}