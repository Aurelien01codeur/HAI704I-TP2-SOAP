# Compte rendu - TP 2 : Services web SOAP

- Université et formation : Université de Montpellier - Master 1 Informatique, parcours GL (Génie Logiciel)
- UE : HAI704I - Architectures logicielles distribuées
- TP : TP 2 - Services web SOAP (Partie A) et extensions bonus (Parties B, C et D)
- Enseignant responsable : Bachar Rima
- Année universitaire : 2026-2027
- Date : 12 décembre 2026
- Auteur : Jean-Marie Aurélien Wennlassida SILGA - Numéro étudiant : 22619832 - Parcours : GL (Travail individuel)
- Dépôt Git : https://github.com/Aurelien01codeur/HAI704I-TP2-SOAP.git
- Vidéos de démonstration :
  - Vidéo 1 (Partie A, GUI Swing, MTOM) : https://drive.google.com/file/d/1c_NxMb4VxnpwvKUyM6_fJKwiJRbgWRNh/view?usp=sharing
  - Vidéo 2 (Partie B : Spring Boot + Apache CXF + JPA/H2) : https://drive.google.com/file/d/1zFoe961ekQRh0AdkKRafKgKtCImdkVMY/view?usp=sharing

## Table des matières

1. Objectifs du TP et architecture distribuée
2. Démarche par étapes (A0 à A8)
3. Quatre décisions de conception clés
4. Vérification sur le fil (Étape A7)
5. Extensions bonus (Parties B, C et D)
6. Synthèse, regard critique, usage de l'IA et références

## 1. Objectifs du TP et architecture distribuée

L'objectif du TP est de concevoir, publier et valider en processus séparés une application distribuée reposant sur SOAP 1.1 et WSDL 1.1 : des services web d'hôtels autonomes et une agence cliente capable de rechercher des offres sur plusieurs hôtels, de comparer les tarifs propres à chaque agence partenaire, d'effectuer une réservation authentifiée et idempotente, et de poursuivre son exécution lorsqu'un hôtel est indisponible.

Tableau 1 : Répartition des modules, processus et responsabilités

| Module Maven | Processus et port | Rôle principal et classes clés | Dépendances et couplage |
| :--- | :--- | :--- | :--- |
| hotel/ | JVM autonome (LancerHotel) sur les ports 8091 et 8092 | Contrat ServiceHotel, adaptateur PointAccesHotelImpl, métier pur ServiceMetierHotel, dépôt DepotHotel / DepotHotelMemoire | Jakarta XML Web Services 4.0 (Eclipse Metro) uniquement dans l'adaptateur ; aucune dépendance JAX-WS dans le métier |
| agence/ | JVM cliente (LancerAgence --cli ou --gui) | Proxy généré par wsimport, client ClientSoapHotel, orchestration ServiceRechercheAgence, interfaces ConsoleAgence et FenetreAgenceSwing | Aucune dépendance Java vers hotel/ ; couplage limité au contrat WSDL/XSD (agence/src/main/wsdl/) |
| hotel-spring-cxf/ | JVM Spring Boot (HotelSpringCxfApplication) sur /services/hotel | Publication Apache CXF (PublicationCxfConfiguration), externalisation application.properties, persistance DepotHotelJpa | Réutilise ServiceHotel, PointAccesHotelImpl et ServiceMetierHotel sans modification ; bascule mémoire ou JPA/H2 |

Hiérarchie des couches et séparation des responsabilités :

- Côté agence (processus client) :
  - Couche présentation : ConsoleAgence (CLI sans import SOAP) et FenetreAgenceSwing (GUI via SwingWorker)
  - Couche orchestration : ServiceRechercheAgence (agrégation multi-hôtels, tri par prixTotal croissant, gestion des pannes partielles)
  - Couche accès SOAP : ClientSoapHotel (configuration de BindingProvider.ENDPOINT_ADDRESS_PROPERTY, délais 3000 ms / 5000 ms, traduction des fautes SOAP) et classes générées dans agence/target/generated-sources/wsimport/
- Côté hôtel (processus serveur) :
  - Couche exposition SOAP : ServiceHotel (@WebService) et PointAccesHotelImpl (conversion DTOs vers objets métier et exceptions vers @WebFault)
  - Couche métier pure : ServiceMetierHotel (aucune annotation JAX-WS : calcul tarifaire par agence, validation paiement fictif, authentification PBKDF2, idempotence)
  - Couche persistance : interface DepotHotel implémentée par DepotHotelMemoire ou DepotHotelJpa (entités JPA séparées des DTOs du contrat)

## 2. Démarche par étapes (A0 à A8)

### 2.1 Mise en route, contrat et séparation serveur/client (A0 à A4)

- Implémentation : vérification de Java 17 et Maven 3.9+, interrogation de NumberConversion.wso en SOAP 1.1 et SOAP 1.2 puis validation de l'environnement sur date-demo (A0). Définition de ServiceHotel (@WebService, espace de noms http://hotel.hai704i.umontpellier.fr/) avec l'opération à gros grain rechercherOffres (A1). Découpage en trois couches : PointAccesHotelImpl, ServiceMetierHotel (sans dépendance JAX-WS) et DepotHotel (A2). Déclaration de la faute métier AgenceNonPartenaireException (@WebFault) portant ErreurPartenariat (A3). Génération du proxy et des DTOs dans agence/target/generated-sources/wsimport/ par jaxws-maven-plugin:4.0.5 et surcharge dynamique de l'adresse distante par BindingProvider.ENDPOINT_ADDRESS_PROPERTY (A4).
- Justification : isoler ServiceMetierHotel de JAX-WS et de la persistance évite de lier les règles métier au protocole réseau et permet de republier le même code sous Spring Boot et Apache CXF. Côté client, wsimport garantit l'indépendance vis-à-vis des classes internes du serveur.
- Validation : compilation indépendante des projets hotel et agence, vérification des classes engendrées dans target/generated-sources/wsimport/ et capture de la faute HTTP 500 retournée à une agence inconnue (captures/a3-faute-agence-non-partenaire.txt).

### 2.2 Réservation authentifiée, idempotence et agrégation multi-hôtels (A5 à A6)

- Implémentation : ajout de reserverOffre prenant DemandeReservation avec la structure imbriquée CoordonneesPaiement (numeroCarte, moisExpiration, anneeExpiration, cvc) et retournant ConfirmationReservation. Côté serveur, dérivation salée des secrets d'agence via PBKDF2WithHmacSHA256 (sel aléatoire de 16 octets, 65 536 itérations, clé de 256 bits) et comparaison en temps constant par MessageDigest.isEqual. Validation des coordonnées bancaires fictives, abandon immédiat du CVC et masquage du numéro de carte aux quatre derniers chiffres (masquerNumeroCarte). Gestion d'une clé d'idempotence (cleIdempotence) avant le test de disponibilité (A5). Lancement de deux hôtels distincts sur les ports 8091 (Hotel Languedoc) et 8092 (Hotel Mediterranee), application de coefficients tarifaires propres aux agences AGENCE_SOLEIL et AGENCE_AZUR, tri des offres agrégées et configuration des délais réseau (com.sun.xml.ws.connect.timeout = 3000 ms, com.sun.xml.ws.request.timeout = 5000 ms) dans ClientSoapHotel (A6).
- Justification : la réservation modifie l'état des chambres et engage un montant ; elle requiert une authentification forte sans stockage de secret en clair et une idempotence stricte face aux rejeux réseau. Les délais bornés évitent qu'un hôtel arrêté ne fige l'agence.
- Validation : vérification des écarts de tarifs entre AGENCE_SOLEIL et AGENCE_AZUR sur les deux ports, confirmation d'une réservation avec référence unique, retour de la réservation existante avec le statut CONFIRMEE_REJEU_IDEMPOTENT lors d'un rejeu identique, et rejet avec CONFLIT_IDEMPOTENCE si la même clé est soumise avec des paramètres modifiés.

### 2.3 Vérification sur le fil et interface en ligne de commande (A7 à A8)

- Implémentation : capture du WSDL, du schéma XSD et des messages XML sur le réseau (A7). Développement de ConsoleAgence (LancerAgence --cli) déléguant toutes les actions à ServiceRechercheAgence sans import ni appel SOAP direct, contrôle des saisies (dates AAAA-MM-JJ, indices d'offres, valeurs numériques), affichage lisible des refus métier, poursuite de la recherche lorsqu'un hôtel est éteint et sortie propre par la commande quitter (A8).
- Justification : isoler ConsoleAgence de la couche SOAP permet de brancher ensuite l'interface graphique Swing (partie D) sur ServiceRechercheAgence sans dupliquer l'orchestration ni la gestion des fautes.
- Validation : exécution interactive en processus séparés avec arrêt du serveur 8092 pendant la session (l'agence signale l'indisponibilité en une ligne et présente les offres du port 8091), rejet propre des saisies invalides et arrêt sans trace d'exception.

## 3. Quatre décisions de conception clés

1. Grain des opérations du contrat (A1) : le contrat ServiceHotel expose trois opérations à gros grain : rechercherOffres, reserverOffre et recupererPhotoChambre. Chaque appel transporte un objet de transfert complet (DemandeRechercheOffres, DemandeReservation avec CoordonneesPaiement imbriqué) et reçoit une réponse structurée en un seul aller-retour réseau, évitant la fragmentation coûteuse d'appels fins sur HTTP.
2. Notion d'offre et cohérence tarifaire (A5) : une offre désigne une proposition datée pour une chambre, une durée et une agence données, codifiée sous la forme <HOTEL>-<CHAMBRE>-<NUITS>N (par exemple HOTELLANGUEDOC-101-2N). Lors de reserverOffre, ServiceMetierHotel authentifie l'agence, contrôle la correspondance entre l'identifiant d'offre, la chambre et le nombre de nuitées (faute OFFRE_INCOHERENTE sinon) et recalcule le montant avec le coefficient partenaire de l'agence. Le prix confirmé est ainsi toujours égal au prix annoncé lors de la recherche.
3. Sécurité et idempotence au rejeu (A5) : le secret envoyé par l'agence est vérifié contre l'empreinte salée PBKDF2WithHmacSHA256 conservée par le dépôt, sans jamais être rangé en clair ; le CVC n'est jamais conservé et seuls les quatre derniers chiffres de la carte fictive subsistent. Dans le bloc synchronisé synchronized (depot) de ServiceMetierHotel, la recherche par (identifiantAgence, cleIdempotence) précède le contrôle de disponibilité :
  - si la clé existe avec la même empreinte canonique (agence, chambre, dates, voyageur, personnes, prix), l'hôtel renvoie la réservation déjà enregistrée avec le statut CONFIRMEE_REJEU_IDEMPOTENT sans créer de doublon ;
  - si la clé existe avec des paramètres différents, il lève CONFLIT_IDEMPOTENCE ;
  - si la clé est nouvelle, il vérifie la disponibilité de la chambre (CHAMBRE_INDISPONIBLE si occupée) avant d'enregistrer la réservation (CONFIRMEE).
4. Distinction entre refus métier et panne technique (A5, A6, A8) : rechercherOffres est une lecture consultative exposant les tarifs partenaires sans modifier l'état du serveur, tandis que reserverOffre est une écriture modifiant l'occupation des chambres, ce qui justifie l'authentification par secret et l'idempotence. Sur le plan des erreurs, les refus métier sont déclarés par @WebFault et traduits en exceptions client dédiées, alors que les pannes réseau ou délais dépassés sont interceptés séparément dans ServiceRechercheAgence pour maintenir la disponibilité partielle.

Tableau 2 : Classification des refus métier (@WebFault) et des pannes techniques

| Catégorie et code | Origine et condition | Transmission réseau | Traitement côté agence |
| :--- | :--- | :--- | :--- |
| Refus métier AGENCE_NON_PARTENAIRE | Agence inconnue lors d'une recherche ou d'une photo | HTTP 500 + <S:Fault> contenant <AgenceNonPartenaireFault> | Convertie en RefusPartenariatClientException ; l'hôtel est ignoré et signalé dans le journal |
| Refus métier AUTHENTIFICATION_ECHOUEE | Secret présenté invalide lors de reserverOffre | HTTP 500 + <S:Fault> contenant <ReservationRefuseeFault> | Convertie en RefusReservationClientException ; message lisible affiché sans arrêt du client |
| Refus métier OFFRE_INCOHERENTE / PAIEMENT_INVALIDE | Décalage offre/chambre/durée ou carte/date/CVC fictif invalide | HTTP 500 + <S:Fault> contenant <ReservationRefuseeFault> | Convertie en RefusReservationClientException ; l'utilisateur peut corriger sa saisie |
| Refus métier CHAMBRE_INDISPONIBLE / CONFLIT_IDEMPOTENCE | Chambre déjà réservée sur la période ou clé réutilisée avec d'autres paramètres | HTTP 500 + <S:Fault> contenant <ReservationRefuseeFault> | Convertie en RefusReservationClientException ; distinction explicite avec le rejeu idempotent |
| Panne technique (connexion refusée ou timeout) | Processus hôtel arrêté ou délai > 3000 ms / 5000 ms | Exception de transport JAX-WS / socket | Interceptée dans ServiceRechercheAgence ; l'incident est signalé et les autres hôtels répondent normalement |

## 4. Vérification sur le fil (Étape A7)

Les captures réalisées lors des étapes A3 et A7 sont conservées dans captures/ :

- Identification de la version SOAP et de l'enveloppe : tous les échanges utilisent SOAP 1.1, reconnaissable à l'espace de noms http://schemas.xmlsoap.org/soap/envelope/ sur la racine <S:Envelope> et à l'en-tête HTTP Content-type: text/xml; charset=utf-8. Le corps <S:Body> porte directement l'élément de l'opération (<ns2:rechercherOffresResponse xmlns:ns2="http://hotel.hai704i.umontpellier.fr/">).
- Extrait commenté 1 — Réponse de recherche réussie (captures/a7-recherche-res.txt, HTTP 200 OK) :

<S:Envelope xmlns:S="http://schemas.xmlsoap.org/soap/envelope/"><S:Body><ns2:rechercherOffresResponse xmlns:ns2="http://hotel.hai704i.umontpellier.fr/"><offre><identifiantOffre>HOTELLANGUEDOC-101-2N</identifiantOffre><nomHotel>Hotel Languedoc</nomHotel><ville>Montpellier</ville><etoiles>4</etoiles><categorieChambre>Chambre Standard</categorieChambre><capaciteMax>2</capaciteMax><prixTotal>150.0</prixTotal></offre></ns2:rechercherOffresResponse></S:Body></S:Envelope>

Commentaire : on observe directement le résultat de la décision de conception prise en A1 et A5 : une seule réponse retourne l'offre complète avec un identifiant structuré (HOTELLANGUEDOC-101-2N) et le montant total calculé pour les 2 nuitées (150.0).

- Extrait commenté 2 — Faute métier d'agence non partenaire (captures/a3-faute-agence-non-partenaire.txt, HTTP 500) :

<S:Envelope xmlns:S="http://schemas.xmlsoap.org/soap/envelope/"><S:Body><S:Fault><faultcode>S:Server</faultcode><faultstring>L'agence 'AGENCE_INCONNUE' n'est pas partenaire de l'hotel Hotel Languedoc</faultstring><detail><ns2:AgenceNonPartenaireFault xmlns:ns2="http://hotel.hai704i.umontpellier.fr/"><codeErreur>AGENCE_NON_PARTENAIRE</codeErreur><identifiantAgence>AGENCE_INCONNUE</identifiantAgence><messageDetail>L'agence 'AGENCE_INCONNUE' n'est pas partenaire de l'hotel Hotel Languedoc</messageDetail></ns2:AgenceNonPartenaireFault></detail></S:Fault></S:Body></S:Envelope>

Commentaire : l'exception vérifiée annotée @WebFault se traduit sur le fil par un élément <S:Fault> comportant un <detail> typé (<ns2:AgenceNonPartenaireFault>), permettant au client généré de reconstituer l'exception sans analyser une chaîne libre. Par ailleurs, les captures captures/a7-reservation-res.txt et captures/a7-reservation-faute.txt illustrent le cas d'une requête XML manuelle mal fermée (</hot:reserverOffres> au lieu de </hot:reserverOffre>), rejetée en HTTP 500 par JAXB (UnmarshalException / WstxParsingException) avant l'appel métier.

Tableau 3 : Trajet complet d'une valeur de bout en bout (Étape A7)

| Étape de la chaîne | Représentation de prixTotal | Représentation de identifiantOffre | Mécanisme responsable |
| :--- | :--- | :--- | :--- |
| Déclaration Java côté hôtel | Champ private double prixTotal dans OffreChambre | Champ private String identifiantOffre dans OffreChambre | Modèle de transfert du contrat (hotel/contrat/) |
| Schéma XSD généré (captures/a7-xsd.xml) | <xs:element name="prixTotal" type="xs:double"/> | <xs:element name="identifiantOffre" type="xs:string"/> | Mapping JAXB au déploiement du WSDL |
| Message SOAP sur le fil (captures/a7-recherche-res.txt) | <prixTotal>150.0</prixTotal> | <identifiantOffre>HOTELLANGUEDOC-101-2N</identifiantOffre> | Sérialisation XML SOAP 1.1 par Eclipse Metro |
| Classe générée côté agence (wsimport) | Méthode getPrixTotal() dans fr.umontpellier.hai704i.agence.gen.OffreChambre | Méthode getIdentifiantOffre() dans fr.umontpellier.hai704i.agence.gen.OffreChambre | Génération client par jaxws-maven-plugin |

Comparaison serveur/client : la classe OffreChambre côté hôtel et la classe OffreChambre générée côté agence partagent uniquement la structure XML définie par le schéma XSD ; elles n'appartiennent pas au même package, ne partagent aucun bytecode et n'ont aucune dépendance de compilation commune.

## 5. Extensions bonus (Parties B, C et D)

- Partie B (Spring Boot, Apache CXF et persistance JPA/H2 dans hotel-spring-cxf/) : le service hôtel est republié via PublicationCxfConfiguration sur /services/hotel en réutilisant telles quelles les classes ServiceHotel, PointAccesHotelImpl et ServiceMetierHotel. L'assemblage est assuré par injection Spring et la configuration est externalisée dans application.properties. La propriété hotel.stockage permet de basculer par @ConditionalOnProperty entre DepotHotelMemoire et DepotHotelJpa (Spring Data JPA et base H2 dans hotel-spring-cxf/donnees/hotel.mv.db). Les entités JPA (HotelInfoEntite, AgencePartenaireEntite, ChambreEntite, ReservationEntite) sont strictement distinctes des types du contrat WSDL et converties explicitement dans DepotHotelJpa.
- Partie C (transfert binaire et optimisation MTOM/XOP) : l'opération recupererPhotoChambre expose le type xs:base64Binary (byte[] en Java). La classe MesurePhotoMtom interpose un proxy HTTP local pour relever la taille exacte des réponses sur le réseau pour la chambre 101.

Tableau 4 : Comparaison des tailles réseau avec et sans MTOM/XOP (chambre 101)

| Mode d'échange | Fichier de capture | Taille mesurée | Écart par rapport au PNG original |
| :--- | :--- | :--- | :--- |
| Image PNG brute générée | captures/photo_originale_ch101.png | 367 532 octets | Référence (0 %) |
| SOAP sans MTOM (Base64 inline dans le XML) | captures/photo_sans_mtom_ch101.bin | 490 326 octets | +33,4 % (+122 794 octets) |
| SOAP avec MTOM/XOP (MIME multipart) | captures/photo_avec_mtom_ch101.bin | 368 408 octets | +0,24 % (+876 octets d'en-têtes MIME/SOAP) |

Au niveau du contrat WSDL, le type reste xs:base64Binary dans les deux cas ; MTOM agit uniquement sur le transport en remplaçant l'encodage Base64 textuel (+33 %) par une pièce jointe binaire MIME référencée via XOP, tout en restituant une image strictement identique octet par octet.

- Partie D (interface graphique Swing) : FenetreAgenceSwing (LancerAgence --gui) réutilise directement ServiceRechercheAgence sans aucun appel SOAP dans ses gestionnaires d'événements. Les opérations réseau (recherche, réservation, chargement de photo avec bascule MTOM) s'exécutent via SwingWorker hors du fil d'événements graphiques (EDT), et les refus métier comme les hôtels injoignables sont affichés lisiblement dans la zone de journal.

## 6. Synthèse, regard critique, usage de l'IA et références

### 6.1 Synthèse technique

Les neuf points de contrôle de la partie A (0 et A à H) ainsi que les trois extensions bonus (Spring Boot + Apache CXF + JPA/H2, MTOM/XOP et interface graphique Swing) sont opérationnels en processus séparés avec un couplage strictement limité au contrat WSDL/XSD. Les principales difficultés résolues ont porté sur l'alignement exclusif sur l'espace de noms jakarta.*, l'ordonnancement atomique dans le bloc synchronisé (authentification, vérification d'idempotence puis disponibilité) et la séparation entre fautes métier @WebFault et erreurs de transport.

### 6.2 Regard critique et pistes d'amélioration

En mode autonome (hotel/), la persistance en mémoire (DepotHotelMemoire) ne survit pas à l'arrêt du processus, limite levée par l'implémentation DepotHotelJpa de la partie B. Sur le plan de la sécurité, les échanges SOAP 1.1 circulent en clair sur HTTP : bien que le secret soit dérivé par PBKDF2 côté serveur et que les données bancaires soient fictives et masquées, un déploiement en production imposerait HTTPS/TLS ou WS-Security pour protéger le secret en transit. Enfin, l'ajout de tests d'intégration automatisés multi-processus permettrait de rejouer systématiquement les cas de concurrence et de panne partielle.

### 6.3 Usage des outils d'intelligence artificielle générative

- Outil mobilisé : recours ponctuel à Gemini comme appui pour aider à comprendre certains points du sujet et vérifier la rédaction.
- Points où une aide à la compréhension a été demandée : éclaircissement de certains aspects du contrat WSDL/XSD, de la gestion des fautes SOAP et de la logique d'idempotence ou de panne distante, ainsi qu'une relecture de forme du README et du compte rendu.
- Ce qui a réellement influencé le rendu : l'organisation de la démarche par étapes validables et la structuration des quatre décisions de conception attendues.
- Vérification et part personnelle : chaque commande Maven, capture réseau et scénario multi-processus a été exécuté et vérifié manuellement sous Linux avec Java 17 ; la conception de l'architecture, l'écriture du code, les jeux d'essai, les captures et la validation finale sont entièrement personnels.

### 6.4 Références

- Rima, Bachar. Sujet et annexes du TP 2 — HAI704I : Services web SOAP (Partie A et extensions bonus B, C, D). Université de Montpellier, Master 1 Informatique (GL), 2026-2027.
- W3C. Simple Object Access Protocol (SOAP) 1.1, Web Services Description Language (WSDL) 1.1, XML Schema (XSD) et SOAP Message Transmission Optimization Mechanism (MTOM).
- Eclipse Foundation / Apache Software Foundation. Documentation Jakarta XML Web Services 4.0 (Eclipse Metro), Apache CXF et Spring Boot / Spring Data JPA.
- Dépôt Git du projet : https://github.com/Aurelien01codeur/HAI704I-TP2-SOAP.git.
