-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1
-- Généré le : dim. 29 nov. 2026 à 12:03
-- Version du serveur : 10.4.32-MariaDB
-- Version de PHP : 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `healthconnect`
--

-- --------------------------------------------------------

--
-- Structure de la table `analyse`
--

CREATE TABLE `analyse` (
  `id` varchar(10) NOT NULL,
  `patient_id` varchar(10) NOT NULL,
  `prescription_id` varchar(10) NOT NULL,
  `laboratoire_id` varchar(10) NOT NULL,
  `nom_test` varchar(100) NOT NULL,
  `date_analyse` date DEFAULT NULL,
  `valeur` decimal(8,2) DEFAULT NULL,
  `unite` varchar(20) DEFAULT NULL,
  `valeur_normale` varchar(30) DEFAULT NULL,
  `critique` tinyint(1) NOT NULL DEFAULT 0,
  `statut` varchar(20) NOT NULL DEFAULT 'demandee'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `analyse`
--

INSERT INTO `analyse` (`id`, `patient_id`, `prescription_id`, `laboratoire_id`, `nom_test`, `date_analyse`, `valeur`, `unite`, `valeur_normale`, `critique`, `statut`) VALUES
('A001', 'P001', 'PR001', 'LAB001', 'Glycémie', '2026-11-21', 1.40, 'g/L', '0.7 - 1.1', 0, 'validee'),
('A002', 'P003', 'PR002', 'LAB001', 'Glycémie', '2026-11-23', 3.20, 'g/L', '0.7 - 1.1', 1, 'validee'),
('A003', 'P003', 'PR002', 'LAB001', 'HbA1c', '2026-11-23', 9.80, '%', '4 - 6', 1, 'validee'),
('A004', 'P005', 'PR004', 'LAB001', 'Glycemie a jeun', NULL, NULL, NULL, NULL, 0, 'demandee'),
('A005', 'P005', 'PR004', 'LAB001', 'NFS', NULL, NULL, NULL, NULL, 0, 'demandee'),
('A006', 'P006', 'PR006', 'LAB001', 'Glycemie a jeun', '2026-11-28', 3.20, 'g/L', '0.7 - 1.1', 1, 'archivee'),
('A007', 'P006', 'PR006', 'LAB001', 'HbA1c', '2026-11-28', 9.80, '%', '4 - 6', 1, 'archivee'),
('A008', 'P005', 'PR004', 'LAB001', 'Glycemie a jeun', NULL, NULL, NULL, NULL, 0, 'demandee'),
('A009', 'P005', 'PR004', 'LAB001', 'NFS', NULL, NULL, NULL, NULL, 0, 'demandee'),
('A010', 'P002', 'PR003', 'LAB001', 'NFS', '2026-11-27', 7.50, '10^9/L', '4 - 10', 0, 'validee'),
('A011', 'P002', 'PR003', 'LAB001', 'CRP', '2026-11-27', 48.00, 'mg/L', '0 - 5', 1, 'validee');

-- --------------------------------------------------------

--
-- Structure de la table `centre_radiologie`
--

CREATE TABLE `centre_radiologie` (
  `id` varchar(10) NOT NULL,
  `nom` varchar(100) NOT NULL,
  `adresse` varchar(150) DEFAULT NULL,
  `telephone` varchar(15) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `centre_radiologie`
--

INSERT INTO `centre_radiologie` (`id`, `nom`, `adresse`, `telephone`) VALUES
('RAD001', 'Centre Imagerie Sfax', 'Rue Mahdia, Sfax', '74333444');

-- --------------------------------------------------------

--
-- Structure de la table `clinique`
--

CREATE TABLE `clinique` (
  `id` varchar(10) NOT NULL,
  `nom` varchar(100) NOT NULL,
  `adresse` varchar(150) DEFAULT NULL,
  `telephone` varchar(15) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `clinique`
--

INSERT INTO `clinique` (`id`, `nom`, `adresse`, `telephone`) VALUES
('CL001', 'Clinique Les Oliviers', 'Route de Tunis, Sfax', '74111222');

-- --------------------------------------------------------

--
-- Structure de la table `consultation`
--

CREATE TABLE `consultation` (
  `id` varchar(10) NOT NULL,
  `patient_id` varchar(10) NOT NULL,
  `medecin_id` varchar(10) NOT NULL,
  `date_consultation` date NOT NULL,
  `motif` varchar(200) NOT NULL,
  `diagnostic` varchar(200) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `consultation`
--

INSERT INTO `consultation` (`id`, `patient_id`, `medecin_id`, `date_consultation`, `motif`, `diagnostic`) VALUES
('C001', 'P001', 'MED001', '2026-11-20', 'Fièvre et fatigue', 'Infection virale'),
('C002', 'P002', 'MED001', '2026-11-21', 'Toux persistante', NULL),
('C003', 'P003', 'MED001', '2026-11-22', 'Soif intense et vision floue', NULL),
('C004', 'P005', 'MED002', '2026-11-27', 'Maux de tete frequents', 'Migraine'),
('C005', 'P006', 'MED002', '2026-11-28', 'Fatigue et soif intense', NULL),
('C006', 'P007', 'MED002', '2026-11-29', 'Maux de tete frequents', 'Migraine');

-- --------------------------------------------------------

--
-- Structure de la table `journal_acces`
--

CREATE TABLE `journal_acces` (
  `id` int(11) NOT NULL,
  `utilisateur_id` int(11) NOT NULL,
  `patient_id` varchar(10) NOT NULL,
  `action` varchar(50) NOT NULL,
  `date_action` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `laboratoire`
--

CREATE TABLE `laboratoire` (
  `id` varchar(10) NOT NULL,
  `nom` varchar(100) NOT NULL,
  `adresse` varchar(150) DEFAULT NULL,
  `telephone` varchar(15) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `laboratoire`
--

INSERT INTO `laboratoire` (`id`, `nom`, `adresse`, `telephone`) VALUES
('LAB001', 'Laboratoire Al Shifa', 'Avenue Hedi Chaker, Sfax', '74222333');

-- --------------------------------------------------------

--
-- Structure de la table `medecin`
--

CREATE TABLE `medecin` (
  `id` varchar(10) NOT NULL,
  `nom` varchar(50) NOT NULL,
  `prenom` varchar(50) NOT NULL,
  `specialite` varchar(80) DEFAULT NULL,
  `clinique_id` varchar(10) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `medecin`
--

INSERT INTO `medecin` (`id`, `nom`, `prenom`, `specialite`, `clinique_id`) VALUES
('MED001', 'Trabelsi', 'Sami', 'Médecine générale', 'CL001'),
('MED002', 'Karray', 'Nadia', 'Endocrinologie', 'CL001');

-- --------------------------------------------------------

--
-- Structure de la table `notification`
--

CREATE TABLE `notification` (
  `id` int(11) NOT NULL,
  `destinataire_type` varchar(20) NOT NULL,
  `destinataire_id` varchar(10) NOT NULL,
  `type` varchar(30) NOT NULL,
  `message` varchar(300) NOT NULL,
  `date_envoi` datetime NOT NULL DEFAULT current_timestamp(),
  `lue` tinyint(1) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `notification`
--

INSERT INTO `notification` (`id`, `destinataire_type`, `destinataire_id`, `type`, `message`, `date_envoi`, `lue`) VALUES
(1, 'MEDECIN', 'MED001', 'resultat_critique', 'Glycémie critique pour le patient P003', '2026-11-24 22:34:58', 0),
(2, 'PATIENT', 'P003', 'resultat_critique', 'Un de vos résultats nécessite une consultation rapide', '2026-11-24 22:34:58', 0),
(3, 'MEDECIN', 'MED002', 'resultat_critique', 'ALERTE : resultat critique pour le patient P006 (prescription PR006)', '2026-11-28 07:21:55', 0),
(4, 'PATIENT', 'P006', 'resultat_critique', 'Un de vos resultats necessite une consultation rapide', '2026-11-28 07:21:55', 0);

-- --------------------------------------------------------

--
-- Structure de la table `patient`
--

CREATE TABLE `patient` (
  `id` varchar(10) NOT NULL,
  `nom` varchar(50) NOT NULL,
  `prenom` varchar(50) NOT NULL,
  `date_naissance` date NOT NULL,
  `sexe` char(1) NOT NULL,
  `telephone` varchar(15) DEFAULT NULL,
  `antecedents` varchar(200) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `patient`
--

INSERT INTO `patient` (`id`, `nom`, `prenom`, `date_naissance`, `sexe`, `telephone`, `antecedents`) VALUES
('P001', 'Ben Ali', 'Ahmed', '1985-05-12', 'M', '20123456', 'Diabète'),
('P002', 'Gharbi', 'Salma', '1992-03-08', 'F', '22000111', 'Asthme'),
('P003', 'Jlassi', 'Karim', '1970-09-25', 'M', NULL, 'Diabète, Hypertension'),
('P004', 'kallel', 'fathi', '2023-12-11', 'M', '25456987', 'diabète,Respiratoire'),
('P005', 'Khlif', 'Rim', '1998-02-19', 'F', '26123456', NULL),
('P006', 'Zouari', 'Sana', '1989-06-30', 'F', '27555666', 'Diabete'),
('P007', 'Khlif', 'Rim', '1998-02-19', 'F', '26123456', NULL);

-- --------------------------------------------------------

--
-- Structure de la table `pharmacie`
--

CREATE TABLE `pharmacie` (
  `id` varchar(10) NOT NULL,
  `nom` varchar(100) NOT NULL,
  `adresse` varchar(150) DEFAULT NULL,
  `telephone` varchar(15) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `pharmacie`
--

INSERT INTO `pharmacie` (`id`, `nom`, `adresse`, `telephone`) VALUES
('PH001', 'Pharmacie Centrale', 'Avenue Habib Bourguiba, Sfax', '74123456'),
('PH002', 'Pharmacie El Amel', 'Route de Gabes, Sfax', '74654321');

-- --------------------------------------------------------

--
-- Structure de la table `prescription`
--

CREATE TABLE `prescription` (
  `id` varchar(10) NOT NULL,
  `patient_id` varchar(10) NOT NULL,
  `medecin_id` varchar(10) NOT NULL,
  `consultation_id` varchar(10) NOT NULL,
  `date_prescription` date NOT NULL,
  `analyses_demandees` varchar(200) DEFAULT NULL,
  `examens_demandes` varchar(200) DEFAULT NULL,
  `medicaments` varchar(200) DEFAULT NULL,
  `pharmacie_id` varchar(10) DEFAULT NULL,
  `statut` varchar(20) NOT NULL DEFAULT 'creee'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `prescription`
--

INSERT INTO `prescription` (`id`, `patient_id`, `medecin_id`, `consultation_id`, `date_prescription`, `analyses_demandees`, `examens_demandes`, `medicaments`, `pharmacie_id`, `statut`) VALUES
('PR001', 'P001', 'MED001', 'C001', '2026-11-20', 'Glycémie à jeun', 'Radio du thorax', 'Paracétamol 1 g', 'PH001', 'envoyee'),
('PR002', 'P003', 'MED001', 'C003', '2026-11-22', 'Glycémie à jeun, HbA1c', NULL, NULL, NULL, 'creee'),
('PR003', 'P002', 'MED001', 'C002', '2026-11-27', 'NFS, CRP', 'Radio du thorax, Echographie abdominale', NULL, NULL, 'creee'),
('PR004', 'P005', 'MED002', 'C004', '2026-11-27', 'Glycemie a jeun, NFS', 'Scanner cerebral', 'Paracetamol 1 g', NULL, 'creee'),
('PR005', 'P005', 'MED002', 'C004', '2026-11-28', 'Cholestérol, Créatinine', 'Echographie abdominale', 'Metformine 500 mg', NULL, 'creee'),
('PR006', 'P006', 'MED002', 'C005', '2026-11-28', 'Glycemie a jeun, HbA1c', 'Radio du thorax', NULL, NULL, 'creee'),
('PR007', 'P005', 'MED002', 'C004', '2026-11-29', 'Glycemie a jeun, NFS', 'Scanner cerebral', 'Paracetamol 1 g', NULL, 'creee');

-- --------------------------------------------------------

--
-- Structure de la table `radiologie`
--

CREATE TABLE `radiologie` (
  `id` varchar(10) NOT NULL,
  `patient_id` varchar(10) NOT NULL,
  `prescription_id` varchar(10) NOT NULL,
  `centre_id` varchar(10) NOT NULL,
  `type_examen` varchar(30) NOT NULL,
  `region_examinee` varchar(50) DEFAULT NULL,
  `date_examen` date DEFAULT NULL,
  `description` text DEFAULT NULL,
  `conclusion` text DEFAULT NULL,
  `radiologue` varchar(100) DEFAULT NULL,
  `statut` varchar(20) NOT NULL DEFAULT 'demandee'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `radiologie`
--

INSERT INTO `radiologie` (`id`, `patient_id`, `prescription_id`, `centre_id`, `type_examen`, `region_examinee`, `date_examen`, `description`, `conclusion`, `radiologue`, `statut`) VALUES
('R001', 'P001', 'PR001', 'RAD001', 'Radio', 'Thorax', '2026-11-21', 'Pas d\'anomalie visible', 'Examen normal', 'Dr Leila Mansour', 'validee'),
('R002', 'P002', 'PR003', 'RAD001', 'Radio', 'thorax', '2026-11-27', 'Opacite pulmonaire basale droite', 'Pneumonie probable', 'Dr Leila Mansour', 'validee'),
('R003', 'P002', 'PR003', 'RAD001', 'Echographie', 'abdominale', '2026-11-27', 'Aucune anomalie', 'Examen normal', 'Dr Leila Mansour', 'validee'),
('R004', 'P005', 'PR004', 'RAD001', 'Scanner', 'cerebral', NULL, NULL, NULL, NULL, 'demandee'),
('R005', 'P006', 'PR006', 'RAD001', 'Radio', 'thorax', '2026-11-28', 'Pas d\'anomalie visible', 'Examen normal', 'Dr Leila Mansour', 'archivee'),
('R006', 'P005', 'PR004', 'RAD001', 'Scanner', 'cerebral', NULL, NULL, NULL, NULL, 'demandee'),
('R007', 'P002', 'PR003', 'RAD001', 'Radio', 'thorax', '2026-11-27', 'Opacite pulmonaire basale droite', 'Pneumonie probable', 'Dr Leila Mansour', 'validee'),
('R008', 'P002', 'PR003', 'RAD001', 'Echographie', 'abdominale', '2026-11-27', 'Aucune anomalie', 'Examen normal', 'Dr Leila Mansour', 'validee');

-- --------------------------------------------------------

--
-- Structure de la table `suivi`
--

CREATE TABLE `suivi` (
  `id` int(11) NOT NULL,
  `patient_id` varchar(10) NOT NULL,
  `consultation_id` varchar(10) NOT NULL,
  `date_suivi` date NOT NULL,
  `observation` varchar(300) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `suivi`
--

INSERT INTO `suivi` (`id`, `patient_id`, `consultation_id`, `date_suivi`, `observation`) VALUES
(1, 'P003', 'C003', '2026-12-05', 'Contrôle de la glycémie après traitement');

-- --------------------------------------------------------

--
-- Structure de la table `utilisateur`
--

CREATE TABLE `utilisateur` (
  `id` int(11) NOT NULL,
  `login` varchar(50) NOT NULL,
  `mot_de_passe` varchar(255) NOT NULL,
  `role` varchar(20) NOT NULL,
  `patient_id` varchar(10) DEFAULT NULL,
  `medecin_id` varchar(10) DEFAULT NULL,
  `pharmacie_id` varchar(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `utilisateur`
--

INSERT INTO `utilisateur` (`id`, `login`, `mot_de_passe`, `role`, `patient_id`, `medecin_id`, `pharmacie_id`) VALUES
(1, 'ahmed.benali', 'bdJtzYCkF0mhRTIWviWodw==:LcgrzpprO98/SfKauW6uh4wQ5L7ui0NYviyREHs/mzY=', 'PATIENT', 'P001', NULL, NULL),
(2, 'salma.gharbi', 'MUQJ3WTr/pi65pbC4hXo1Q==:/HEa+D2D39afeqVE6Jhv6m9b4mkCG+Nwr6xAizuvkDM=', 'PATIENT', 'P002', NULL, NULL),
(3, 'dr.trabelsi', '/Ykg9VCqPn0FH4/9NUC8lQ==:9zjinIBYFXEFUyg5G4VM5mjQGgaHXiDrFUzXnAC5QZM=', 'MEDECIN', NULL, 'MED001', NULL),
(4, 'dr.karray', 'AfHD4gw4/rSfQd1i90XcAA==:WqnMHMubz+p0mw2goU2Wj5CRHYYPgFQF2jYo4yIj9JQ=', 'MEDECIN', NULL, 'MED002', NULL),
(5, 'pharmacie.centrale', 'sjLKPmnvU3kb2XbdKJWnKA==:73+naSnNHNVe5AsJGGM2spCZ/n1JbWyqxIi21gxIM6Q=', 'PHARMACIEN', NULL, NULL, 'PH001'),
(6, 'pharmacie.elamel', 'NFLncY8zpuP9o1l8jK2QuQ==:yegTmY7ymB0fhWc/lsbpiAW/8GAFJzVkjv1SNHThVT8=', 'PHARMACIEN', NULL, NULL, 'PH002'),
(7, 'admin', '9WWa1gWsTDIioyQptk2kWw==:eusAms915dBm83lb3av42ERqCEK4HUpey5ywu2WzuOI=', 'ADMIN', NULL, NULL, NULL);

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `analyse`
--
ALTER TABLE `analyse`
  ADD PRIMARY KEY (`id`),
  ADD KEY `patient_id` (`patient_id`),
  ADD KEY `prescription_id` (`prescription_id`),
  ADD KEY `laboratoire_id` (`laboratoire_id`);

--
-- Index pour la table `centre_radiologie`
--
ALTER TABLE `centre_radiologie`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `clinique`
--
ALTER TABLE `clinique`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `consultation`
--
ALTER TABLE `consultation`
  ADD PRIMARY KEY (`id`),
  ADD KEY `patient_id` (`patient_id`),
  ADD KEY `medecin_id` (`medecin_id`);

--
-- Index pour la table `journal_acces`
--
ALTER TABLE `journal_acces`
  ADD PRIMARY KEY (`id`),
  ADD KEY `utilisateur_id` (`utilisateur_id`),
  ADD KEY `patient_id` (`patient_id`);

--
-- Index pour la table `laboratoire`
--
ALTER TABLE `laboratoire`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `medecin`
--
ALTER TABLE `medecin`
  ADD PRIMARY KEY (`id`),
  ADD KEY `clinique_id` (`clinique_id`);

--
-- Index pour la table `notification`
--
ALTER TABLE `notification`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `patient`
--
ALTER TABLE `patient`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `pharmacie`
--
ALTER TABLE `pharmacie`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `prescription`
--
ALTER TABLE `prescription`
  ADD PRIMARY KEY (`id`),
  ADD KEY `patient_id` (`patient_id`),
  ADD KEY `medecin_id` (`medecin_id`),
  ADD KEY `consultation_id` (`consultation_id`),
  ADD KEY `pharmacie_id` (`pharmacie_id`);

--
-- Index pour la table `radiologie`
--
ALTER TABLE `radiologie`
  ADD PRIMARY KEY (`id`),
  ADD KEY `patient_id` (`patient_id`),
  ADD KEY `prescription_id` (`prescription_id`),
  ADD KEY `centre_id` (`centre_id`);

--
-- Index pour la table `suivi`
--
ALTER TABLE `suivi`
  ADD PRIMARY KEY (`id`),
  ADD KEY `patient_id` (`patient_id`),
  ADD KEY `consultation_id` (`consultation_id`);

--
-- Index pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `login` (`login`),
  ADD KEY `patient_id` (`patient_id`),
  ADD KEY `medecin_id` (`medecin_id`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `journal_acces`
--
ALTER TABLE `journal_acces`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `notification`
--
ALTER TABLE `notification`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT pour la table `suivi`
--
ALTER TABLE `suivi`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `analyse`
--
ALTER TABLE `analyse`
  ADD CONSTRAINT `analyse_ibfk_1` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`),
  ADD CONSTRAINT `analyse_ibfk_2` FOREIGN KEY (`prescription_id`) REFERENCES `prescription` (`id`),
  ADD CONSTRAINT `analyse_ibfk_3` FOREIGN KEY (`laboratoire_id`) REFERENCES `laboratoire` (`id`);

--
-- Contraintes pour la table `consultation`
--
ALTER TABLE `consultation`
  ADD CONSTRAINT `consultation_ibfk_1` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`),
  ADD CONSTRAINT `consultation_ibfk_2` FOREIGN KEY (`medecin_id`) REFERENCES `medecin` (`id`);

--
-- Contraintes pour la table `journal_acces`
--
ALTER TABLE `journal_acces`
  ADD CONSTRAINT `journal_acces_ibfk_1` FOREIGN KEY (`utilisateur_id`) REFERENCES `utilisateur` (`id`),
  ADD CONSTRAINT `journal_acces_ibfk_2` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`);

--
-- Contraintes pour la table `medecin`
--
ALTER TABLE `medecin`
  ADD CONSTRAINT `medecin_ibfk_1` FOREIGN KEY (`clinique_id`) REFERENCES `clinique` (`id`);

--
-- Contraintes pour la table `prescription`
--
ALTER TABLE `prescription`
  ADD CONSTRAINT `prescription_ibfk_1` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`),
  ADD CONSTRAINT `prescription_ibfk_2` FOREIGN KEY (`medecin_id`) REFERENCES `medecin` (`id`),
  ADD CONSTRAINT `prescription_ibfk_3` FOREIGN KEY (`consultation_id`) REFERENCES `consultation` (`id`),
  ADD CONSTRAINT `prescription_ibfk_4` FOREIGN KEY (`pharmacie_id`) REFERENCES `pharmacie` (`id`);

--
-- Contraintes pour la table `radiologie`
--
ALTER TABLE `radiologie`
  ADD CONSTRAINT `radiologie_ibfk_1` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`),
  ADD CONSTRAINT `radiologie_ibfk_2` FOREIGN KEY (`prescription_id`) REFERENCES `prescription` (`id`),
  ADD CONSTRAINT `radiologie_ibfk_3` FOREIGN KEY (`centre_id`) REFERENCES `centre_radiologie` (`id`);

--
-- Contraintes pour la table `suivi`
--
ALTER TABLE `suivi`
  ADD CONSTRAINT `suivi_ibfk_1` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`),
  ADD CONSTRAINT `suivi_ibfk_2` FOREIGN KEY (`consultation_id`) REFERENCES `consultation` (`id`);

--
-- Contraintes pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  ADD CONSTRAINT `utilisateur_ibfk_1` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`),
  ADD CONSTRAINT `utilisateur_ibfk_2` FOREIGN KEY (`medecin_id`) REFERENCES `medecin` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
