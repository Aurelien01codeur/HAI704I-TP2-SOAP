# README - TP 2 HAI704I : Services web SOAP

## 1. Presentation du projet
Application distribuee en SOAP/WSDL composee de services web d'hotels autonomes et d'une agence de voyage cliente : console interactive (ConsoleAgence) et extensions bonus (Spring Boot / CXF / JPA-H2, MTOM, Swing).

L'agence ne depend d'aucune classe Java d'hotel et passe uniquement par le contrat WSDL/XSD (agence/src/main/wsdl/hotel.wsdl et hotel.xsd).

## 2. Environnement et structure
- JDK 17+ et Maven 3.9+ ; Eclipse Metro (jaxws-rt et jaxws-maven-plugin 4.0.5), jakarta.* ; bonus Spring Boot 4.1.x + CXF 4.2.x + JPA/H2.
- Outils : VS Code / editeur en ligne de commande sous Linux Ubuntu, Maven CLI, curl.
- Dossiers : hotel/, agence/ (dont wsdl/), hotel-spring-cxf/, captures/, Compte-Rendu.md/.pdf, README.md/.pdf, liens.txt.

## 3. Compilation, demarrage et utilisation
1. Compiler hotel :
   mvn -f hotel/pom.xml clean install -DskipTests
2. Demarrer deux hotels (ports 8091 et 8092, secrets passes a l'execution) :
   mvn -f hotel/pom.xml exec:java -Dexec.args='8091 "Hotel Languedoc" Montpellier 4 <SECRET_SOLEIL> <SECRET_AZUR>'
   mvn -f hotel/pom.xml exec:java -Dexec.args='8092 "Hotel Mediterranee" Montpellier 3 <SECRET_SOLEIL> <SECRET_AZUR>'
3. Compiler agence (wsimport genere le client dans target/generated-sources/wsimport) et lancer la CLI :
   mvn -f agence/pom.xml clean package
   mvn -f agence/pom.xml exec:java -Dexec.args='--cli AGENCE_SOLEIL <SECRET_SOLEIL> http://localhost:8091/hotel http://localhost:8092/hotel'
   Commandes CLI : recherche, reserver, quitter.

## 4. Extensions bonus et liens
- Bonus B (Spring Boot + CXF + JPA/H2) : HOTEL_SECRET_SOLEIL=<SECRET_SOLEIL> HOTEL_SECRET_AZUR=<SECRET_AZUR> mvn -f hotel-spring-cxf/pom.xml spring-boot:run
- Bonus C (MTOM) : mvn -f agence/pom.xml test-compile exec:java -Dexec.mainClass="fr.umontpellier.hai704i.agence.client.MesurePhotoMtom" -Dexec.args="http://localhost:8091/hotel AGENCE_SOLEIL 101"
- Bonus D (Swing) : mvn -f agence/pom.xml exec:java -Dexec.args='--gui AGENCE_SOLEIL <SECRET_SOLEIL> http://localhost:8091/hotel http://localhost:8092/hotel'
- Liens (depot Git et video) : voir liens.txt et Compte-Rendu.pdf.
