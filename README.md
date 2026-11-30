# Mes Finances

Application de gestion de finances personnelles pour **Android et iOS**, écrite une seule fois en
Kotlin Multiplatform + Compose Multiplatform.

## Fonctionnalités (v1)
- Dépenses et revenus avec catégories (créées automatiquement au premier lancement)
- Solde total, bilan du mois, navigation de mois en mois
- Liste des opérations groupées par jour, filtre Dépenses / Revenus, modification et suppression
- Budgets mensuels par catégorie, avec alerte à 80 % et en cas de dépassement
- Statistiques : répartition par catégorie (anneau interactif + tableau)
- Catégories personnalisées (nom, icône, couleur), création possible depuis le formulaire d'opération ;
  une catégorie utilisée ne peut pas être supprimée
- Opérations récurrentes (hebdomadaire, mensuelle, trimestrielle, annuelle) : les échéances arrivées
  à terme sont ajoutées automatiquement à l'ouverture de l'appli, avec rattrapage des échéances passées ;
  pause/reprise, modification des prochaines échéances, section « À venir » sur l'accueil
- Devises : €, FCFA (XAF/XOF), $, $ CA, CHF
- Données 100 % locales (base Room/SQLite sur l'appareil)

## Structure
```
shared/      Code commun : UI Compose, ViewModels, base Room, Koin
  commonMain/   ~95 % du code
  androidMain/  création de la base sur Android
  iosMain/      création de la base sur iOS + MainViewController
androidApp/  Application Android (MainActivity)
iosApp/      Projet Xcode (SwiftUI qui affiche l'UI partagée)
```

## Stack
Kotlin 2.4.21 · Compose Multiplatform 1.12.2 · Material 3 · Room 2.8.5 (KMP) · Koin 4.2.2 ·
Navigation Compose 2.10 · kotlinx-datetime 0.7.1 · AGP 9.4.1

## Lancer sur Android
Ouvrir le dossier dans Android Studio et lancer la configuration `androidApp`, ou :
```
./gradlew :androidApp:installDebug
```

## Lancer sur iOS (Mac obligatoire)
Apple n'autorise la compilation iOS que sur macOS avec Xcode.
1. Copier le projet sur un Mac (avec Xcode et un JDK 17+).
2. `chmod +x gradlew`
3. Ouvrir `iosApp/iosApp.xcodeproj` dans Xcode, choisir un simulateur, puis lancer (⌘R).
   La phase « Compile Kotlin Framework » compile le module `shared` automatiquement.
4. Pour un iPhone réel : renseigner votre équipe dans *Signing & Capabilities*.

Alternative : Android Studio sur Mac avec le plugin *Kotlin Multiplatform* lance aussi la cible iOS.

## Tests
```
./gradlew :shared:testAndroidHostTest
```
