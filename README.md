# FitTrack

FitTrack è un'app Android sviluppata in Java per la gestione di allenamenti, timer Tabata, profilo fitness, storico attività, calendario, nutrizione, premi e promemoria intelligenti.

L'app nasce come progetto per il corso di Programmazione Mobile e integra Firebase per autenticazione e salvataggio dati, Navigation Component per la navigazione tra schermate, toolbar dinamica, Fragment multipli e WorkManager per attività in background.

---

## Indice

- [Descrizione generale](#descrizione-generale)
- [Funzionalità principali](#funzionalità-principali)
- [Tecnologie utilizzate](#tecnologie-utilizzate)
- [Architettura generale](#architettura-generale)
- [Struttura dell'app](#struttura-dellapp)
- [Firebase](#firebase)
- [Promemoria intelligente con WorkManager](#promemoria-intelligente-con-workmanager)
- [Sistema premi e icone profilo](#sistema-premi-e-icone-profilo)
- [Sistema inviti](#sistema-inviti)
- [Timer Tabata](#timer-tabata)
- [Storico e calendario allenamenti](#storico-e-calendario-allenamenti)
- [Nutrizione](#nutrizione)
- [Come eseguire il progetto](#come-eseguire-il-progetto)
- [Permessi richiesti](#permessi-richiesti)
- [Struttura Firestore](#struttura-firestore)
- [Possibili sviluppi futuri](#possibili-sviluppi-futuri)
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
- ottenere premi e usarli come icone profilo;
- invitare amici tramite codice invito;
- consultare consigli nutrizionali.

L'app utilizza Firebase Authentication per login e registrazione, Cloud Firestore per il salvataggio dei dati e WorkManager per la gestione di task in background.

---

## Funzionalità principali

### Autenticazione e registrazione

L'app permette all'utente di:

- registrarsi con email e password;
- effettuare il login;
- completare il proprio profilo dopo la registrazione;
- fare logout;
- mantenere i dati associati al proprio account Firebase.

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
- promemoria obiettivo settimanale;
- accesso alla schermata `Invita un amico`;
- bacheca aggiornamenti letta da Firestore;
- eventuale banner premio ottenuto.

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
- Cloud Firestore
- WorkManager
- Navigation Component
- Material Components
- Fragment
- Toolbar
- Bottom Navigation
- Recycler / layout dinamici tramite codice Java
- Notifiche Android
- Shared UI con MaterialCardView

---

## Architettura generale

L'app è strutturata con:

- una `MainActivity` principale;
- più Fragment gestiti tramite Navigation Component;
- Firebase come backend;
- Firestore per la persistenza dei dati;
- WorkManager per i task in background;
- toolbar dinamica con icona profilo modificabile;
- bottom navigation per le sezioni principali.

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

---

## Firebase

L'app utilizza Firebase per:

### Authentication

Gestisce:

- registrazione;
- login;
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
- icona profilo selezionata.

---

## Promemoria intelligente con WorkManager

L'app implementa un background task tramite WorkManager.

Il promemoria non invia una notifica generica, ma controlla i dati dell'utente su Firebase.

Il Worker verifica:

1. obiettivo allenamenti settimanali;
2. allenamenti completati nella settimana corrente;
3. numero di allenamenti mancanti.

Se l'obiettivo settimanale è già stato raggiunto, non viene inviata nessuna notifica.

Se l'utente è indietro, viene mostrata una notifica personalizzata.