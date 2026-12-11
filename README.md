# README — TP 2 HAI704I : Services web SOAP

## 1. Présentation du projet
- **Objectif** : Application distribuée en SOAP/WSDL composée de services web hôtels indépendants et d'une agence de voyage cliente qui les interroge, compare les offres et effectue des réservations.
- **Architecture** : Deux projets Maven distincts (`hotel` et `agence`), sans partage de classes Java ni dépendance directe entre eux ; le seul couplage passe par le contrat WSDL/XSD.

## 2. Environnement technique
- **JDK** : OpenJDK `17.0.21.1` (minimum requis : Java 17)
- **Maven** : Apache Maven `3.9.6` (minimum requis : 3.9)
- **Pile SOAP** : Eclipse Metro (`com.sun.xml.ws:jaxws-rt:4.0.5`) et `com.sun.xml.ws:jaxws-maven-plugin:4.0.5` (`wsimport`), espace de noms `jakarta.*` exclusivement.
- **Environnement de développement** : Ubuntu Linux (`dptinfo-pret`), éditeur et ligne de commande (`mvn`, `curl`).

## 3. Structure du dépôt
- `hotel/` : service web SOAP d'un hôtel organisé par responsabilités :
  - `contrat/` : `ServiceHotel`, `DemandeRechercheOffres`, `OffreChambre`, `AgenceNonPartenaireException`, `ErreurPartenariat`, `DemandeReservation`, `ConfirmationReservation`, `ReservationRefuseeException`, `ErreurReservation`
  - `adaptateur/` : `PointAccesHotelImpl`
  - `metier/` : `ServiceMetierHotel`, `CritereRechercheMetier`, `OffreCalculee`, `PartenariatRefuseException`, `CommandeReservationMetier`, `ResultatReservationMetier`, `RefusReservationMetierException`
  - `depot/` : `DepotHotel`, `DepotHotelMemoire`, `ChambreDonnee`, `ReservationEnregistree`
  - point d'entrée : `LancerHotel`
- `agence/` : client SOAP indépendant généré via `wsimport` (`src/main/wsdl/hotel.wsdl` + `hotel.xsd`) :
  - `client/` : `ClientSoapHotel`, `RefusPartenariatClientException`, `RefusReservationClientException`
  - `metier/` : `ServiceRechercheAgence`, `OffreAgence`, `ConfirmationAgence`
  - `cli/` : `ConsoleAgence`
  - point d'entrée : `LancerAgence`
- `captures/` : captures WSDL, XSD, requêtes/réponses SOAP et fautes métier (`a3-faute-agence-non-partenaire.txt`, etc.).
- `Compte-Rendu.md` / `Compte-Rendu.pdf` : rapport d'ingénierie détaillé.
- `README.md` / `README.pdf` : guide de compilation, déploiement et exécution.
- `liens.txt` : lien vers le dépôt GitHub (`https://github.com/Aurelien01codeur/HAI704I-TP2-SOAP.git`) et la vidéo si hébergée à l'extérieur.

## 4. Compilation, démarrage et utilisation (état actuel : A6)
- Compiler le service hôtel : `cd hotel && mvn clean package`
- Publier un ou plusieurs hôtels en processus distincts :
  - `mvn exec:java -Dexec.args='8091 "Hotel Languedoc" Montpellier 4 mdp_soleil mdp_azur'`
  - `mvn exec:java -Dexec.args='8092 "Hotel Mediterranee" Montpellier 3 mdp_soleil mdp_azur'`
- Compiler le client agence (génération `wsimport` incluse) : `cd agence && mvn clean package`
- Lancer la console agence sur plusieurs hôtels :
  - `mvn exec:java -Dexec.args="AGENCE_SOLEIL mdp_soleil http://localhost:8091/hotel http://localhost:8092/hotel"`
