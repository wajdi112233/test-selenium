# Tests fonctionnels automatisés de zoom.com.tn (Selenium + TestNG + Maven)

20 cas de test automatisés sur https://zoom.com.tn/ (boutique PrestaShop), basés sur le projet
`TestNG-Selenium` fourni (Page Object Model, TestNG, Maven) et adaptés au site Zoom.

## Contenu de l'archive

| Livrable | Emplacement |
|---|---|
| Cahier des charges | `docs/01_Cahier_des_charges.docx` |
| Plan de test | `docs/02_Plan_de_test.docx` |
| Cahier de tests (20 cas, Excel) | `docs/03_Cahier_de_tests.xlsx` |
| Projet Maven / code Selenium | `pom.xml`, `src/main/java` (Page Objects + utilitaires) |
| Scripts de tests (20 tests) | `src/test/java/com/zoom/tests/` |
| Configuration TestNG | `testXmlFiles/testng.xml` |
| Jeux de données (CSV) | `src/test/resources/testdata/` |
| Rapport d'exécution HTML | `reports/rapport-execution.html` (généré par `mvn test`) |
| Captures d'écran / traces des échecs | `reports/screenshots/*.png`, `reports/errors/*.txt` (générés en cas d'échec) |
| Rapport final | `docs/11_Rapport_final.pdf` (régénéré par `tools/generate_final_report.py`) |

## Prérequis

- JDK 17 ou supérieur (`java -version`)
- Maven 3.9+ (`mvn -version`)
- Google Chrome (défaut), Firefox ou Edge récent
- Accès Internet (zoom.com.tn, Maven Central, téléchargement automatique du driver par Selenium Manager)
- Python 3 + `pip install reportlab` (uniquement pour le rapport final PDF)

## Exécution

```bash
mvn clean test                          # Chrome, fenêtre visible
mvn clean test -Dheadless=true          # sans fenêtre
mvn clean test -Dbrowser=firefox        # ou edge
mvn clean test -Ddriver.local=true      # utiliser les drivers du dossier drivers/ (placez vos .exe dans drivers/, voir drivers/LISEZMOI.txt)
mvn clean test -Dcart.search.term=clavier   # changer le produit utilisé pour le panier
python tools/generate_final_report.py   # (re)générer docs/11_Rapport_final.pdf avec les résultats
```

Ouvrez ensuite `reports/rapport-execution.html` dans un navigateur. Maven ne s'arrête pas sur un échec de
test (`testFailureIgnore`) afin que les rapports soient toujours produits. Les rapports TestNG standard
sont aussi dans `target/surefire-reports/`.

Exécuter un seul test : lancez la classe ou la méthode depuis l'IDE (clic droit > Run as TestNG), ou créez un testng.xml dédié.
`testXmlFiles/testng.xml` depuis l'IDE).

## Les 20 tests

| ID | Classe | Scénario |
|---|---|---|
| TC01-TC04 | `HomePageTests` | Accueil, en-tête, menu (7 catégories, CSV), produits + pied de page |
| TC05-TC07 | `CategoryTests` | Catégorie PC Portables, catégorie via menu, pagination |
| TC08-TC10 | `SearchTests` | Recherche existante (4 termes, CSV), inexistante, bouton loupe |
| TC11-TC13 | `ProductTests` | Sélection produit, détails (prix/stock), ajout au panier |
| TC14-TC16 | `CartTests` | Contenu du panier, suppression, panier vide |
| TC17-TC19 | `AccountTests` | Page de connexion, connexion invalide (3 jeux, CSV), formulaire d'inscription |
| TC20 | `ContactTests` | Formulaire de contact (saisie sans envoi) |

Les tests pilotés par CSV (TC03, TC08, TC18) produisent plusieurs exécutions : la suite compte donc plus de
20 lignes dans le rapport, pour 20 cas de test.

## Architecture

```
src/main/java/com/zoom/
  pages/   BasePage, HomePage, CategoryPage, SearchResultsPage, ProductPage, CartPage,
           LoginPage, CreateAccountPage, ContactPage      (Page Object Model)
  utils/   Config, DriverFactory, CsvUtils, ScreenshotUtils
src/test/java/com/zoom/
  base/BaseTest          navigateur neuf avant chaque test, fermé après
  listeners/TestListener rapport Extent + capture PNG + trace TXT en cas d'échec
  tests/                 les 20 tests (aucune dépendance entre eux)
```

Choix techniques : attentes explicites uniquement (pas de `Thread.sleep`), premier élément *affiché* (le site
duplique certains éléments pour desktop/mobile), fenêtre fixée à 1920x1080, aucune commande / inscription /
envoi de message sur le site (c'est un site de production).

## Anomalies connues du site (voir le rapport final)

- **ANO-01** : la recherche floue renvoie des produits sans rapport pour une requête absurde. TC09 attend « aucun
  résultat » et **échoue donc tant que le site n'est pas corrigé** : c'est un défaut du site, pas du script.
- **ANO-02** : lien de menu cassé `ttps://zoom.com.tn/954-refrigerateur`.
- **ANO-03** : logo sans texte alternatif.

## Dépannage

- `SessionNotCreatedException` : mettez le navigateur à jour, ou utilisez `-Dbrowser=firefox`.
- Timeouts : augmentez `explicit.wait` / `page.load.timeout` dans `src/test/resources/config.properties`.
- TC13-TC15 échouent : aucun produit « En stock » pour le terme choisi ; changez `cart.search.term`.
- Les sélecteurs sont centralisés dans `src/main/java/com/zoom/pages/` ; en cas de refonte du site, ne modifiez que ces classes.

## Problèmes fréquents sous Windows

- **Ne placez pas le projet dans OneDrive** (`Bureau`, `Documents`) : OneDrive verrouille `target\classes` pendant la
  compilation et provoque des erreurs `bad class file ... NoSuchFileException` puis `cannot find symbol`.
  Copiez le dossier dans un chemin simple, par exemple `C:\dev\zoom-selenium-testng`.
- Utilisez bien `mvn clean test` (et non `mvn install`). Si Maven affiche `Tests are skipped.`, cherchez un
  `skipTests` dans la commande, `MAVEN_OPTS`, `.mvn\maven.config` ou `%USERPROFILE%\.m2\settings.xml`.
  Le pom force désormais `skipTests=false`.
- Au démarrage, vous devez voir `Running TestSuite` puis `>>> DEMARRAGE : ...` pour chaque test. La 1re exécution peut mettre 1 à 2 minutes avant d'ouvrir Chrome (téléchargement du driver) : ne l'interrompez pas (Ctrl+C). La suite complète dure plusieurs minutes.
