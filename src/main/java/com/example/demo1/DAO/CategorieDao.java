package com.example.demo1.DAO;

import com.example.demo1.Models.Categorie;
import com.example.demo1.Utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class CategorieDao {

    // Ajouter une catégorie personnalisée
    public void ajouter(Categorie categorie) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(categorie);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // Modifier/Renommer une catégorie
    public void modifier(Categorie categorie) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(categorie);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // 2.4 Lister les catégories d'un utilisateur spécifique (Isolation)
    public List<Categorie> listerParUtilisateur(Long utilisateurId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Categorie c WHERE c.utilisateur.id = :userId", Categorie.class)
                    .setParameter("userId", utilisateurId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // Trouver une catégorie par ID et vérifier qu'elle appartient à l'utilisateur
    public Categorie trouverParIdEtUser(Long id, Long utilisateurId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Categorie c WHERE c.id = :id AND c.utilisateur.id = :userId", Categorie.class)
                    .setParameter("id", id)
                    .setParameter("userId", utilisateurId)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }

    // Supprimer une catégorie
    public void supprimer(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Categorie c = em.find(Categorie.class, id);
            if (c != null) {
                em.remove(c);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}