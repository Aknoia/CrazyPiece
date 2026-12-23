# CrazyPiece: direttive

Mod di One Piece per Minecraft 1.21.1 (NeoForge). Queste direttive valgono per ogni contenuto e ogni modifica.

## Direttive di federico

1. **La mod segue il manga.** Stesse abilità, stessi funzionamenti, stessi luoghi, stessi nemici e così via.
2. **Ogni frutto è unico.** Le sue abilità sono molto diverse da quelle degli altri, così ogni frutto ha il suo stile e il suo playstile.
3. **Per creare i frutti si usano tutti gli strumenti a disposizione.** Vale dal prossimo frutto, dopo l'ondata 3 (23 dicembre 2026).
4. **Quando è possibile si apre un solo gioco e si fanno le prove di seguito, senza chiuderlo e riaprirlo.** Si fa diversamente soltanto se rischia di compromettere il risultato della prova.

## Come applicarle

Questa parte è un'interpretazione di Claude: federico può cambiarla.

### Fedeltà al manga

- La fonte è il manga. Anime, film e videogiochi non bastano per aggiungere un'abilità, un luogo o un nemico.
- Prima di creare un contenuto, controlla come funziona nel manga e annota il capitolo. Se non riesci a verificarlo, dillo e non inventare.
- Rispetta anche limiti e debolezze, non solo i poteri: per esempio chi mangia un frutto non può nuotare.
- Se Minecraft obbliga a cambiare qualcosa, scegli la versione più vicina al manga e segnala la differenza.

### Unicità dei frutti

- Prima di scrivere il codice di un frutto, descrivi in una frase come si gioca e confrontalo con i frutti già presenti.
- Due frutti non devono avere la stessa mossa con colori o danni diversi. Devono cambiare il modo di muoversi, attaccare, difendersi o controllare il campo.
- Se nel manga due frutti si somigliano, non inventare poteri: parti dalle differenze che il manga già mostra.
- Il codice comune, come il sistema `Fx`, si può condividere. Le meccaniche di gioco che definiscono un frutto no.

### Strumenti per i frutti

- All'inizio di ogni frutto o ondata guarda quali strumenti ha la sessione e usa quelli che servono: ricerca sul web e browser per le fonti,
  sottoagenti per le parti indipendenti, skill, immagini per confrontare le proposte.
- Usa anche quelli del progetto: `nuovoFrutto`, `runAuthorFx`, le prove con `-Pparte`, `runCheckFruits` per più frutti in un solo gioco e `runCheckLoad`. Un lavoro ripetuto diventa uno script.
- La tabella in `docs/guide/GUIDA_FRUTTI.md` dice quale strumento usare in ogni passo. Alla consegna scrivi quali hai usato e quali no.
- Restano i limiti già dati: istanze di Minecraft e memoria, solo le prove necessarie, e il permesso prima di scaricare o cancellare.

### Prove in un solo gioco

- Più frutti da provare: `gradlew runCheckFruits "-Pfrutti=gasu,moku"`. Ogni frutto ha la sua copia del mondo, quindi non trova ciò che ha lasciato un altro.
- Il gioco si apre a parte quando la prova dipende da questo:
  - `runCheckLoad`, perché ciò che resta in memoria dalle altre prove può cambiare i tempi;
  - `runCheckClaims`, `runCheckGui` e `runCheckLan`, che chiudono il gioco o il mondo da sé, o vogliono un secondo giocatore;
  - la riapertura vera prima di consegnare un jar, perché rientrare nel mondo non svuota la memoria del gioco.
- Se una prova fallisce in fila, si rifà da sola prima di dare la colpa al frutto. Se è verde da sola, si cerca che cosa è rimasto dalla prova precedente.
- Se il gioco si ferma a metà, si rilanciano solo i frutti che mancano.

## Altri documenti

- `docs/README.md`: stato della mod, comandi per provarla ed elenco dei frutti con le loro schede.
- `docs/ROADMAP.md`: parti da costruire, in ordine, e decisioni di federico, comprese le differenze volute dal manga.
- `docs/progetti/EFFETTI.md`: progetto del sistema di effetti.
- `docs/guide/GUIDA_FRUTTI.md`: come si crea un frutto, dalla ricerca agli effetti e alle prove. Seguila per ogni frutto nuovo.
- `docs/progetti/ONDATA_1.md`: progetto dei cinque frutti dell'ondata 1 (Goro, Hie, Gomu, leopardo, Ope), da seguire in quell'ordine.
- `docs/progetti/ONDATA_2.md`: gli otto frutti dell'ondata 2, chi resiste a che cosa e come si incontrano.
- `docs/progetti/ONDATA_3.md`: gli otto frutti dell'ondata 3, le sostanze che lasciano sul campo e come si incontrano.
- `docs/gui/GUI.md`: stile e pezzi dell'interfaccia. Ogni pannello nuovo segue quello stile.
