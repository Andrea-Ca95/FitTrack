# FitTrack

## Descrizione
FitTrack è un'app Android per la gestione di allenamento e alimentazione, con personalizzazione in base all'obiettivo dell'utente (cut, bulk, mantenimento).

## Funzionalità implementate
- Schermata iniziale animata con accesso a login e registrazione
- Registrazione utente con Firebase Authentication
- Login utente con gestione sessione
- Completamento profilo dopo la registrazione
- Salvataggio profilo utente su Cloud Firestore
- Lettura dei dati utente da Firestore
- MainActivity con Toolbar e Bottom Navigation
- Navigazione tramite Navigation Component
- Sezioni principali gestite con Fragment:
  - Home
  - Workout
  - Nutrition
  - Profilo
- Logout dalla sezione profilo

## Struttura progetto
- `StartActivity` → schermata iniziale animata
- `LoginActivity` → accesso utente
- `RegisterActivity` → registrazione utente
- `CompleteProfileActivity` → completamento profilo
- `MainActivity` → contenitore principale con navigation
- `HomeFragment` → home con dati utente
- `WorkoutFragment` → sezione allenamento
- `NutritionFragment` → sezione alimentazione
- `ProfileFragment` → sezione profilo e logout

## Tecnologie utilizzate
- Java
- XML
- Android Studio
- Firebase Authentication
- Cloud Firestore
- Navigation Component
- Material Toolbar
- BottomNavigationView
- GitHub per versionamento

## Stato attuale del progetto
La base architetturale dell'app è completata.  
Sono funzionanti autenticazione, gestione sessione, salvataggio profilo e navigazione principale tra le sezioni.

## Prossimi step
- Gestione del profilo incompleto
- Implementazione reale della sezione Workout
- Implementazione reale della sezione Nutrition
- Aggiunta di ulteriori dati profilo
- Integrazione di ViewModel e DataBinding
- Notifiche o funzionalità extra

## Autore
- Andrea