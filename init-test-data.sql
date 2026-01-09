-- Script pour créer des données de test avec liens utilisateur->entité

-- Créer un formateur de test lié au compte 'formateur'
INSERT INTO formateurs (nom, email, specialite, date_creation, utilisateur_id)
SELECT 'Dupont Jean', 'formateur@formation.com', 'Informatique', NOW(), id
FROM utilisateurs WHERE username = 'formateur'
ON DUPLICATE KEY UPDATE utilisateur_id = (SELECT id FROM utilisateurs WHERE username = 'formateur');

-- Créer un étudiant de test lié au compte 'etudiant'
INSERT INTO etudiants (matricule, nom, prenom, email, date_inscription, utilisateur_id)
SELECT 'ETU001', 'Martin', 'Sophie', 'etudiant@formation.com', CURDATE(), id
FROM utilisateurs WHERE username = 'etudiant'
ON DUPLICATE KEY UPDATE utilisateur_id = (SELECT id FROM utilisateurs WHERE username = 'etudiant');

-- OU si les entités existent déjà, juste mettre à jour les liens:
UPDATE formateurs 
SET utilisateur_id = (SELECT id FROM utilisateurs WHERE username = 'formateur')
WHERE email = 'formateur@formation.com';

UPDATE etudiants 
SET utilisateur_id = (SELECT id FROM utilisateurs WHERE username = 'etudiant')
WHERE email = 'etudiant@formation.com';

-- Créer un cours pour le formateur
INSERT INTO cours (code, titre, description, coefficient, semestre, formateur_id)
SELECT 'CS101', 'Introduction à la Programmation', 'Cours de base en programmation', 3, 1, f.id
FROM formateurs f
JOIN utilisateurs u ON f.utilisateur_id = u.id
WHERE u.username = 'formateur';

-- Inscrire l'étudiant au cours
INSERT INTO inscriptions (etudiant_id, cours_code, date_inscription, statut)
SELECT e.id, 'CS101', NOW(), 'VALIDEE'
FROM etudiants e
JOIN utilisateurs u ON e.utilisateur_id = u.id
WHERE u.username = 'etudiant';

-- Créer une séance
INSERT INTO seances (date_heure_debut, date_heure_fin, salle, cours_code, formateur_id)
SELECT DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY) + INTERVAL 2 HOUR, 'Salle A101', 'CS101', f.id
FROM formateurs f
JOIN utilisateurs u ON f.utilisateur_id = u.id
WHERE u.username = 'formateur';

-- Créer une note
INSERT INTO notes (valeur, appreciation, date_evaluation, etudiant_id, cours_code)
SELECT 15.5, 'Bien', CURDATE(), e.id, 'CS101'
FROM etudiants e
JOIN utilisateurs u ON e.utilisateur_id = u.id
WHERE u.username = 'etudiant';
