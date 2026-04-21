# FitTrack

FitTrack è un'app Android dedicata alla gestione di allenamento, nutrizione e organizzazione del percorso fitness, con personalizzazione in base all’obiettivo dell’utente: definizione, massa o mantenimento.

## Funzionalità implementate

- Schermata iniziale animata con accesso a login e registrazione
- Registrazione utente con Firebase Authentication
- Login utente con gestione sessione
- Completamento profilo dopo la registrazione
- Salvataggio profilo utente su Cloud Firestore
- Lettura dei dati utente da Firestore
- MainActivity con Toolbar e Bottom Navigation
- Navigazione tramite Navigation Component
- Profilo accessibile da icona nella toolbar
- Sezioni principali gestite con Fragment:
  - Home
  - Allenamento
  - Alimentazione
  - Profilo

## Sezione Nutrizione

La sezione Nutrizione è stata ampliata con schermate dedicate e contenuti organizzati in modo più utile e coerente con l’obiettivo dell’utente.

### Piano alimentare
- schermata dedicata
- suddivisione in:
  - Colazioni
  - Pranzi
  - Spuntini
  - Cene
- dettaglio per ogni categoria con proposte alimentari indicative
- adattamento dei contenuti in base al goal utente

### Consigli nutrizionali
- schermata dedicata
- consigli su:
  - costanza
  - varietà alimentare
  - gestione dei pasti
  - monitoraggio dei progressi

### Macronutrienti
- schermata dedicata
- spiegazione semplice di:
  - proteine
  - carboidrati
  - grassi
- focus e consigli pratici in base a:
  - Definizione
  - Massa
  - Mantenimento

### Lista della spesa
- schermata dedicata
- suggerimenti base in base all’obiettivo
- lista personalizzata con:
  - aggiunta manuale di elementi
  - checkbox per segnare gli acquisti
  - eliminazione con pressione prolungata
- salvataggio dati utente su Firestore

## Struttura progetto

- `StartActivity` - schermata iniziale animata
- `LoginActivity` - accesso utente
- `RegisterActivity` - registrazione utente
- `CompleteProfileActivity` - completamento profilo
- `MainActivity` - contenitore principale con navigation
- `HomeFragment` - home con dati utente
- `WorkoutFragment` - sezione allenamento
- `NutritionFragment` - sezione alimentazione
- `ProfileFragment` - sezione profilo e logout
- `MealPlanFragment` - accesso al piano alimentare
- `MealCategoryFragment` - dettaglio colazioni, pranzi, spuntini e cene
- `NutritionTipsFragment` - consigli nutrizionali
- `MacrosFragment` - sezione macronutrienti
- `ShoppingListFragment` - lista della spesa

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

La base architetturale dell'app è strutturata e funzionante.  
Sono operative autenticazione, gestione sessione, profilo utente, navigazione principale e una sezione Nutrizione già articolata in più schermate.

## Prossimi step

- Ampliare il profilo utente con ulteriori dati utili
- Rendere reale la sezione Allenamento
- Rifinire ulteriormente il piano alimentare
- Migliorare la grafica generale e la gestione delle stringhe
- Integrare funzionalità aggiuntive per il percorso fitness

## Autore

Andrea