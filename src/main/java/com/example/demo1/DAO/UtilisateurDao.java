package com.example.demo1.DAO;

import com.example.demo1.Models.Utilisateur;
import com.example.demo1.Models.Categorie;
import com.example.demo1.Utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;

public class UtilisateurDao {

    // 2.1 Inscription : Enregistrer l'utilisateur et lui créer ses catégories par défaut
    public void inscrire(Utilisateur utilisateur) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            // 1. Sauvegarder l'utilisateur
            em.persist(utilisateur);

            // 2. Règle métier : Générer les catégories par défaut à l'inscription
            String[] categoriesDefaut = {"Transport", "Nourriture", "Loyer", "Divertissement", "Santé", "Shopping", "Autres"};
            for (String nom : categoriesDefaut) {
                Categorie cat = new Categorie();
                cat.setNom(nom);
                cat.setUtilisateur(utilisateur); // Associer à cet utilisateur
                em.persist(cat);
            }

            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // 2.1 Connexion : Trouver un utilisateur par son email
    public Utilisateur trouverParEmail(String email) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT u FROM Utilisateur u WHERE u.email = :email", Utilisateur.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null; // Aucun utilisateur trouvé avec cet email
        } finally {
            em.close();
        }
    }

    // 2.2 Mettre à jour le profil (nom d'affichage, devise par défaut)
    public void modifierProfil(Utilisateur utilisateur) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(utilisateur); // Fusionne/Met à jour les données en BDD
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}