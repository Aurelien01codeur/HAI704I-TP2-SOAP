# README - TP 2 HAI704I : Services web SOAP

- **Universite de Montpellier** - Master 1 Informatique (parcours Genie Logiciel)
- **UE** : HAI704I - Architectures logicielles distribuees (2026-2027)
- **Auteur** : Jean-Marie Aurelien Wennlassida SILGA (n° etudiant `22619832`)
- **Depot Git** : https://github.com/Aurelien01codeur/HAI704I-TP2-SOAP.git
- **Videos de demonstration** :
  - Video 1 (Partie A complete, CLI, Swing, MTOM) : https://drive.google.com/file/d/1c_NxMb4VxnpwvKUyM6_fJKwiJRbgWRNh/view?usp=sharing
  - Video 2 (Bonus B - Spring Boot + Apache CXF + JPA/H2) : https://drive.google.com/file/d/1zFoe961ekQRh0AdkKRafKgKtCImdkVMY/view?usp=sharing

---

## 1. Environnement technique et developpement

- **Systeme d'exploitation** : Ubuntu Linux 24.04.1 LTS
- **JDK** : OpenJDK `17.0.21.1` (`java -version`)
- **Outil de construction** : Apache Maven `3.9.6` (`mvn -v`)
- **Environnement de developpement** : Visual Studio Code `1.146.0` + terminal et commandes Maven (`mvn`)
- **Pile SOAP et dependances** :
  - Jakarta XML Web Services 4.0 / Eclipse Metro : `com.sun.xml.ws:jaxws-rt:4.0.5`
  - Generation client WSDL : `com.sun.xml.ws:jaxws-maven-plugin:4.0.5` (`wsimport`)
  - Espace de noms utilise exclusivement : `jakarta.jws.*`, `jakarta.xml.ws.*`, `jakarta.xml.bind.*`
  - Bonus B : `spring-boot-starter-parent:4.1.1`, `cxf-spring-boot-starter-jaxws:4.2.3`, `spring-boot-starter-data-jpa`, base embarquee `com.h2database:h2`
  - Bonus D : Swing (`javax.swing`, inclus dans le JDK 17)

---

## 2. Organisation des projets et structure des sources

L'application repose sur **trois projets Maven independants**. Le module `agence` n'a aucune dependance Java ou Maven envers `hotel` ou `hotel-spring-cxf` : il ne connait que le contrat WSDL/XSD.

- `hotel/` : service web SOAP autonome (Eclipse Metro, `Endpoint.publish`)
  - `contrat/` : `@WebService`, `@WebFault`, DTOs JAXB (`DemandeRechercheOffres`, `OffreChambre`, `DemandeReservation`, `CoordonneesPaiement`, `ConfirmationReservation`)
  - `adaptateur/` : `PointAccesHotelImpl` (traduction DTO <-> metier, conversion refus -> fautes SOAP)
  - `metier/` : `ServiceMetierHotel` et modeles purs (aucune annotation JAX-WS)
  - `depot/` : interface `DepotHotel` et implementation en memoire `DepotHotelMemoire`
  - `LancerHotel` (a la racine `fr.umontpellier.hai704i.hotel`, point d'entree `main`, publication HTTP)
- `agence/` : client SOAP independant (CLI + GUI Swing)
  - `src/main/wsdl/` : contrat local `hotel.wsdl` et `hotel.xsd`
  - `client/` : `ClientSoapHotel` (appels proxies JAX-WS, timeouts, conversion des fautes SOAP), `MesurePhotoMtom` (Bonus C)
  - `metier/` : `ServiceRechercheAgence`, `OffreAgence`, `ConfirmationAgence` (agregation multi-hotels, tri par prix, orchestration sans dependance UI)
  - `cli/` : `ConsoleAgence` (interface ligne de commande sans aucun appel SOAP)
  - `gui/` : `FenetreAgenceSwing` (interface Swing reutilisant `ServiceRechercheAgence`)
  - `LancerAgence` (a la racine `fr.umontpellier.hai704i.agence`, aiguillage `--cli` / `--gui`)
- `hotel-spring-cxf/` : Bonus B (republication Spring Boot + Apache CXF + JPA/H2)
  - `src/main/resources/application.properties` : configuration externalisee (port, chemin CXF, mode de stockage, secrets)
  - `configuration/` : `PublicationCxfConfiguration` (bean CXF `EndpointImpl` et selection du depot memoire ou JPA)
  - `persistance/jpa/` : entites `@Entity` separees des DTOs WSDL (`HotelInfoEntite`, `ChambreEntite`, `AgencePartenaireEntite`, `ReservationEntite`), repositories Spring Data, `DepotHotelJpa`
  - `HotelSpringCxfApplication` (point d'entree Spring Boot)
- `captures/` : captures WSDL/XSD, requetes/reponses SOAP, fautes et mesures MTOM

### Generation du client et classpath
- **Ou et comment le client est engendre** : lors de `mvn -f agence/pom.xml package` (phase `generate-sources`), `jaxws-maven-plugin:4.0.5` lit `agence/src/main/wsdl/hotel.wsdl` et `hotel.xsd` et genere le proxy (`ServiceHotelService`, `ServiceHotel`) et les types JAXB dans `agence/target/generated-sources/wsimport/` sous le package `fr.umontpellier.hai704i.agence.gen`.
- **Classpath** :
  - `hotel` : classes compilees du serveur + `jaxws-rt:4.0.5` (sans code client).
  - `agence` : classes compilees de l'agence + classes generees dans `target/generated-sources/wsimport/` + `jaxws-rt:4.0.5` (sans aucun `.class` ni dependance de `hotel`).
  - `hotel-spring-cxf` : classes de contrat/metier + adaptateurs Spring/CXF/JPA + Spring Boot `4.1.1` + Apache CXF `4.2.3` + H2.

---

## 3. Configuration des secrets et jeu de donnees fictif

- **Secrets des agences partenaires** :
  - Aucun secret n'est code en dur. Cote hotel autonome, ils sont fournis en arguments de ligne de commande et haches en memoire avec sel (verification en temps constant). Cote Spring Boot, ils sont lus depuis les variables d'environnement `HOTEL_SECRET_SOLEIL` et `HOTEL_SECRET_AZUR` (via `application.properties`). Cote agence, l'identifiant et le secret sont passes au lancement (`--cli <ID_AGENCE> <SECRET> <URL_1> ...`).
- **Jeu de donnees fictif amorce au demarrage** :
  - **Agences partenaires reconnues** : `AGENCE_SOLEIL` (remise partenaire `-10 %`) et `AGENCE_AZUR` (remise partenaire `-5 %`).
  - **Chambres initialisees par hotel** (ex. `Hotel Languedoc` port `8091` et `Hotel Mediterranee` port `8092`) :
    - Chambre `101` - `Chambre Standard` (capacite `2` personnes ; ex. `150,00 EUR` pour 2 nuits avec remise `AGENCE_SOLEIL`)
    - Chambres `102` et `201` - `Chambre Double` / `Suite` (capacites `2` a `4` personnes selon l'hotel)
  - **Donnees de test recommandees pour la demonstration** :
    - Ville : `Montpellier`, dates futures : `2026-12-20` au `2026-12-23` (3 nuits), `2` personnes, `3` etoiles minimum, budget max `500`.
    - Paiement fictif : numero de carte fictif a 16 chiffres (ex. `4000123456789010`), mois `12`, annee `2028`, CVC fictif `123` (ni le numero complet ni le CVC ne sont conserves ou reaffichés).

---

## 4. Ordre de construction et d'execution

### Etape 1 - Compiler le module `hotel`
    mvn -f hotel/pom.xml clean install -DskipTests

### Etape 2 - Demarrer au moins deux processus hotels (ports `8091` et `8092`)
Ouvrir deux terminaux distincts et lancer les serveurs **avant** l'agence :

- **Terminal 1 (Hotel 1 - port `8091`)** :
    mvn -f hotel/pom.xml exec:java -Dexec.args='8091 "Hotel Languedoc" Montpellier 4 SECRET_SOLEIL_DEMO SECRET_AZUR_DEMO'
- **Terminal 2 (Hotel 2 - port `8092`)** :
    mvn -f hotel/pom.xml exec:java -Dexec.args='8092 "Hotel Mediterranee" Montpellier 3 SECRET_SOLEIL_DEMO SECRET_AZUR_DEMO'

*(Verification WSDL dans un navigateur : `http://localhost:8091/hotel?wsdl` et `http://localhost:8092/hotel?wsdl`.)*

### Etape 3 - Compiler `agence` (`wsimport`) et demarrer la CLI
Dans un **Terminal 3** :

    mvn -f agence/pom.xml clean package
    mvn -f agence/pom.xml exec:java -Dexec.args='--cli AGENCE_SOLEIL SECRET_SOLEIL_DEMO http://localhost:8091/hotel http://localhost:8092/hotel'

*(Pour verifier la tarification differenciee par agence, relancer avec `AGENCE_AZUR SECRET_AZUR_DEMO`.)*

### Etape 4 - Utilisation du menu CLI et arret propre
La couche `ConsoleAgence` dialogue uniquement avec `ServiceRechercheAgence` (aucun appel SOAP direct) :
1. **`1` / `recherche`** : saisir la ville (`Montpellier`), la date d'arrivee (`AAAA-MM-JJ`), la date de depart (`AAAA-MM-JJ`), le nombre de personnes, le nombre d'etoiles minimum et le prix maximum. Les offres des hotels joignables sont agregees et triees par prix croissant ; un hotel eteint est signale sans interrompre la recherche.
2. **`2` / `reserver`** : choisir le numero de l'offre affichee, saisir le prenom et le nom du voyageur, puis les coordonnees bancaires fictives (numero a 16 chiffres, mois `1..12`, annee future, CVC numerique). L'application affiche la reference de reservation obtenue ou un message clair en cas de refus metier (`@WebFault`).
3. **`0` / `quitter`** : ferme le scanner et termine proprement le processus client (`code de sortie 0`). Les serveurs hotels s'arretent proprement via `Ctrl+C`.

---

## 5. Execution des parties bonus (B, C, D)

### Bonus B - Republication Spring Boot + Apache CXF + Persistance JPA/H2
    HOTEL_SECRET_SOLEIL=SECRET_SOLEIL_DEMO HOTEL_SECRET_AZUR=SECRET_AZUR_DEMO mvn -f hotel-spring-cxf/pom.xml spring-boot:run

- **Endpoint SOAP CXF** : `http://localhost:8091/services/hotel` (WSDL sur `http://localhost:8091/services/hotel?wsdl`).
- **Configuration** : `hotel-spring-cxf/src/main/resources/application.properties` (`server.port=8091`, `cxf.path=/services`, `hotel.stockage=jpa`, base H2 `jdbc:h2:file:./donnees/hotel;AUTO_SERVER=TRUE`, console H2 active sur `http://localhost:8091/h2-console`).
- **Compatibilite client** : le client `agence` fonctionne sans recompilation en passant l'URL `http://localhost:8091/services/hotel`.

### Bonus C - Transfert binaire d'image et comparaison MTOM/XOP
    mvn -f agence/pom.xml test-compile exec:java -Dexec.mainClass="fr.umontpellier.hai704i.agence.client.MesurePhotoMtom" -Dexec.args="http://localhost:8091/hotel AGENCE_SOLEIL 101"

- Compare la taille de l'image brute (`367 532` octets), du message SOAP Base64 inline (`490 326` octets, `+33,4 %`) et du message MIME multipart avec MTOM/XOP active (`368 408` octets).

### Bonus D - Interface graphique Swing
    mvn -f agence/pom.xml exec:java -Dexec.args='--gui AGENCE_SOLEIL SECRET_SOLEIL_DEMO http://localhost:8091/hotel http://localhost:8092/hotel'

- `FenetreAgenceSwing` delegue toutes les operations a `ServiceRechercheAgence` dans des `SwingWorker` (aucun appel SOAP dans les ecouteurs Swing, aucun blocage de l'EDT).
