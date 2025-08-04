-- Script d'initialisation de la base de données gestion_contrats
-- À exécuter dans phpMyAdmin ou MySQL Workbench

USE gestion_contrats;

-- Insertion d'un utilisateur administrateur par défaut
-- Mot de passe: admin123 (encodé avec BCrypt)
INSERT INTO utilisateur (nom_utilisateur, mot_de_passe, email, nom_complet, role, date_creation, actif) 
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'admin@example.com', 'Administrateur', 'ADMIN', NOW(), 1);

-- Insertion de quelques fournisseurs de test
INSERT INTO fournisseur (raison_sociale, matricule_fiscale, numero_telephone, email, adresse, date_creation, actif) 
VALUES 
('Tech Solutions SARL', 'MF123456789', '+216 71 123 456', 'contact@techsolutions.tn', '123 Rue de la Technologie, Tunis', NOW(), 1),
('Fournitures Express', 'MF987654321', '+216 71 987 654', 'info@fournitures.tn', '456 Avenue des Fournitures, Sfax', NOW(), 1),
('Services Pro', 'MF456789123', '+216 71 456 789', 'services@pro.tn', '789 Boulevard des Services, Sousse', NOW(), 1);

-- Insertion de quelques contrats de test
INSERT INTO contrat (reference, objet, type, categorie, structure_beneficiaire, montant, type_paiement, statut, renouvelable, date_signature, date_debut, date_fin, date_creation, fournisseur_id, utilisateur_id) 
VALUES 
('CON-2024-001', 'Maintenance informatique et support technique', 'SERVICES', 'Informatique', 'Direction Générale', 50000.00, 'MENSUEL', 'ACTIF', 1, '2024-01-15', '2024-02-01', '2024-12-31', NOW(), 1, 1),
('CON-2024-002', 'Fourniture de matériel de bureau', 'FOURNITURES', 'Bureau', 'Service RH', 25000.00, 'TRIMESTRIEL', 'ACTIF', 0, '2024-01-20', '2024-02-01', '2024-07-31', NOW(), 2, 1),
('CON-2024-003', 'Rénovation des locaux', 'TRAVAUX', 'Bâtiment', 'Service Technique', 150000.00, 'ANNUEL', 'ACTIF', 1, '2024-01-25', '2024-03-01', '2024-12-31', NOW(), 3, 1);

-- Insertion de quelques notifications de test
INSERT INTO notification (titre, message, type, lu, date_creation, utilisateur_id, contrat_id) 
VALUES 
('Nouveau contrat créé', 'Le contrat CON-2024-001 a été créé avec succès', 'NOUVEAU_CONTRAT', 0, NOW(), 1, 1),
('Contrat expirant', 'Le contrat CON-2024-002 expire le 31/07/2024', 'EXPIRATION', 0, NOW(), 1, 2),
('Nouveau contrat créé', 'Le contrat CON-2024-003 a été créé avec succès', 'NOUVEAU_CONTRAT', 0, NOW(), 1, 3); 