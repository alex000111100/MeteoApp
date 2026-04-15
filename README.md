# MeteoApp 🌤️

MeteoApp è un'applicazione da riga di comando (CLI) sviluppata in puro Java che permette di consultare le condizioni meteorologiche attuali e le previsioni a 5 giorni di qualsiasi città nel mondo.

Il progetto è stato concepito con un approccio **Zero-Dependency**: non utilizza librerie esterne di terze parti (come Jackson, Gson o Apache HttpClient) per effettuare le chiamate di rete o per il parsing del JSON. Sfrutta invece le API native di Java (`java.net.http.HttpClient`) e algoritmi custom per la manipolazione delle stringhe, rendendolo un ottimo progetto di studio per comprendere il networking e la gestione dei dati a basso livello.

## 🚀 Funzionalità Principali

* **Meteo in Tempo Reale:** Recupera la temperatura attuale di una città.
* **Previsioni a 5 Giorni:** Tabella riassuntiva con temperature minime e massime.
* **Architettura Efficiente:** Utilizza una singola istanza riutilizzabile di `HttpClient` per minimizzare l'overhead di rete.
* **Nessuna API Key richiesta:** Si appoggia alle API pubbliche e gratuite di [Open-Meteo](https://open-meteo.com/).

## 🛠️ Prerequisiti

* **Java Development Kit (JDK):** Versione 11 o superiore (consigliata JDK 21 per sfruttare a pieno le ottimizzazioni).
* **IDE:** Eclipse, IntelliJ IDEA, o VS Code.
* **Testing:** JUnit 5 (se si desidera eseguire la suite di test).

## 💻 Installazione ed Esecuzione

1.  **Clona o scarica il repository:** Estrai i file nel tuo workspace locale.
2.  **Importa il progetto:**
    * In *Eclipse*: `File > Import > General > Projects from Folder or Archive`.
3.  **Avvia l'applicazione:**
    * Naviga nella classe `it.personal.meteoapp.MeteoApp`.
    * Esegui il metodo `main`.

## 📖 Utilizzo (CLI)

L'interfaccia utente è un loop interattivo continuo. 
* **Meteo Corrente:** Digita semplicemente il nome della città (es. `Roma`, `New York`).
* **Previsioni a 5 Giorni:** Aggiungi il flag `-p` dopo il nome della città (es. `Milano -p`).
* **Uscita:** Digita il comando `close` per terminare il processo in modo pulito.

## 🏗️ Architettura e Flusso Dati

L'applicazione affronta il disallineamento standard tra l'input utente (testuale) e i requisiti delle API meteorologiche (geospaziali) orchestrando due richieste HTTP sequenziali all'interno di `MeteoService`:

1.  **Geocoding API:** Traduce il nome della città (es. "Napoli") nelle relative coordinate (Latitudine/Longitudine).
2.  **Weather API:** Utilizza le coordinate appena ricavate per interrogare il database meteorologico e recuperare l'oggetto JSON desiderato.

Il parsing del JSON avviene in modo nativo tramite metodi custom (`extractJsonValue`, `extractJsonArray`) che individuano i token chiave all'interno della stringa raw ed estraggono i dati isolando gli array e pulendo i caratteri di escape.

## ⚠️ Gestione degli Errori e Casi Limite

L'applicazione è progettata per essere resiliente contro input anomali e instabilità di rete. Di seguito le strategie di gestione implementate:

| Scenario / Caso Limite | Gestione dell'Applicazione |
| :--- | :--- |
| **Input vuoto o soli spazi bianchi** | L'app salta il ciclo e richiede un nuovo input senza fare costose chiamate di rete (previene sprechi di banda). |
| **Città con spazi (es. "San Francisco")** | L'input viene processato con `URLEncoder.encode(..., UTF_8)`, garantendo che l'URL rimanga valido e non generi errori HTTP 400. |
| **Città Inesistente** | Se l'API di geocoding restituisce un array `"results":[]` vuoto, il servizio interrompe il flusso e lancia una `IllegalArgumentException` chiara ("Città non trovata"). |
| **Problemi di Rete / Server Down** | La classe intercetta il mancato status code HTTP `200` e solleva una `IOException`, informando l'utente del problema di comunicazione senza crashare il programma. |
| **Parametro `-p` malformato** | Il flag viene intercettato alla fine della stringa e rimosso preventivamente, insieme a eventuali spazi residui (`trim()`), assicurando che alla logica di business arrivi solo il nome pulito della città. |

## 🧪 Testing

Il progetto include la classe `MeteoAppTest` basata su **JUnit 5**. La suite copre i seguenti scenari:
* Integrazione reale con città valide.
* Corretta codifica URL di città contenenti spazi.
* Reiezione di input nulli o composti da spaziature (tramite test parametrizzati `@ValueSource`).
* Validazione delle eccezioni lanciate per città inesistenti.
* Test unitario isolato per la logica interna di estrazione valori dal JSON.

Per eseguire i test, fai click destro sulla classe `MeteoAppTest` e seleziona `Run As > JUnit Test`.
