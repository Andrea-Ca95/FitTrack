# FitTrack

FitTrack è un'app Android sviluppata in Java per la gestione di allenamenti, timer Tabata, profilo fitness, storico attività, calendario, nutrizione, premi, inviti, promemoria intelligenti e coaching adattivo.

L'app nasce come progetto per il corso di Programmazione Mobile e integra Firebase per autenticazione e salvataggio dati, login con Google, Navigation Component per la navigazione tra schermate, toolbar dinamica, Fragment multipli, WorkManager per attività in background e un algoritmo rule-based per suggerire l'allenamento più adatto.

---

## Indice

- [Descrizione generale](#descrizione-generale)
- [Funzionalità principali](#funzionalità-principali)
- [Tecnologie utilizzate](#tecnologie-utilizzate)
- [Architettura generale](#architettura-generale)
- [Struttura dell'app](#struttura-dellapp)
- [Firebase](#firebase)
- [Promemoria intelligente con WorkManager](#promemoria-intelligente-con-workmanager)
- [Coaching intelligente](#coaching-intelligente)
- [Sistema premi e icone profilo](#sistema-premi-e-icone-profilo)
- [Sistema inviti](#sistema-inviti)
- [Schermata iniziale e icona app](#schermata-iniziale-e-icona-app)
- [Timer Tabata](#timer-tabata)
- [Storico e calendario allenamenti](#storico-e-calendario-allenamenti)
- [Nutrizione](#nutrizione)
- [Requisiti del progetto coperti](#requisiti-del-progetto-coperti)
- [Come eseguire il progetto](#come-eseguire-il-progetto)
- [Permessi richiesti](#permessi-richiesti)
- [Struttura Firestore](#struttura-firestore)
- [Esempio bacheca Firestore](#esempio-bacheca-firestore)
- [Possibili sviluppi futuri](#possibili-sviluppi-futuri)
- [Crediti icone](#crediti-icone)
- [Stato del progetto](#stato-del-progetto)
- [Autore](#autore)

---

## Descrizione generale

FitTrack è un'app fitness pensata per aiutare l'utente a:

- gestire il proprio profilo personale;
- scegliere un obiettivo fisico;
- seguire allenamenti proposti in base all'obiettivo;
- usare un timer Tabata personalizzato;
- salvare gli allenamenti completati;
- monitorare lo storico e il calendario;
- controllare il progresso settimanale;
- ricevere promemoria intelligenti;
- ricevere un consiglio adattivo sull'allenamento più adatto alla giornata;
- ottenere premi e usarli come icone profilo;
- invitare amici tramite codice invito;
- consultare consigli nutrizionali.

L'app utilizza Firebase Authentication per login, registrazione e accesso con Google, Cloud Firestore per il salvataggio dei dati e WorkManager per la gestione di task in background.

---

## Funzionalità principali

### Autenticazione e registrazione

L'app permette all'utente di:

- registrarsi con email e password;
- effettuare il login con email e password;
- accedere o registrarsi tramite account Google;
- completare il proprio profilo dopo la registrazione;
- fare logout;
- mantenere i dati associati al proprio account Firebase.

Dopo l'autenticazione, il flusso utente viene gestito da `UserFlowManager`:

- se il profilo Firestore è già completo, l'utente viene indirizzato alla `MainActivity`;
- se il profilo non è ancora completo, l'utente viene indirizzato alla `CompleteProfileActivity`.

Nel caso del login con Google, Firebase crea automaticamente l'account se non esiste già oppure autentica l'utente se l'account è già presente.

Durante il completamento del profilo l'utente può inserire:

- nome;
- obiettivo fisico;
- codice invito opzionale.

---

### Profilo avanzato

Nel profilo utente sono presenti:

- nome;
- email;
- obiettivo fisico;
- sesso;
- età;
- altezza;
- peso;
- livello attività;
- obiettivo allenamenti settimanali;
- icona profilo selezionata;
- premi ottenuti.

Il pulsante `Salva profilo` compare solo quando l'utente modifica realmente uno dei campi del profilo.

---

### Obiettivi fisici

L'utente può scegliere tra:

- Definizione;
- Massa;
- Mantenimento.

Gli allenamenti e alcuni contenuti dell'app vengono adattati in base all'obiettivo scelto.

---

### Home Dashboard

La Home mostra:

- messaggio di benvenuto;
- obiettivo corrente;
- totale allenamenti completati;
- card `Consiglio` con suggerimento adattivo sull'allenamento;
- promemoria obiettivo settimanale;
- accesso alla schermata `Invita un amico`;
- bacheca aggiornamenti letta da Firestore;
- eventuale banner premio ottenuto.

---

### Coaching intelligente

La Home include una card `Consiglio` che mostra un suggerimento generato da un algoritmo adattivo rule-based.

L'algoritmo considera:

- obiettivo settimanale dell'utente;
- allenamenti completati nella settimana corrente;
- attività manuali inserite nel calendario;
- giorni di inattività;
- giorni consecutivi di allenamento;
- giorni rimanenti alla fine della settimana.

Il risultato viene mostrato con:

- titolo del consiglio;
- messaggio descrittivo;
- punteggio da 0 a 10;
- indicazione sintetica del range;
- icona informativa `i` che spiega criteri e range del punteggio.

Range del punteggio:

- 0-2: recupero o situazione tranquilla;
- 3-5: allenamento leggero o standard;
- 6-7: allenamento consigliato;
- 8-10: priorità alta, allenamento completo consigliato.

Questa funzione rende la Home più dinamica, perché il consiglio non è statico ma viene generato usando dati reali salvati su Firestore.

---

### Allenamenti

La sezione allenamenti propone workout fissi in base all'obiettivo dell'utente.

Ogni allenamento mostra:

- nome workout;
- esercizi;
- lavoro;
- riposo;
- serie;
- set;
- recupero tra set;
- varianti degli esercizi;
- accesso al timer;
- storico dei pesi.

---

### Timer Tabata

Il timer Tabata consente di configurare:

- numero di serie;
- tempo di lavoro;
- tempo di riposo;
- numero di set;
- recupero tra set.

Il timer include:

- countdown iniziale da 10 secondi;
- voce "Iniziamo";
- voce "10 secondi";
- beep a 3, 2, 1;
- suono diverso allo 0;
- doppio beep a metà lavoro;
- voce "Pausa set";
- voce "Ben fatto" a fine allenamento.

Il timer è accessibile sia dagli allenamenti sia dalla toolbar tramite icona cronometro.

---

### Storico allenamenti

L'app salva gli allenamenti completati su Firestore.

Nello storico è possibile visualizzare:

- data e ora;
- serie;
- lavoro;
- riposo;
- set;
- recupero tra set;
- preparazione iniziale;
- tempo totale.

È possibile eliminare allenamenti dallo storico con conferma.

---

### Storico pesi

Per ogni allenamento è possibile salvare i pesi utilizzati per gli esercizi specifici.

Lo storico dei pesi consente di:

- registrare i carichi usati;
- visualizzare l'ultimo peso inserito;
- aggiornare i dati su Firestore.

---

### Calendario allenamenti

Il calendario mostra i giorni in cui l'utente si è allenato.

Sono presenti due tipi di marcatura:

- `X verde`: allenamento completato tramite app;
- `X blu`: attività manuale aggiunta dall'utente.

L'utente può:

- aggiungere attività manuali;
- rimuovere attività manuali senza conferma;
- visualizzare i mesi precedenti e successivi;
- vedere celle calendario uniformi.

---

### Nutrizione

La sezione nutrizione include:

- piano alimentare indicativo;
- suggerimenti per colazioni;
- pranzi;
- spuntini;
- cene;
- indicazioni macro;
- consigli legati all'obiettivo fisico.

La funzione di upload file è stata esclusa per evitare l'uso di Firebase Storage e possibili costi.

---

## Tecnologie utilizzate

- Android Studio
- Java
- Firebase Authentication
- Google Sign-In
- Google Play Services Auth
- Cloud Firestore
- WorkManager
- Navigation Component
- Material Components
- Fragment
- Toolbar
- Bottom Navigation
- Notifiche Android
- MaterialCardView
- Layout XML personalizzati
- Gestione dinamica di componenti tramite codice Java
- Algoritmo adattivo rule-based per coaching intelligente

Nota tecnica: DataBinding + ViewModel non è stato integrato nella versione stabile finale per evitare un refactor rischioso del package del progetto. La versione consegnabile privilegia stabilità, completezza funzionale e demo funzionante.

---

## Architettura generale

L'app è strutturata con:

- una `MainActivity` principale;
- più Fragment gestiti tramite Navigation Component;
- Firebase come backend;
- Firestore per la persistenza dei dati;
- WorkManager per i task in background;
- toolbar dinamica con icona profilo modificabile;
- bottom navigation per le sezioni principali;
- schermate secondarie raggiungibili tramite navigation graph;
- classi dedicate per separare la logica dell'algoritmo di coaching dalla UI.

---

## Struttura dell'app

Le principali schermate dell'app sono:

- `StartActivity`
- `LoginActivity`
- `RegisterActivity`
- `CompleteProfileActivity`
- `MainActivity`
- `HomeFragment`
- `WorkoutFragment`
- `WorkoutDetailFragment`
- `TabataTimerFragment`
- `NutritionFragment`
- `ProfileFragment`
- `CompletedWorkoutsFragment`
- `TrainingCalendarFragment`
- `InviteFriendFragment`
- `SmartCoachingEngine`
- `CoachingRecommendation`

---

## Firebase

L'app utilizza Firebase per autenticazione e salvataggio dati.

### Firebase Authentication

Gestisce:

- registrazione con email e password;
- login con email e password;
- accesso e registrazione tramite Google;
- recupero utente autenticato;
- logout.

### Cloud Firestore

Gestisce:

- dati profilo;
- obiettivi;
- allenamenti completati;
- storico pesi;
- calendario attività manuali;
- premi ottenuti;
- codici invito;
- bacheca news;
- icona profilo selezionata;
- dati usati dall'algoritmo di coaching intelligente.

---

## Promemoria intelligente con WorkManager

FitTrack utilizza WorkManager per gestire un controllo in background legato all'obiettivo settimanale dell'utente.

A differenza di una notifica generica, il Worker legge i dati salvati su Firebase e controlla:

- obiettivo di allenamenti settimanali impostato nel profilo;
- allenamenti completati nella settimana corrente;
- numero di allenamenti mancanti.

Se l'utente ha già raggiunto l'obiettivo settimanale, non viene inviata nessuna notifica.

Se invece l'utente è indietro, viene mostrata una notifica personalizzata.

Esempio:

```text
Ti mancano 2 allenamenti
Hai completato 1 allenamento su 3. Continua per raggiungere il tuo obiettivo settimanale.
```

Nella Home sono presenti tre azioni:

- attivazione del controllo giornaliero;
- disattivazione del controllo giornaliero;
- test immediato del controllo dopo 15 secondi.

Questa funzione dimostra l'utilizzo di un task in background e integra una funzionalità extra tramite notifiche Android.

---

## Coaching intelligente

FitTrack include un algoritmo adattivo di coaching che genera un consiglio personalizzato nella Home.

L'algoritmo è stato implementato tramite due classi dedicate:

- `SmartCoachingEngine`: contiene la logica decisionale;
- `CoachingRecommendation`: rappresenta il risultato prodotto dall'algoritmo.

Il flusso logico è:

1. legge da Firestore l'obiettivo settimanale dell'utente;
2. conta gli allenamenti completati nella settimana corrente;
3. conta le attività manuali inserite nel calendario;
4. calcola i giorni passati dall'ultimo allenamento;
5. calcola eventuali giorni consecutivi di allenamento;
6. valuta quanti giorni mancano alla fine della settimana;
7. genera un punteggio normalizzato da 0 a 10;
8. mostra nella Home un consiglio coerente con il range ottenuto.

Il punteggio viene interpretato così:

- 0-2: recupero o situazione tranquilla;
- 3-5: allenamento leggero o standard;
- 6-7: allenamento consigliato;
- 8-10: priorità alta, allenamento completo consigliato.

Esempi di consigli generati:

- `Recupero attivo consigliato`;
- `Obiettivo raggiunto`;
- `Allenamento leggero di ripresa`;
- `Allenamento consigliato`;
- `Allenamento completo consigliato`;
- `Mantieni la costanza`.

La card include anche una `i` informativa che spiega all'utente in base a quali dati viene calcolato il punteggio.

Questa funzionalità non usa machine learning, ma un algoritmo rule-based. È quindi una logica intelligente e adattiva, perché analizza dati reali dell'utente e restituisce un suggerimento diverso in base alla situazione.

---

## Sistema premi e icone profilo

FitTrack include un sistema di premi ottenibili in base alle azioni dell'utente.

I premi vengono salvati su Firestore e possono essere visualizzati nella sezione `Premi ottenuti` del profilo.

Premi attualmente presenti:

### Costanza settimanale

Viene assegnato quando l'utente raggiunge il proprio obiettivo di allenamenti settimanali.

### Amico invitato

Viene assegnato quando un nuovo utente usa il codice invito dell'utente invitante.

I premi possono essere usati come icone profilo selezionabili.

Icone disponibili:

- icona predefinita;
- manubrio;
- Costanza settimanale;
- Amicizia.

L'icona profilo selezionata viene salvata su Firestore e viene mostrata anche nella toolbar.

---

## Sistema inviti

Ogni utente ha un codice invito personale.

La schermata `Invita un amico` permette di:

- visualizzare il codice invito;
- visualizzare il link invito;
- copiare il link;
- condividere il link;
- vedere lo stato del premio Amicizia.

Durante il completamento del profilo, un nuovo utente può inserire un codice invito opzionale.

Se il codice è valido:

- l'utente invitato salva il riferimento all'utente invitante;
- viene registrato l'invito nella sotto-collezione dell'invitante;
- viene incrementato il contatore di utilizzi del codice;
- l'invitante riceve il premio `Amico invitato`.

Sono presenti controlli per evitare:

- uso di codici inesistenti;
- auto-invito;
- uso multiplo di codici da parte dello stesso utente.

---

## Schermata iniziale e icona app

La schermata iniziale dell'app presenta:

- logo FitTrack;
- animazione del logo dall'alto verso il centro;
- pulsante `Accedi`;
- pulsante `Registrati`;
- sfondo bianco;
- icona launcher personalizzata.

L'animazione iniziale migliora la presentazione dell'app e rende più riconoscibile l'identità visiva del progetto.

---

## Timer Tabata

Il timer è pensato per allenamenti a intervalli.

Valori configurabili:

- serie: da 1 a 100;
- lavoro: da 10 secondi a 15 minuti;
- riposo: da 0 a 10 minuti;
- set: da 2 a 10;
- recupero tra set: da 0 a 10 minuti.

La progressione dei tempi avviene con step diversi:

- 5 secondi fino a 1 minuto;
- 10 secondi fino a 2 minuti;
- 30 secondi oltre i 2 minuti.

Alla fine dell'allenamento, i dati vengono salvati nello storico dell'utente.

---

## Storico e calendario allenamenti

Quando un allenamento viene completato:

- viene salvato su Firestore;
- viene aggiornato lo storico;
- viene mostrato nel calendario con una X verde;
- può contribuire al raggiungimento dell'obiettivo settimanale;
- può sbloccare il premio Costanza settimanale.

Il calendario permette anche di aggiungere attività manuali, segnate con una X blu.

Le attività manuali possono essere rimosse senza conferma, mentre gli allenamenti registrati dall'app devono essere rimossi dallo storico.

---

## Nutrizione

La sezione Nutrizione è strutturata per fornire suggerimenti alimentari indicativi.

Contiene sezioni per:

- colazioni;
- pranzi;
- spuntini;
- cene;
- macro;
- consigli nutrizionali.

La struttura è pensata per essere estesa in futuro con calcoli più dinamici basati sui dati del profilo.

---

## Requisiti del progetto coperti

Il progetto implementa le principali specifiche richieste per l'esame di Programmazione Mobile:

- autenticazione e registrazione;
- integrazione con Firebase per il salvataggio dei dati;
- utilizzo di Activity e Fragment;
- layout personalizzati;
- Navigation Component e Toolbar;
- Background Task tramite WorkManager;
- notifiche Android come funzionalità extra;
- autenticazione tramite Google;
- algoritmo adattivo di coaching;
- funzionalità aggiuntive legate al tema fitness.

Nota: DataBinding + ViewModel non è stato integrato nella versione stabile finale per evitare un refactor rischioso del package del progetto.

---

## Come eseguire il progetto

### Requisiti

- Android Studio;
- JDK compatibile con il progetto;
- dispositivo Android o emulatore;
- connessione internet;
- progetto Firebase configurato;
- file `google-services.json` inserito nel modulo `app`.

### Passaggi

1. Clonare il repository.
2. Aprire il progetto con Android Studio.
3. Controllare che il file `google-services.json` sia presente in:

```text
app/google-services.json
```

4. Sincronizzare Gradle.
5. Collegare un dispositivo fisico o avviare un emulatore.
6. Premere `Run`.

---

## Permessi richiesti

L'app usa il permesso:

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

Il permesso serve per mostrare notifiche su Android 13 e versioni successive.

---

## Struttura Firestore

Esempio semplificato della struttura dati:

```text
users
 └── uidUtente
     ├── uid
     ├── email
     ├── name
     ├── goal
     ├── sex
     ├── age
     ├── height
     ├── weight
     ├── activityLevel
     ├── weeklyWorkoutGoal
     ├── inviteCode
     ├── invitedBy
     ├── selectedProfileIcon
     │
     ├── completed_workouts
     │   └── workoutId
     │       ├── completedAt
     │       ├── workoutName
     │       ├── seriesCount
     │       ├── workSeconds
     │       ├── restSeconds
     │       ├── setCount
     │       ├── setRestSeconds
     │       ├── preparationSeconds
     │       └── totalSeconds
     │
     ├── badges
     │   └── badgeId
     │       ├── title
     │       ├── description
     │       ├── type
     │       ├── iconName
     │       ├── canBeProfileIcon
     │       └── earnedAt
     │
     ├── invites
     │   └── invitedUid
     │       ├── invitedUid
     │       ├── invitedEmail
     │       ├── inviteCode
     │       └── createdAt
     │
     ├── manual_activities
     │   └── activityId
     │       ├── dateKey
     │       ├── activityName
     │       └── createdAt
     │
     └── weight_history
         └── workoutId
             └── exercises
```

Codici invito:

```text
invite_codes
 └── inviteCode
     ├── ownerUid
     ├── createdAt
     └── usedCount
```

Bacheca news:

```text
app_news
 └── newsId
     ├── title
     ├── message
     ├── isActive
     └── createdAt
```

---

## Esempio bacheca Firestore

Collezione:

```text
app_news
```

Documento:

```text
news_001
```

Campi:

```text
title: "Timer Tabata migliorato"
message: "Sono stati aggiunti suoni, voce e storico allenamenti."
isActive: true
createdAt: 1760000000000
```

---

## Possibili sviluppi futuri

Possibili estensioni dell'app:

- calcolo automatico calorie e macronutrienti;
- piani nutrizionali personalizzati;
- scelta dell'orario del promemoria;
- notifiche più avanzate;
- statistiche mensili;
- grafici dei progressi;
- sistema badge più ricco;
- classifica tra amici;
- deep link reale per il sistema inviti;
- sincronizzazione più avanzata degli allenamenti;
- evoluzione dell'algoritmo di coaching con suggerimenti basati anche su progressione dei carichi, recupero percepito e storico mensile;
- esportazione dati utente;
- miglioramento UI/UX;
- maggiore separazione architetturale con ViewModel e DataBinding.

---

## Crediti icone

Alcune icone utilizzate nel progetto derivano da risorse esterne.

Logo principale:

- Icona scaricata da Flaticon

---

## Stato del progetto

Funzionalità principali implementate:

- autenticazione e registrazione;
- login e registrazione con Google;
- completamento profilo;
- Firebase Firestore;
- Activity e Fragment;
- Navigation Component;
- toolbar dinamica;
- layout personalizzati;
- WorkManager;
- notifiche intelligenti;
- algoritmo adattivo di coaching;
- card Consiglio nella Home;
- sistema premi;
- icone profilo selezionabili;
- sistema inviti;
- storico allenamenti;
- storico pesi;
- calendario allenamenti;
- attività manuali;
- nutrizione;
- timer Tabata;
- bacheca aggiornamenti da Firestore;
- schermata iniziale con logo animato;
- icona launcher personalizzata.

---

## Autore

Progetto sviluppato da Andrea Arghittu.