# README — TP 2 HAI704I : Services web SOAP

## 1. Présentation du projet
- **Objectif** : Application distribuée en SOAP/WSDL composée de services web hôtels indépendants et d'une agence de voyage cliente qui les interroge, compare les offres et effectue des réservations.
- **Architecture** : Deux projets Maven distincts (`hotel` et `agence`), sans partage de classes Java ni dépendance directe entre eux ; le couplage passe uniquement par le contrat WSDL/XSD (`agence/src/main/wsdl/hotel.wsdl` et `hotel.xsd`).

## 2. Environnement technique
- **JDK** : OpenJDK `17.0.21.1` (minimum requis : Java 17)
- **Maven** : Apache Maven `3.9.6` (minimum requis : 3.9)
- **Pile SOAP** : Eclipse Metro (`com.sun.xml.ws:jaxws-rt:4.0.5`) et `com.sun.xml.ws:jaxws-maven-plugin:4.0.5` (`wsimport`), espace de noms `jakarta.*` exclusivement.
- **Environnement de développement** : Ubuntu Linux (`dptinfo-pret`), éditeur et ligne de commande (`mvn`, `curl`).

## 3. Structure du dépôt
- `hotel/` : service web SOAP d'un hôtel (`contrat`, `adaptateur`, `metier`, `depot`, `LancerHotel`).
- `agence/` : client SOAP indépendant généré via `wsimport` (`client`, `metier`, `cli`, `LancerAgence`, `src/main/wsdl/hotel.wsdl` et `hotel.xsd`).
- `captures/` : captures WSDL, XSD, requêtes/réponses SOAP et fautes métier (`a3-*`, `a7-*`).
- `Compte-Rendu.md` : rapport d'ingénierie détaillé.
- `README.md` : guide de compilation, déploiement et exécution.
- `liens.txt` : lien vers le dépôt GitHub (`https://github.com/Aurelien01codeur/HAI704I-TP2-SOAP.git`) et la vidéo si hébergée à l'extérieur.

## 4. Compilation, démarrage et utilisation
1. Compiler le service hôtel :
   `mvn -f hotel/pom.xml clean package`
2. Publier un ou plusieurs hôtels en processus distincts :
   `mvn -f hotel/pom.xml exec:java -Dexec.args='8091 "Hotel Languedoc" Montpellier 4 mdp_soleil mdp_azur'`
   `mvn -f hotel/pom.xml exec:java -Dexec.args='8092 "Hotel Mediterranee" Montpellier 3 mdp_soleil mdp_azur'`
3. Compiler le client agence (`wsimport` inclus sur le WSDL/XSD local) :
   `mvn -f agence/pom.xml clean package`
4. Lancer la console agence :
   `mvn -f agence/pom.xml exec:java -Dexec.args="AGENCE_SOLEIL mdp_soleil http://localhost:8091/hotel http://localhost:8092/hotel"`
   Commandes : `recherche`, `reserver`, `quitter`.
