package com.example.demo1.DAO;

import com.example.demo1.Models.Depense;
import com.example.demo1.Utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.util.Date;
import java.util.List;

public class DepenseDao {

    // Ajouter une dépense
    public void ajouter(Depense depense) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(depense);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // 2.3 Lister avec Filtres, Recherche, Tri et Pagination (Strictement isolé par utilisateur)
    public List<Depense> obtenirDepensesFiltrees(
            Long userId, int page, int size, String triField, String sortDir,
            String motCle, Long categorieId, Date dateDebut, Date dateFin, Double minMontant, Double maxMontant) {

        EntityManager em = JPAUtil.getEntityManager();

        // Base de la requête : Isolation des données obligatoire
        StringBuilder jpql = new StringBuilder("SELECT d FROM Depense d WHERE d.utilisateur.id = :userId");

        // --- AJOUT DES FILTRES DYNAMIQUES ---
        if (motCle != null && !motCle.trim().isEmpty()) {
            jpql.append(" AND LOWER(d.description) LIKE LOWER(:motCle)");
        }
        if (categorieId != null) {
            jpql.append(" AND d.categorie.id = :categorieId");
        }
        if (dateDebut != null) {
            jpql.append(" AND d.date >= :dateDebut");
        }
        if (dateFin != null) {
            jpql.append(" AND d.date <= :dateFin");
        }
        if (minMontant != null) {
            jpql.append(" AND d.montant >= :minMontant");
        }
        if (maxMontant != null) {
            jpql.append(" AND d.montant <= :maxMontant");
        }

        // --- GESTION DU TRI (Sécurisé pour éviter les injections JPQL) ---
        String champTri = "date".equals(triField) || "montant".equals(triField) ? triField : "date";
        String direction = "desc".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";
        jpql.append(" ORDER BY d.").append(champTri).append(" ").append(direction);

        // Création de la requête finale
        TypedQuery<Depense> query = em.createQuery(jpql.toString(), Depense.class);
        query.setParameter("userId", userId);

        // Attribution dynamique des paramètres si présents
        if (motCle != null && !motCle.trim().isEmpty()) query.setParameter("motCle", "%" + motCle.trim() + "%");
        if (categorieId != null) query.setParameter("categorieId", categorieId);
        if (dateDebut != null) query.setParameter("dateDebut", dateDebut);
        if (dateFin != null) query.setParameter("dateFin", dateFin);
        if (minMontant != null) query.setParameter("minMontant", minMontant);
        if (maxMontant != null) query.setParameter("maxMontant", maxMontant);

        // --- GESTION DE LA PAGINATION ---
        query.setFirstResult((page - 1) * size); // Indice de départ
        query.setMaxResults(size);              // Nombre d'éléments par page

        try {
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    // 2.4 Règle métier : Compter le nombre de dépenses liées à une catégorie avant suppression
    public long compterParCategorie(Long categorieId, Long userId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(d) FROM Depense d WHERE d.categorie.id = :catId AND d.utilisateur.id = :userId", Long.class)
                    .setParameter("catId", categorieId)
                    .setParameter("userId", userId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    // Supprimer une dépense (Définitivie)
    public void supprimer(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Depense d = em.find(Depense.class, id);
            if (d != null) {
                em.remove(d);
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