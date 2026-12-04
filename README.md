# interfacciaSamsung

App Android nativa Java per trasmettere codici Samsung IR tramite `ConsumerIrManager`.

## Stato e limiti del primo prototipo
- UI Android nativa, stile Frutiger Aero azzurro.
- Rilevamento `hasIrEmitter()` e lettura dei range `getCarrierFrequencies()`.
- Trasmissione tramite `transmit(38000, pattern)`.
- Codici Samsung 32-bit preliminari inseriti dall'utente, non verificati fisicamente sul TV Samsung T32E319E1.
- L'app mostra “IR inviato” se Android accetta la chiamata: questo NON prova che il televisore abbia ricevuto/riconosciuto il comando.

## Build cloud con Codemagic
Il workflow `android-debug` esegue `gradle assembleDebug` e pubblica `app/build/outputs/apk/debug/*.apk` come artifact. Il workflow genera il Gradle Wrapper con Gradle 8.9, quindi esegue `./gradlew assembleDebug`.

1. Estrai lo ZIP sul telefono o su un PC.
2. Crea un repository GitHub privato vuoto.
3. Carica il contenuto della cartella `interfacciaSamsung` nella radice del repository (non caricare la cartella ZIP come singolo file).
4. In Codemagic collega GitHub e autorizza il repository.
5. Seleziona il workflow `android-debug` dal file `codemagic.yaml`.
6. Avvia la build. Al termine apri Artifacts e scarica l'APK debug.
7. Trasferisci l'APK sullo Xiaomi 13T e installalo autorizzando, se richiesto, l'installazione da quella sorgente.
8. Apri l'app e controlla la riga di stato. Punta la parte superiore del telefono verso il ricevitore IR della TV e prova prima POWER, poi volume/canali e gli altri tasti.

## Nota tecnica
`TRANSMIT_IR` è dichiarato nel manifest. Il sistema Android concede/gestisce questo permesso senza una finestra runtime standard. `android.hardware.consumerir` è `required=false`: l'app può installarsi anche su dispositivi senza IR e mostrare un messaggio esplicito.

Il generatore usa frame Samsung 32-bit: header 4500/4500 µs, bit mark 560 µs, spazio 560/1690 µs, 38 kHz, ordine LSB-first per byte. I codici in `MainActivity.java` sono quelli preliminari indicati nel brief e richiedono test sul televisore.

## Se un tasto non funziona
Non modificare subito il protocollo: annota esattamente quali tasti funzionano. I codici potrebbero appartenere a un diverso set Samsung o richiedere un frame di ripetizione specifico. Per conferma del set esatto serve acquisire il telecomando originale con un ricevitore IR/analizzatore oppure una banca codici attendibile per il modello.
