# 🏥 HealthConnect

HealthConnect est un projet d'intégration de services de santé. Il illustre le partage d'informations entre patients, médecins, cliniques, laboratoires, centres de radiologie et pharmacies à l'aide de services **REST** et **SOAP**, d'une base **MariaDB** et de documents **XML**.


## 📋 Table des matières

- [Fonctionnalités](#-fonctionnalités)
- [Technologies](#-technologies)
- [Prérequis](#-prérequis)
- [Installation et configuration](#-installation-et-configuration)
- [Lancement](#-lancement)
- [Points d'accès](#-points-daccès)
- [Tests SoapUI](#-tests-soapui)
- [Tests Postman](#-tests-postman)
- [Vérifications et exemples XML](#-vérifications-et-exemples-xml)
- [Structure du dépôt](#-structure-du-dépôt)
- [Sécurité](#-sécurité)

## ✨ Fonctionnalités

- Gestion des dossiers patients, consultations, prescriptions, résultats d'analyses et comptes rendus de radiologie.
- API REST JSON avec authentification par jeton **JWT** et ressources dédiées aux patients, consultations, prescriptions, laboratoires, radiologie, notifications, journal d'accès et statistiques.
- Services SOAP pour les échanges entre clinique, laboratoire et radiologie.
- Schéma MariaDB pour les données métier, utilisateurs, notifications et suivi des accès.
- Validation de documents XML par schémas **XSD**, interrogation **XPath** et génération de vues HTML avec **XSLT**.
- Composants de démonstration pour l'intégration de formats, l'orchestration et la chorégraphie d'événements.

## 🛠️ Technologies

- Java 25 (version déclarée dans `pom.xml`)
- Maven
- MariaDB et pilote JDBC MariaDB
- JAX-WS, Jersey et Grizzly
- XML, XSD, XPath et XSLT
- SoapUI (`soapui/HealthConnect-SOAP-soapui-project.xml`) et Postman pour les tests

## ✅ Prérequis

Installez un **JDK 25**, **Maven** et **MariaDB**. Vérifiez que le serveur MariaDB est démarré avant de lancer les applications qui accèdent à la base.

## 🚀 Installation et configuration

1. **Cloner le dépôt**

   ```bash
   git clone https://github.com/emnazayen8-ops/HealthConnect.git
   cd HealthConnect
   ```

2. **Créer la base et charger les données de démonstration**

   ```bash
   mariadb -u root -p < sql/creation.sql
   mariadb -u root -p < sql/donnees.sql
   ```

3. **Adapter la connexion à la base**

   `src/main/java/db/DatabaseConnection.java` utilise actuellement :
    - URL : `jdbc:mariadb://localhost:3306/healthconnect`
    - utilisateur : `root`
    - mot de passe : *(vide)*

   Adaptez ces valeurs à votre installation MariaDB si nécessaire.
   > ⚠️ Le mot de passe est écrit dans le code : ne conservez pas cette approche pour un déploiement réel.

4. **Compiler le projet**

   ```bash
   mvn clean package
   ```

5. **Créer les comptes de démonstration**

   Exécuter la classe `app.ComptesMain` après compilation :

   ```bash
   mvn exec:java -Dexec.mainClass="app.ComptesMain"
   ```

   Les mots de passe de démonstration sont à remplacer dans tout environnement autre que local.

## ▶️ Lancement

Le projet contient plusieurs classes d'entrée. Lancez celle qui correspond au service souhaité, depuis votre IDE ou avec le plugin Maven Exec.

**Serveur REST**

```bash
mvn exec:java -Dexec.mainClass="rest.ServeurREST"
```

**Serveur SOAP**

```bash
mvn exec:java -Dexec.mainClass="soap.ServeurSOAP"
```

Les deux serveurs se lancent indépendamment et attendent une entrée clavier pour s'arrêter. Pour utiliser REST et SOAP simultanément, ouvrez **deux terminaux séparés**.

## 🌐 Points d'accès

| Service | URL |
|---|---|
| API REST | `http://localhost:8082/api/` |
| Connexion REST | `POST http://localhost:8082/api/auth/login` |
| SOAP clinique | `http://localhost:8081/soap/clinique` — [WSDL](http://localhost:8081/soap/clinique?wsdl) |
| SOAP laboratoire | `http://localhost:8081/soap/laboratoire` — [WSDL](http://localhost:8081/soap/laboratoire?wsdl) |
| SOAP radiologie | `http://localhost:8081/soap/radiologie` — [WSDL](http://localhost:8081/soap/radiologie?wsdl) |

Routes REST : `/patients`, `/consultations`, `/prescriptions`, `/laboratoire`, `/radiologie`, `/notifications`, `/journal`, `/statistiques` et `/moi`. La plupart des routes métier requièrent un **jeton Bearer** obtenu par la route de connexion.

**Exemple de connexion (compte de démonstration)**

```bash
curl -X POST http://localhost:8082/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"login":"ahmed.benali","motDePasse":"patient123"}'
```

## 🧪 Tests SoapUI

> Démarrer MariaDB et le serveur SOAP (`soap.ServeurSOAP`) avant de lancer les tests.

**Fichier :** `soapui/HealthConnect-SOAP-soapui-project.xml`

1. Ouvrir SoapUI → *File → Import Project*.
2. Sélectionner `soapui/HealthConnect-SOAP-soapui-project.xml`.
3. Vérifier que les endpoints pointent vers `http://localhost:8081/soap/...`.
4. Exécuter les requêtes une par une ou la *TestSuite* complète.

| Service | WSDL | Opération testée | Résultat attendu |
|---|---|---|---|
| Clinique | `http://localhost:8081/soap/clinique?wsdl` | `[opération]` | `[ex. réponse SOAP sans Fault]` |
| Laboratoire | `http://localhost:8081/soap/laboratoire?wsdl` | `[opération]` | `[À compléter]` |
| Radiologie | `http://localhost:8081/soap/radiologie?wsdl` | `[opération]` | `[À compléter]` |

**Captures :**

![Tests SOAP dans SoapUI](capturesSOA/1.png)
![Tests SOAP dans SoapUI](capturesSOA/2.png)
![Tests SOAP dans SoapUI](capturesSOA/3.png)
![Tests SOAP dans SoapUI](capturesSOA/4.png)
![Tests SOAP dans SoapUI](capturesSOA/5.png)
![Tests SOAP dans SoapUI](capturesSOA/6.png)
![Tests SOAP dans SoapUI](capturesSOA/7.png)
![Tests SOAP dans SoapUI](capturesSOA/8.png)


## 🧪 Tests Postman

> Démarrer MariaDB et le serveur REST (`rest.ServeurREST`) avant de lancer les tests.

**Fichier :** `postman/HealthConnect-REST.postman_collection.json`

1. Ouvrir Postman → *Import* → sélectionner la collection du dossier `postman/`.
2. Créer (ou importer) un environnement avec la variable `baseUrl = http://localhost:8082/api`.
3. Lancer d'abord **POST `{{baseUrl}}/auth/login`** avec le corps JSON :
   ```json
   { "login": "ahmed.benali", "motDePasse": "patient123" }
   ```
4. Copier le jeton JWT reçu dans la variable `token` de l'environnement.
5. Pour les autres requêtes, ajouter l'en-tête (ou *Authorization → Bearer Token*) : `Authorization: Bearer {{token}}`.
6. Lancer les requêtes une par une, ou toute la collection via le *Runner*.


**Capture :**

![Tests REST dans Postman](capturesSOA/9.png)
![Tests REST dans Postman](capturesSOA/10.png)
![Tests REST dans Postman](capturesSOA/11.png)
![Tests REST dans Postman](capturesSOA/12.png)
![Tests REST dans Postman](capturesSOA/13.png)



## ✔️ Vérifications et exemples XML

Pour valider les quatre documents XML d'exemple (patient, analyse, radiologie, prescription) par leurs schémas XSD :

```bash
mvn exec:java -Dexec.mainClass="app.ValidationMain"
```

Les pages HTML présentes dans `output/` sont des exemples générés par XSLT (vues médecin, résultats d'analyses, vues patient). Elles s'ouvrent directement dans un navigateur.

## 📁 Structure du dépôt

```
HealthConnect/
├── archives/        # Exemples de prescriptions et résultats archivés
├── output/          # Exemples HTML générés
├── soapui/          # Projet de tests SoapUI
├── postman/         # Collection de tests Postman (REST)
├── sql/             # creation.sql + donnees.sql
├── capturesSOA/# Captures d'écran
├── src/main/java/   # Services, accès aux données et classes d'exécution
├── src/main/resources/
│   ├── xml/         # Documents XML d'exemple
│   ├── xsd/         # Schémas de validation
│   └── xsl/         # Transformations XSLT
└── pom.xml          # Configuration Maven et dépendances
```



## 🔒 Sécurité

La clé JWT possède une valeur de démonstration par défaut dans le code. Avant tout usage hors d'un environnement local, définissez la variable d'environnement `HEALTHCONNECT_SECRET` à une valeur secrète forte et remplacez les identifiants de démonstration.

Les données de santé sont sensibles : ce dépôt est un support de démonstration et ne constitue pas, à lui seul, une configuration adaptée à un déploiement clinique ou de production.