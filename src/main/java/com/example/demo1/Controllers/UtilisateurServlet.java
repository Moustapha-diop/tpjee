package com.example.demo1.Controllers;

import com.example.demo1.DAO.UtilisateurDao;
import com.example.demo1.Models.Utilisateur;
import org.mindrot.jbcrypt.BCrypt;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "UtilisateurServlet", urlPatterns = {"/register", "/login", "/logout"})
public class UtilisateurServlet extends HttpServlet {

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        if ("/logout".equals(action)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate(); // Détruit la session
            }
            response.sendRedirect(request.getContextPath() + "/login");
        } else if ("/register".equals(action)) {
            request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
        } else {
            request.getRequestDispatcher("/WEB-INF/login.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        if ("/register".equals(action)) {
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String nom = request.getParameter("nom");

            if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
                request.setAttribute("erreur", "L'email et le mot de passe sont obligatoires.");
                request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
                return;
            }

            // Vérifier si l'email existe déjà
            if (utilisateurDao.trouverParEmail(email) != null) {
                request.setAttribute("erreur", "Cet email est déjà utilisé.");
                request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
                return;
            }

            // Hachage sécurisé du mot de passe avec BCrypt
            String passwordHache = BCrypt.hashpw(password, BCrypt.gensalt());

            Utilisateur u = new Utilisateur();
            u.setEmail(email.trim());
            u.setPassword(passwordHache);
            u.setNomAffichage(nom);
            u.setDeviseParDefaut("XOF"); // CFA par défaut

            try {
                // L'inscription va aussi générer ses catégories par défaut dans le DAO
                utilisateurDao.inscrire(u);
                response.sendRedirect(request.getContextPath() + "/login?success=true");
            } catch (Exception e) {
                request.setAttribute("erreur", "Erreur lors de l'inscription : " + e.getMessage());
                request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
            }

        } else if ("/login".equals(action)) {
            String email = request.getParameter("email");
            String password = request.getParameter("password");

            Utilisateur u = utilisateurDao.trouverParEmail(email);

            // Vérification du compte et du mot de passe haché
            if (u != null && BCrypt.checkpw(password, u.getPassword())) {
                HttpSession session = request.getSession(true); // Crée la session sécurisée
                session.setAttribute("userId", u.getId());
                session.setAttribute("userEmail", u.getEmail());
                session.setAttribute("userDevise", u.getDeviseParDefaut());

                response.sendRedirect(request.getContextPath() + "/depenses");
            } else {
                request.setAttribute("erreur", "Email ou mot de passe incorrect.");
                request.getRequestDispatcher("/WEB-INF/login.jsp").forward(request, response);
            }
        }
    }
}