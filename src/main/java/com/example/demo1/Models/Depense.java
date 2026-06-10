package com.example.demo1.Models;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;


    @Entity
    @Table(name = "depenses")
    @Data
    public class Depense {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false)
        private Double montant;

        @Column(nullable = false)
        @Temporal(TemporalType.DATE)
        private Date date;

        @Column(nullable = false)
        private String description;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "categorie_id", nullable = false)
        private Categorie categorie;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "utilisateur_id", nullable = false)
        private Utilisateur utilisateur;
        private String lieu;
        private String moyenPaiement;
        private String pieceJointeUrl;


    }

