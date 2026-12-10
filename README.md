# README — TP 2 HAI704I : Services web SOAP

## 1. Présentation du projet
- **Objectif** : Application distribuée en SOAP/WSDL composée de services web hôtels indépendants et d'une agence de voyage cliente qui les interroge, compare les offres et effectue des réservations.
- **Architecture** : Deux projets Maven distincts (`hotel` et `agence`), sans partage de classes Java ni dépendance directe entre eux ; le seul couplage passe par le contrat WSDL/XSD.

## 2. Environnement technique
- **JDK** : OpenJDK `17.0.21.1` (minimum requis : Java 17)
- **Maven** : Apache Maven `3.9.6` (minimum requis : 3.9)
- **Pile SOAP** : Eclipse Metro (`com.sun.xml.ws:jaxws-rt:4.0.5`) et `com.sun.xml.ws:jaxws-maven-plugin:4.0.5` (`wsimport`), espace de noms `jakarta.*` exclusivement.
- **Environnement de développement** : Ubuntu Linux (`dptinfo-pret`), éditeur et ligne de commande (`mvn`, `curl`, `pdftotext`).

## 3. Structure du dépôt
- `hotel/` : service web SOAP d'un hôtel (contrat, point d'accès/adaptateur, service métier, dépôt en mémoire). *(à créer à partir de A1)*
- `agence/` : client SOAP de l'agence (classes générées via `wsimport`, couche d'accès SOAP, logique métier d'agence, interface CLI). *(à créer à partir de A4)*
- `captures/` : captures WSDL, XSD, requêtes/réponses SOAP et fautes métier (étape A7).
- `Compte-Rendu.md` / `Compte-Rendu.pdf` : rapport d'ingénierie détaillé.
- `README.md` / `README.pdf` : guide de compilation, déploiement et exécution.
- `liens.txt` : lien vers le dépôt GitHub (et la vidéo si hébergée à l'extérieur).

## 4. Compilation, démarrage et utilisation
*(Cette section sera complétée étape par étape au fur et à mesure de l'implémentation de `hotel` et `agence`.)*
