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

---

## 3. Décisions de conception clés
*(Cette section synthétisera et approfondira notamment : le grain des opérations en A1, la nature d'une offre en A5, l'idempotence des rejeux en A5, et la distinction entre refus métier et panne technique en A5/A6.)*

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
