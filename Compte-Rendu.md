# Compte rendu - TP 2 : Services web SOAP

## Page de titre

- Universite et formation : Universite de Montpellier - Master 1 Informatique, parcours GL (Genie Logiciel)
- UE : HAI704I - Architectures logicielles distribuees
- TP : TP 2 - Services web SOAP (Partie A) et extensions bonus (Parties B, C et D)
- Enseignant responsable : Bachar Rima
- Annee universitaire : 2026-2027
- Date : 12 decembre 2026
- Auteur : Jean-Marie Aurelien Wennlassida SILGA - Numero etudiant : 22619832 - Parcours : GL (Travail individuel)
- Depot Git : https://github.com/Aurelien01codeur/HAI704I-TP2-SOAP.git
- Video de demonstration : <A_COMPLETER_AVANT_EXPORT_PDF>

## Table des matieres
1. Objectifs du TP et architecture
2. Demarche par etapes (A0 a A8)
3. Quatre decisions de conception cles
4. Verification sur le fil (Etape A7)
5. Extensions bonus (Parties B, C et D)
6. Synthese, regard critique, IA et references

## 1. Objectifs du TP et architecture
Concevoir et valider en processus separes des services web SOAP/WSDL d'hotels autonomes et une agence cliente : recherche multi-hotels, comparaison tarifaire, reservation authentifiee et idempotente, gestion des fautes metier et resilience aux pannes partielles.

- hotel/ : contrat SOAP (ServiceHotel), adaptateur (PointAccesHotelImpl), service metier pur sans JAX-WS (ServiceMetierHotel), depot derriere interface (DepotHotel) et point d'entree (LancerHotel).
- agence/ : aucune dependance Java vers hotel ; classes engendrees par wsimport depuis agence/src/main/wsdl/hotel.wsdl et hotel.xsd, orchestrees par ServiceRechercheAgence pour ConsoleAgence (CLI) et FenetreAgenceSwing (GUI).

## 2. Demarche par etapes (A0 a A8)
- A0 : verification Java 17 / Maven 3.9+, tests SOAP 1.1/1.2 sur NumberConversion.wso et prise en main de date-demo.
- A1 : contrat ServiceHotel (@WebService) avec operation a gros grain rechercherOffres.
- A2 : separation adaptateur / metier / depot (ServiceMetierHotel sans JAX-WS).
- A3 : faute metier AgenceNonPartenaireException (@WebFault) renvoyant HTTP 500 avec <S:Fault> et <detail>.
- A4 : client agence engendre par wsimport et URL configurable a l'execution.
- A5 : reserverOffre avec CoordonneesPaiement imbrique, empreinte PBKDF2 salee, masquage carte/CVC et cle d'idempotence.
- A6 : plusieurs hotels (8091, 8092), tarifs par agence, tri des offres et delais d'attente (3 s / 5 s).
- A7 : captures WSDL, XSD et enveloppes XML (section 4).
- A8 : ConsoleAgence sans appel SOAP direct, saisies invalides, refus metier, pannes partielles et arret propre.

## 3. Quatre decisions de conception cles
1. Grain des operations (A1) : operations a gros grain (rechercherOffres, reserverOffre, recupererPhotoChambre) prenant un DTO complet et retournant une structure complete en un aller-retour reseau, avec regroupement des donnees bancaires fictives dans CoordonneesPaiement.
2. Notion d'offre et coherence tarifaire (A5) : une offre designe une chambre pour une duree et une agence donnees (identifiant <HOTEL>-<CHAMBRE>-<NUITS>N). La reservation exige le secret de l'agence, recalcule le montant et verifie la coherence chambre/duree/offre (OFFRE_INCOHERENTE sinon) afin que le prix confirme egale toujours le prix annonce.
3. Securite et idempotence (A5) : secrets derives avec sel aleatoire par PBKDF2WithHmacSHA256 et compares en temps constant (MessageDigest.isEqual) ; CVC jamais conserve et carte masquee aux 4 derniers chiffres. Dans la section synchronisee, la recherche par cle d'idempotence precede le test de disponibilite : un rejeu identique retourne la reservation initiale (CONFIRMEE_REJEU_IDEMPOTENT), un rejeu avec parametres differents leve CONFLIT_IDEMPOTENCE.
4. Refus metier vs panne technique (A5, A6, A8) : les refus du domaine sont declares via @WebFault (HTTP 500 + <S:Fault>) et traduits en exceptions metier cote client, tandis que les erreurs reseau ou delais depasses sont interceptes separement pour poursuivre la recherche sur les hotels joignables.

## 4. Verification sur le fil (Etape A7)
- Version et enveloppe : SOAP 1.1 (http://schemas.xmlsoap.org/soap/envelope/), racine <S:Envelope> et <S:Body> portant l'operation ; les fautes metier retournent HTTP 500 avec <S:Fault> et <detail> type (ex. CHAMBRE_INDISPONIBLE).
- Trajet d'une valeur (ex. prixTotal / identifiantAgence) : champ Java cote hotel -> element du schema XSD (captures/a7-xsd.xml) -> balise XML dans le message SOAP (captures/a7-recherche-res.txt) -> propriete de la classe generee par wsimport cote agence. Les classes hotel et agence partagent le contrat XML, pas le code Java.

## 5. Extensions bonus (Parties B, C et D)
- Partie B (hotel-spring-cxf) : reutilise le module hotel, publie via Apache CXF (/services/hotel), externalise la configuration dans application.properties et propose les depots memoire et JPA/H2 (entites JPA separees des types du contrat).
- Partie C (MTOM) : recupererPhotoChambre echange un byte[] (xs:base64Binary) ; comparaison Base64 dans le XML (~33 % de surcout) vs envoi MIME/XOP avec MTOM (captures dans captures/).
- Partie D (Swing) : FenetreAgenceSwing appelle ServiceRechercheAgence hors EDT (SwingWorker) et affiche les refus et indisponibilites dans l'interface.

## 6. Synthese, regard critique, IA et references
- Synthese et limites : parties A0-A8 et bonus B/C/D operationnels en processus separes ; limites liees au stockage memoire par processus en mode autonome et a l'absence de TLS/WS-Security sur le transport.
- Usage IA :
  * Outil : recours ponctuel a Gemini comme appui pour aider a comprendre certains points du sujet et verifier la redaction.
  * Points ou une aide a la comprehension a ete demandee : eclaircissement de certains aspects du contrat WSDL/XSD, de la gestion des fautes SOAP et de la logique d'idempotence ou de panne distante, ainsi qu'une relecture de forme du `README` et du compte rendu.
  * Part personnelle : la conception, l'ecriture du code, les tests et la validation sur la machine restent entierement de mon fait.
- References : sujet et annexes TP 2 HAI704I (Bachar Rima, 2026-2027), specifications SOAP 1.1 / WSDL 1.1 / XSD, depot Git du projet.
