# Compte-Rendu — TP 2 : Services web SOAP

- **Université / Formation** : Université de Montpellier — Master 1 Informatique (Parcours Génie Logiciel)
- **UE** : HAI704I — Architectures logicielles distribuées
- **Titre** : TP 2 — Services web SOAP
- **Dépôt GitHub** : https://github.com/Aurelien01codeur/HAI704I-TP2-SOAP.git
- **Enseignant responsable** : Bachar Rima
- **Année universitaire** : 2026–2027
- **Date** : Décembre 2026
- **Étudiant** : SILGA Jean-Marie Aurélien Wennlassida — Travail individuel

## 1. Objectifs du TP
Concevoir, publier et consommer une application distribuée en **SOAP 1.1 / WSDL** avec Java 17, Maven 3.9.6, l'espace de noms `jakarta.*` et **Eclipse Metro 4.0.5** : contrat à gros grain côté `hotel`, séparation stricte des couches, fautes métier (`@WebFault`), client `agence` indépendant généré par `wsimport`, réservation authentifiée et idempotente, gestion des données de paiement fictives, déploiement multi-hôtels tolérant aux pannes partielles et vérification sur le fil.

## 2. Démarche et suivi étape par étape
- **A0 (Environnement et `date-demo`)** : Java `17.0.21.1` et Maven `3.9.6` validés ; blocage réseau sortant constaté sur `NumberConversion` ; inspection WSDL/XSD et tests `curl` (SOAP 1.1 OK, valeur enum invalide faute `S:Server`, SOAP 1.2 rejeté HTTP 415) et proxy `wsimport` validés sur `date-demo`.
- **A1 (Contrat de recherche)** : création de `hotel` avec `ServiceHotel.rechercherOffres`, DTO `DemandeRechercheOffres` et `OffreChambre` (`@XmlType(propOrder = ...)`), publication via `Endpoint.publish` (`LancerHotel`) et vérification `?wsdl` / `?xsd=1`.
- **A2 (Séparation des couches)** : découpage en `depot` (`DepotHotel`, `DepotHotelMemoire`, `ChambreDonnee`), `metier` (`ServiceMetierHotel`, `CritereRechercheMetier`, `OffreCalculee` sans annotation SOAP) et `adaptateur` (`PointAccesHotelImpl`).
- **A3 (Faute métier partenariat)** : ajout de `AgenceNonPartenaireException` (`@WebFault`) et `ErreurPartenariat`, avec refus vérifié sur le fil (HTTP 500 + `<S:Fault>` + `<detail>` dans `captures/a3-faute-agence-non-partenaire.txt`).
- **A4 (Client `agence` indépendant)** : création de `agence` sans dépendance vers `hotel`, génération `wsimport` (`jaxws-maven-plugin:4.0.5`) à partir du WSDL/XSD local (`src/main/wsdl/hotel.wsdl` et `hotel.xsd`), `ClientSoapHotel`, `ServiceRechercheAgence` et `ConsoleAgence`.
- **A5 (Réservation, authentification, idempotence et paiement fictif)** : ajout de `reserverOffre`, `DemandeReservation`, `CoordonneesPaiement`, `ConfirmationReservation`, `ReservationRefuseeException` (`@WebFault`) et `ErreurReservation` ; vérification du secret via empreinte salée (`PBKDF2WithHmacSHA256` + `MessageDigest.isEqual`), contrôle de disponibilité par période en section synchronisée sur `depot`, idempotence via `(identifiantAgence, cleIdempotence)` et validation des coordonnées de paiement fictives sans conservation du CVC ni du numéro complet.
- **A6 (Multi-hôtels, pannes, délais d'attente et logs)** : instances `LancerHotel` distinctes (`8091`, `8092`) avec tarifs différenciés par hôtel et par agence, journalisation horodatée dans `PointAccesHotelImpl` (sans exposer le CVC ni les secrets), délais d'attente (`connect.timeout` / `request.timeout`) sur le port SOAP et tolérance aux pannes partielles dans `ServiceRechercheAgence`.

## 3. Décisions de conception clés
- **Grain des opérations (A1)** : `rechercherOffres` et `reserverOffre` sont à gros grain afin de limiter les aller-retours réseau et de transmettre un contrat structuré complet.
- **Nature d'une offre (A5)** : une `OffreChambre` est une projection tarifaire et de capacité calculée à la consultation (selon l'hôtel, la durée et l'agence), sans verrouillage préalable ; la disponibilité sur `[dateArrivee, dateDepart)` est contrôlée atomiquement au moment de `reserverOffre`.
- **Authentification par vérificateur salé (A5)** : aucun secret n'est conservé en clair ; `DepotHotelMemoire` génère un sel aléatoire par agence, dérive une empreinte (`PBKDF2WithHmacSHA256`) et compare l'empreinte du secret présenté en temps constant (`MessageDigest.isEqual`).
- **Idempotence et rejeu (A5)** : la réservation est indexée par `(identifiantAgence, cleIdempotence)` avec une empreinte des paramètres ; un rejeu identique restitue la confirmation initiale (`CONFIRMEE_REJEU_IDEMPOTENT`) sans doublon, tandis qu'une réutilisation avec d'autres paramètres lève `CONFLIT_IDEMPOTENCE`.
- **Paiement fictif et confidentialité (A5, A8)** : les champs `numeroCarte`, `moisExpiration`, `anneeExpiration` et `cvc` sont validés côté métier (`PAIEMENT_INVALIDE` si invalides), mais le CVC n'est jamais conservé ni journalisé et seuls les 4 derniers chiffres du numéro de carte sont conservés en mémoire.
- **Refus métier vs panne réseau (A5, A6, A8)** : les fautes métier (`AgenceNonPartenaireException`, `ReservationRefuseeException`) reviennent en enveloppe SOAP `<S:Fault>` avec `<detail>` (HTTP 500) et sont traduites en exceptions applicatives côté client ; les pannes transport (`ConnectException`, timeout) sont isolées par hôtel lors de l'agrégation multi-hôtels.

## 4. Vérification du contrat sur le fil (Étape A7)
- **Captures archivées (`captures/`)** : `a7-wsdl.xml`, `a7-xsd.xml`, `a7-recherche-req.xml`, `a7-recherche-ok.txt`, `a7-reservation-res.txt`, `a7-reservation-rejeu.txt` et `a7-reservation-faute.txt` (en plus de `a3-faute-agence-non-partenaire.txt`).
- **Résultats vérifiés sur le fil** : recherche d'offres (`HTTP/1.1 200 OK`, 3 offres retournées), réservation confirmée (`HTTP/1.1 200 OK`, référence `RES-HOTELLANGUEDOC-1001`, statut `CONFIRMEE`), rejeu idempotent (`HTTP/1.1 200 OK`, même référence `RES-HOTELLANGUEDOC-1001`, statut `CONFIRMEE_REJEU_IDEMPOTENT`) et faute d'authentification (`HTTP/1.1 500 Internal Server Error`, `ReservationRefuseeFault` avec `AUTHENTIFICATION_ECHOUEE`).
- **Traçage d'une donnée (`cleIdempotence` / `referenceReservation`)** : saisie dans `ConsoleAgence` -> `ServiceRechercheAgence` -> `ClientSoapHotel` (`DemandeReservation` généré par `wsimport`) -> XML SOAP 1.1 sur HTTP -> `PointAccesHotelImpl` (log + traduction) -> `ServiceMetierHotel` & `DepotHotelMemoire` (vérification du secret salé, validation paiement fictif, contrôle de clé/disponibilité, génération de `referenceReservation`) -> retour `ConfirmationReservation` -> `ConfirmationAgence` -> affichage CLI.

## 5. Synthèse et regard critique
Le cycle complet (`A0` à `A7`) fonctionne de bout en bout avec `jakarta.*` et Eclipse Metro `4.0.5`. Les limites principales restent l'absence de persistance sur disque après arrêt du processus (`DepotHotelMemoire`) et l'utilisation d'une simulation de paiement et d'une journalisation console adaptées au cadre du TP.

## 6. Usage des outils d'intelligence artificielle générative
Assistant IA utilisé pour aider à structurer les étapes, proposer le code Java/Maven et rédiger la documentation ; toutes les commandes, compilations, appels SOAP et vérifications Git ont été exécutés et contrôlés directement en environnement local, avec nommage en français et relecture personnelle.

## 7. Références
- CM 03 et TD 2 — *Services web SOAP et WSDL*, UE HAI704I, Université de Montpellier, 2026–2027.
- Sujet et annexes du TP 2 — *Services web SOAP*, Bachar Rima, Université de Montpellier, 2026–2027.
- Jakarta XML Web Services 4.0 & Eclipse Metro 4.0.5 (`jaxws-rt`, `jaxws-maven-plugin`).
