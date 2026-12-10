# Compte-Rendu — TP 2 : Services web SOAP

- **Université / Formation** : Université de Montpellier — Master 1 Informatique (Parcours Génie Logiciel)
- **UE** : HAI704I — Architectures logicielles distribuées
- **Titre** : TP 2 — Services web SOAP
- **Dépôt GitHub** : https://github.com/Aurelien01codeur/HAI704I-TP2-SOAP.git
- **Enseignant responsable** : Bachar Rima
- **Année universitaire** : 2026–2027
- **Date** : Décembre 2026
- **Étudiant** : SILGA Jean-Marie Aurélien Wennlassida (N° étudiant : `<A_COMPLETER>`) — Travail individuel

---

## Table des matières
1. [Objectifs du TP](#1-objectifs-du-tp)
2. [Démarche et suivi étape par étape](#2-démarche-et-suivi-étape-par-étape)
   - [2.0. Étape A0 — Mise en route et validation de l'environnement](#20-étape-a0--mise-en-route-et-validation-de-lenvironnement)
   - [2.1. Étape A1 — Le contrat de l'hôtel : une opération de recherche](#21-étape-a1--le-contrat-de-lhôtel--une-opération-de-recherche)
   - [2.2. Étape A2 — Ce que le contrat expose, et ce qu'il cache](#22-étape-a2--ce-que-le-contrat-expose-et-ce-quil-cache)
   - [2.3. Étape A3 — Quand l'hôtel refuse : une faute métier dans le contrat](#23-étape-a3--quand-lhôtel-refuse--une-faute-métier-dans-le-contrat)
   - [2.4. Étape A4 — Un client indépendant : l'agence et sa console](#24-étape-a4--un-client-indépendant--lagence-et-sa-console)
3. [Décisions de conception clés](#3-décisions-de-conception-clés)
4. [Vérification du contrat sur le fil (Étape A7)](#4-vérification-du-contrat-sur-le-fil-étape-a7)
5. [Synthèse et regard critique](#5-synthèse-et-regard-critique)
6. [Usage des outils d'intelligence artificielle générative](#6-usage-des-outils-dintelligence-artificielle-générative)
7. [Références](#7-références)

---

## 1. Objectifs du TP
Ce TP vise à concevoir, publier et consommer une application distribuée reposant sur **SOAP 1.1 / WSDL** en Java 17+ avec l'espace de noms `jakarta.*` et l'implémentation **Eclipse Metro** :
- côté serveur (`hotel`), exposer un contrat clair et à gros grain tout en isolant strictement la couche SOAP, la logique métier et l'accès aux données ;
- côté client (`agence`), générer le proxy et les types de transfert uniquement à partir du contrat WSDL/XSD (`wsimport`), agréger plusieurs hôtels en processus séparés, gérer la défaillance partielle, authentifier les réservations, garantir l'idempotence en cas de rejeu et fournir une interface en ligne de commande (CLI) robuste.

---

## 2. Démarche et suivi étape par étape

### 2.0. Étape A0 — Mise en route et validation de l'environnement
- **Vérification des outils** : `java -version` confirme OpenJDK `17.0.21.1` et `mvn -v` confirme Apache Maven `3.9.6`.
- **Service public `NumberConversion`** : l'accès sortant vers `https://www.dataaccess.com/webservicesserver/NumberConversion.wso?WSDL` est bloqué/réinitialisé par la politique réseau du poste universitaire (`curl` HTTP/2 stream cancel puis HTTP/1.1 connection reset). Ce point a été documenté avant de basculer sur l'environnement local contrôlé.
- **Validation sur `date-demo`** :
  - `date-demo/service` a été compilé (`mvn clean package`) et exécuté sur `http://localhost:8081/date`.
  - L'inspection de `?wsdl` et `?xsd=1` a permis de retrouver les 5 parties WSDL (`types`, `message`, `portType`, `binding`, `service`), l'import du schéma XSD externe, l'énumération `Format` (`JMA`, `HMS`, `HMSJMA`) ainsi que l'ordonnancement alphabétique par défaut des champs de `dateDecomposee` (`annee`, `jour`, `mois`) généré par JAXB.
  - Les appels manuels via `curl` ont validé : (1) une requête SOAP 1.1 conforme (`JMA` → HTTP 200), (2) une valeur hors énumération (`XYZ`) sans validation de schéma activée (faute `S:Server` indiquant `"format" is null`), et (3) un envoi en SOAP 1.2 (`application/soap+xml`) rejeté en **HTTP 415 Unsupported Media Type** par un point d'accès lié en SOAP 1.1.
  - `date-demo/client` a généré 10 classes dans `target/generated-sources/wsimport/hai704i/date/gen/` via `jaxws-maven-plugin:4.0.5` et appelé le service via un proxy dynamique Java (`jdk.proxy3.$Proxy51`), recevant une copie désérialisée de `DateDecomposee`.

### 2.1. Étape A1 — Le contrat de l'hôtel : une opération de recherche
- **Mise en place du projet `hotel`** : module Maven indépendant en Java 17 avec `com.sun.xml.ws:jaxws-rt:4.0.5` (`jakarta.*`), sans `module-info.java`.
- **Contrat et DTO** :
  - Interface `ServiceHotel` (`@WebService(targetNamespace = "http://hotel.hai704i.umontpellier.fr/")`) exposant `rechercherOffres` prenant un objet `DemandeRechercheOffres` (`ville`, `dateArrivee`, `dateDepart`, `nbPersonnes`, `etoilesMin`, `prixMax`) et retournant une liste de `OffreChambre` (`identifiantOffre`, `nomHotel`, `ville`, `etoiles`, `categorieChambre`, `capaciteMax`, `prixTotal`).
  - DTO dépourvus de logique métier, dotés d'un constructeur sans argument (requis par JAXB), d'accesseurs/mutateurs, d'un constructeur de confort et de `@XmlType(propOrder = ...)` pour maîtriser l'ordre des éléments dans le schéma XSD.
- **Publication et validation (Point de contrôle A)** : publication via `Endpoint.publish` dans `LancerHotel` (port `8091` par défaut, configurable en argument). `?wsdl` et `?xsd=1` confirment l'opération `rechercherOffres`, le message d'entrée portant `demande` et la sortie renvoyant une liste `offre` (`minOccurs="0" maxOccurs="unbounded"`).

### 2.2. Étape A2 — Ce que le contrat expose, et ce qu'il cache
- **Séparation des responsabilités** : le projet `hotel` distingue explicitement :
  - le **dépôt** (`depot.DepotHotel`, `depot.DepotHotelMemoire`, `depot.ChambreDonnee`) : stockage interne en mémoire sans dépendance à SOAP ni à une base de données ;
  - le **service métier** (`metier.ServiceMetierHotel`, `metier.CritereRechercheMetier`, `metier.OffreCalculee`) : filtrage par ville, étoiles minimales, cohérence des dates, capacité d'accueil et prix total maximal, sans aucune annotation JAX-WS ni dépendance aux DTO du contrat ;
  - le **point d'accès / adaptateur** (`adaptateur.PointAccesHotelImpl`) : traduction `DemandeRechercheOffres` -> `CritereRechercheMetier`, délégation à `ServiceMetierHotel`, puis traduction `OffreCalculee` -> `OffreChambre`.
- **Validation (Point de contrôle B)** : `mvn clean package` compile l'ensemble des 11 classes en vérifiant l'absence de dépendance SOAP dans le domaine métier et le maintien d'un contrat WSDL/XSD limité aux seuls types d'échange.

### 2.3. Étape A3 — Quand l'hôtel refuse : une faute métier dans le contrat
- **Modélisation du refus de partenariat** :
  - Ajout d'une exception vérifiée `AgenceNonPartenaireException` annotée `@WebFault(name = "AgenceNonPartenaireFault")` accompagnée du bean `ErreurPartenariat` (`codeErreur`, `identifiantAgence`, `messageDetail`) dans `contrat/`, déclarée dans la signature de `ServiceHotel.rechercherOffres`.
  - Côté métier (`ServiceMetierHotel`), le refus reste modélisé par une exception Java pure (`PartenariatRefuseException`), traduite en `AgenceNonPartenaireException` uniquement au niveau de l'adaptateur `PointAccesHotelImpl`.
- **Validation (Point de contrôle C)** :
  - Le WSDL expose `<fault message="tns:AgenceNonPartenaireException" name="AgenceNonPartenaireException"/>` dans le `portType` et `<soap:fault>` dans le `binding`.
  - Un appel `curl` avec `AGENCE_INCONNUE` reçoit **HTTP 500** et une enveloppe `<S:Fault>` contenant `<detail><ns2:AgenceNonPartenaireFault>` (réponse archivée dans `captures/a3-faute-agence-non-partenaire.txt`).
  - Un appel avec `AGENCE_SOLEIL` (agence partenaire) reçoit **HTTP 200** avec la liste des offres correspondantes.

### 2.4. Étape A4 — Un client indépendant : l'agence et sa console
- **Indépendance stricte** : le module Maven `agence` n'importe aucune classe de `hotel` et ne déclare aucune dépendance Maven vers `hotel`.
- **Génération par `wsimport`** : `jaxws-maven-plugin:4.0.5` génère le proxy et les types d'échange dans `fr.umontpellier.hai704i.agence.gen` à partir du contrat (`src/main/wsdl/hotel.wsdl` et `hotel.xsd`), tandis que l'URL d'endpoint cible est injectée dynamiquement à l'exécution via `BindingProvider.ENDPOINT_ADDRESS_PROPERTY`.
- **Couches internes et CLI** : séparation entre `client.ClientSoapHotel` (appel SOAP + traduction de la faute en `RefusPartenariatClientException`), `metier.ServiceRechercheAgence` (agrégation multi-hôtels et tri par prix croissant) et `cli.ConsoleAgence` (boucle interactive `recherche` / `quitter`).

---

## 3. Décisions de conception clés
- **Grain des opérations (A1)** : l'opération `rechercherOffres` est conçue à **gros grain** : une seule requête transporte l'ensemble des critères de recherche (`DemandeRechercheOffres`) et reçoit en retour une liste complète d'offres (`List<OffreChambre>`). Exposer des accesseurs distants un par un (`getVille()`, `getPrix()`, `getEtoiles()`) multiplierait les allers-retours réseau et la latence pour une même recherche, à l'inverse des bonnes pratiques d'architecture distribuée en SOAP/document-literal.
- **Nature d'une offre (A5)** : *(à compléter à l'étape A5)*
- **Idempotence / rejeu d'une demande (A5)** : *(à compléter à l'étape A5)*
- **Distinction refus métier vs panne réseau (A5, A6)** : *(à compléter aux étapes A5 et A6)*

---

## 4. Vérification du contrat sur le fil (Étape A7)
*(Captures WSDL/XSD, requêtes/réponses de recherche et de réservation, faute métier, traçage d'une donnée de bout en bout et comparaison des classes hôtel/agence.)*

---

## 5. Synthèse et regard critique
*(Bilan fonctionnel, difficultés rencontrées et pistes d'amélioration.)*

---

## 6. Usage des outils d'intelligence artificielle générative
*(Déclaration transparente des outils utilisés, des tâches assistées, des vérifications effectuées et des apports personnels.)*

---

## 7. Références
- Cours magistral CM 03 et TD 2 — *Services web SOAP et WSDL*, UE HAI704I, Université de Montpellier, 2026–2027.
- Sujet et annexes du TP 2 — *Services web SOAP*, Bachar Rima, Université de Montpellier, 2026–2027.
- Spécification Jakarta XML Web Services 4.0 & Eclipse Metro 4.0.5 (`jaxws-rt`, `jaxws-maven-plugin`).
