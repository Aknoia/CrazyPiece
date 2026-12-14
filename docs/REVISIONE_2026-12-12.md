# Revisione CrazyPiece 1.0.1 (2026-12-12)

Revisione statica del sorgente (`src/main/java`), senza modifiche al codice e senza build. Cercavo bug e
comportamenti non voluti nella sincronizzazione tra le mod, nella separazione client/server, nelle GUI, negli
eventi e nella config.

**Cosa ho escluso.** I comportamenti segnati come voluti in `docs/BUGS.md` e `docs/decisions.md` non sono
nell'elenco. Alcuni esempi:

- attributi base forzati ogni secondo;
- `PassiveBuffLimiter`;
- reset della lealtà al cambio fazione;
- taglia CrazyPiece che sovrascrive MinePiece;
- exp haki MMNM sovrascritta;
- un frutto per mondo;
- nessun aggiornamento ottimistico sul client;
- hotbar salvata sul server senza controllo degli sblocchi.

Non ripeto nemmeno i bug ancora aperti di `BUGS.md`: #8, #19, #29, #30 e #36.

**Legenda gravità**

- **Alta**: blocca il giocatore o fa perdere progressi.
- **Media**: comportamento sbagliato visibile in gioco.
- **Bassa**: caso limite, prestazioni, convenzioni.

Le voci segnate con *(da verificare)* dipendono da come si comporta una mod esterna: vanno confermate in gioco
o nel jar.

---

## Riepilogo

| # | Gravità | Area | Titolo |
|---|---------|------|--------|
| 1 | Alta | Arena | I compagni senza Arena Key restano chiusi nell'arena |
| 2 | Media | Frutti | `TppFruitLimit` cancella anche copie legittime del frutto |
| 3 | Media | Frutti | Frutto TPP "prenotato" anche se TPP rifiuta di farlo mangiare *(da verificare)* |
| 4 | Media | Frutti | L'esclusività dei frutti ignora HakMinePiece e Void Century |
| 5 | Media | Hotbar | Senza Mine Mine no Mi la hotbar unificata è quasi inutilizzabile |
| 6 | Media | Lock-on | Il lock-on in terza persona aggancia animali propri, villager e mob invisibili |
| 7 | Media | Skill tree | Ricerca del nodo MMNM troppo permissiva: si può sbloccare il nodo sbagliato |
| 8 | Media | Skill tree | Lo stato dei nodi mostrato non è quello di MMNM |
| 9 | Media | Taglia | Poster taglia TPP: campo statico condiviso tra thread client e server *(da verificare)* |
| 10 | Media | Worldgen | Il blocco strutture della Red Line vale in tutte le dimensioni |
| 11 | Bassa | Statistiche | Al respawn si riparte con 20 HP anche con VIT alta |
| 12 | Bassa | Ricompense | I FakePlayer (macchine di altre mod) ricevono ricompense di uccisione |
| 13 | Bassa | Ricompense | Farming di exp/taglia uccidendo un secondo account |
| 14 | Bassa | Comandi | `stats set/add` superano il tetto di 200, `level set` non sistema l'exp |
| 15 | Bassa | Comandi | Lettura dei dati altrui e comandi da console senza bersaglio |
| 16 | Bassa | TPP | `TPPAbilityProvider`: Locale, testo italiano fisso, NBT completo |
| 17 | Bassa | Prestazioni | Lavoro ripetuto in tick, render e mappe statiche che crescono |
| 18 | Bassa | Arena | Punto di ritorno, stato statico e riparazione |
| 19 | Bassa | Fazioni | La tregua dei Marine copre solo i Marine |
| 20 | Bassa | Rete | Pacchetto dei nodi skill tree senza limite di dimensione |
| 21 | Bassa | Config | Avvisi a ogni avvio sul server dedicato |
| 22 | Bassa | GUI | Piccole incoerenze nelle schermate |
| 23 | Bassa | Void Century | Oggetti tolti al login anche se dati da altri |

---

## Alta

### 1. I compagni senza Arena Key restano chiusi nell'arena

**Dove**

- `arena/ArenaManager.java:94`: teletrasporto del gruppo.
- `arena/ArenaProtection.java:108`: rimette dentro chi esce.
- `arena/ArenaManager.java:127-135`: ritorno.

**Cosa succede**

1. `tryStart` porta nell'arena tutto il gruppo.
2. Solo chi usa la chiave ha un modo per uscire: riusare l'Arena Key.
3. `ArenaProtection` rimanda dentro chiunque esca dai limiti.
4. Alla fine del raid (vittoria o reset) nessuno viene riportato indietro.

Un compagno senza chiave resta quindi chiuso nell'arena finché non muore.

**Correzione proposta**

- A fine raid, o al reset, riportare tutti i partecipanti al loro `arena_return`.
- Oppure: dare a chi entra un oggetto temporaneo di uscita, o permettere l'uscita a raid finito.

---

## Media

### 2. `TppFruitLimit` cancella anche copie legittime del frutto

**Dove:** `fruit/TppFruitLimit.java:65` (`onItemSpawn`).

**Cosa succede:** ogni nuovo `ItemEntity` di un frutto TPP già preso, con `getOwner() == null`, viene annullato.
La regola voluta è "un frutto per mondo, la copia piazzata e raccolta sparisce". In pratica però sono senza
owner anche:

- gli oggetti lasciati alla morte (`drop(..., false)`);
- il contenuto di una cassa rotta;
- gli oggetti lanciati da dispenser o tramogge;
- l'eccesso di `/give`.

Quindi anche questi spariscono.

**Correzione proposta:** distinguere l'origine. Per esempio, annullare solo gli spawn che vengono da un blocco
del frutto rotto, o marcare l'ItemStack (tag NBT) quando il frutto viene generato la prima volta e cancellare
solo le copie senza marchio.

### 3. Frutto TPP "prenotato" anche se TPP rifiuta di farlo mangiare *(da verificare)*

**Dove:** `fruit/TppFruitLimit.java:55` (`onUseFinish`).

**Cosa succede:** alla fine dell'uso di qualsiasi frutto TPP viene registrato un claim su quell'itemId con il
nome del frutto che il giocatore ha *in quel momento*. Se TPP rifiuta il nuovo frutto (per esempio perché il
giocatore ne ha già uno), il claim resta comunque. `releaseLost` confronta i nomi, quindi il frutto non mangiato
resta bloccato a quel giocatore finché tiene il vecchio frutto.

**Correzione proposta:** registrare il claim solo se, dopo l'uso, il frutto TPP del giocatore corrisponde
all'oggetto mangiato. Per esempio, confrontare `devilfruit` prima e dopo, oppure controllarlo al tick
successivo.

### 4. L'esclusività dei frutti ignora HakMinePiece e Void Century

**Dove:** `fruit/FruitExclusivityHandler.java:35` (`FRUIT_MODS`) e `:82` (`isFruit`).

**Cosa succede**

- `FRUIT_MODS` contiene solo MMNM, MinePiece e TPP. Un frutto HakMinePiece (o Void Century) si può quindi
  sommare a un frutto delle altre mod.
- `isFruit` riconosce i frutti per sottostringa (`_no_mi`, `devil_fruit`, `nomi`). Può non riconoscere frutti
  veri con nomi diversi e può prendere oggetti non commestibili.
- L'annullamento avviene solo sul server: il client mostra comunque l'animazione di mangiare (minore).

**Correzione proposta**

- Aggiungere `hakminepiece` e `voidcentury` (se hanno frutti propri).
- Riconoscere i frutti dal tag item di ogni mod (MinePiece ha `minepiece:devil_fruit`) o da un elenco
  esplicito, invece che per sottostringa.
- Verificare i nomi reali nei jar.

### 5. Senza Mine Mine no Mi la hotbar unificata è quasi inutilizzabile

**Dove**

- `client/hud/AbilityHotbarOverlay.java:315`: `resolveSavedSlots` gira solo se MMNM è caricata.
- `client/screens/StatsScreen.java:215`: la scheda Abilità è disattivata senza MMNM.

**Cosa succede:** con MinePiece e/o TPP ma senza MMNM:

- gli slot TPP salvati non vengono ripristinati dopo il login (quelli MinePiece sì, grazie al pacchetto delle
  tecniche);
- la schermata `AbilityHotbarScreen`, che gestisce già filtri per MinePiece e TPP, non si può aprire.

Questo va contro la regola "ogni integrazione degrada con eleganza".

**Correzione proposta**

- In `onClientTick` controllare solo `player != null`.
- Nella `StatsScreen` attivare la scheda Abilità se è caricata almeno una tra MMNM, MinePiece e TPP. Lo skill
  tree resta legato a MMNM.

### 6. Il lock-on in terza persona aggancia animali propri, villager e mob invisibili

**Dove**

- `client/camera/ThirdPersonTargeting.java:219`: filtro dei bersagli.
- `mixin/client/MinecraftAttackMixin.java`: il clic sinistro colpisce il bersaglio agganciato.

**Cosa succede:** un bersaglio è valido se è "pickable" e `!player.isAlliedTo(entity)`. `isAlliedTo` guarda solo
le squadre, quindi passano anche:

- i propri lupi e gatti;
- i cavalli;
- i villager e gli animali passivi;
- le entità invisibili, compresi i giocatori invisibili.

Il mixin poi sposta il clic sul bersaglio agganciato: si può colpire il proprio animale o un villager mentre si
mira altrove.

**Correzione proposta:** escludere:

- `TamableAnimal` di cui il giocatore è proprietario;
- `isInvisibleTo(player)`;
- in base a una scelta di design, anche i mob non ostili (`Enemy` o target attuale).

### 7. Ricerca del nodo MMNM troppo permissiva: si può sbloccare il nodo sbagliato

**Dove**

- `integration/mmnm/MineMineNoMiBridge.java:453-460` (`findLiveNode`).
- Chiamato da `client/screens/skilltree/SkillTreeData.syncWithPlayer`, prima per id e poi per nome.

**Cosa succede:** il confronto usa `name.contains(normalizedTarget)` sui nomi normalizzati. Un nodo del datapack
con nome corto o generico (per esempio "Punch") può agganciarsi al primo nodo MMNM che lo contiene ("Jet
Punch"). Il pulsante "Sblocca" chiede allora a MMNM il nodo sbagliato.

**Correzione proposta:**

- Usare solo l'uguaglianza esatta dell'id normalizzato.
- Il confronto per nome deve essere esatto, non un `contains`.
- Se più nodi corrispondono, scrivere un avviso nel log invece di prendere il primo.

### 8. Lo stato dei nodi mostrato non è quello di MMNM

**Dove:** `client/screens/skilltree/SkillTreeData.java:147` (`ensureStartNodeUnlocked`) e `:165`
(`updateAvailability`), chiamati da `SkillTreePage.init()`.

**Cosa succede**

- `syncWithPlayer` imposta UNLOCKED, AVAILABLE o LOCKED leggendo MMNM. Subito dopo:
  - `ensureStartNodeUnlocked` segna come sbloccato **solo in locale** il primo nodo dell'albero principale, se
    nessuno lo è;
  - `updateAvailability` ricalcola AVAILABLE e LOCKED solo dai prerequisiti locali, cancellando il risultato
    di `nodeUnlockable` di MMNM.
- Risultato:
  - nodi figli del nodo "finto sbloccato" appaiono disponibili;
  - nodi che MMNM rifiuta mostrano il pulsante attivo.
- Il server non risponde ai rifiuti, quindi l'utente vede "in attesa" fino al timeout e poi niente.
- I nodi senza nodo MMNM corrispondente (`liveNode == null`) mostrano anch'essi "Sblocca" attivo, ma
  `requestUnlock` non manda nulla.
- `TREES` è statico: lo stato dei nodi senza `liveNode` resta quello del mondo precedente.

**Correzione proposta**

- Per i nodi con `liveNode`, lasciare lo stato di MMNM e non ricalcolarlo.
- Non segnare il nodo iniziale come sbloccato in locale: semmai mostrarlo come "disponibile".
- Disattivare il pulsante (con un tooltip) per i nodi senza `liveNode`.

### 9. Poster taglia TPP: campo statico condiviso tra thread client e server *(da verificare)*

**Dove:** `mixin/tpp/TPPBountyPosterMixin.java` (`crazypiece$bountyBefore`).

**Cosa succede:** il valore "prima" viene salvato in un campo statico all'inizio della procedura e letto alla
fine. Se la procedura del poster gira su entrambi i lati, come spesso nelle procedure MCreator legate al clic
destro, in singleplayer il thread client e quello del server possono scrivere lo stesso campo. La taglia
aggiunta risulta allora 0 o sbagliata.

**Correzione proposta:**

- In HEAD e in RETURN uscire subito se `entity.level().isClientSide()`.
- Oppure usare un `ThreadLocal` o una mappa per UUID.

### 10. Il blocco strutture della Red Line vale in tutte le dimensioni

**Dove:** `mixin/vanilla/RedLineBlockerMixin.java:63-75`.

**Cosa succede:** il controllo guarda solo la X del chunk (-3000…-950), non la dimensione. Nel Nether, nell'End
e nelle dimensioni di altre mod (arena compresa, se usa strutture) non si generano fortezze, bastioni, End city
ecc. in quella fascia.

**Correzione proposta:**

- Applicare il blocco solo alle strutture dell'Overworld, per esempio controllando che la `biomeSource` o il
  `chunkGenerator` siano quelli dell'Overworld.
- Oppure limitarlo alle strutture con un tag di bioma dell'Overworld.

---

## Bassa

### 11. Al respawn si riparte con 20 HP anche con VIT alta

**Dove:** `stats/StatsSyncHandler.java:82` (`onPlayerRespawn`).

**Cosa succede:** il modificatore di vita massima viene riapplicato, ma il giocatore non viene curato: rinasce
con 20 HP su un massimo più alto e deve rigenerarsi.

**Correzione proposta:** dopo aver applicato il modificatore, `player.setHealth(player.getMaxHealth())`, solo al
respawn dopo la morte (non al ritorno dall'End).

### 12. I FakePlayer ricevono ricompense di uccisione

**Dove:** `stats/KillRewardHandler.java:40` e `faction/FactionLoyalty.java:119`.

**Cosa succede:** il controllo è `instanceof ServerPlayer`, e i `FakePlayer` di Forge (macchine di altre mod)
lo superano. Vengono calcolati exp, taglia e lealtà, e partono pacchetti verso un "giocatore" senza
connessione.

**Correzione proposta:** escludere `killer instanceof FakePlayer`.

### 13. Farming di exp e taglia uccidendo un secondo account

**Dove:** calcolo delle ricompense PvP in `KillRewardHandler`.

**Cosa succede:** exp e taglia dipendono dalla vita massima della vittima, senza limiti di ripetizione. Due
account possono uccidersi a vicenda all'infinito. È una nota di design più che un bug.

**Correzione proposta:**

- Fare scendere la ricompensa quando la stessa vittima viene uccisa più volte in poco tempo.
- Oppure non dare nulla se la vittima ha appena rinato.

### 14. `stats set/add` superano il tetto di 200, `level set` non sistema l'exp

**Dove:** `command/sub/StatsCommand.java:45` e `:57`, `command/sub/LevelCommand.java:38`.

**Cosa succede**

- `stats set/add` scrivono il valore senza controllare `PlayerStatsConfigs.MAX_PER_STAT`, che vale 200. La
  barra nella `StatsScreen` va oltre il 100% e il "+" mostra costi strani.
- `level set` cambia il livello ma lascia l'exp corrente, che può essere oltre la soglia del nuovo livello.

**Correzione proposta:**

- Limitare il valore a `MAX_PER_STAT` (o dichiararlo voluto per i comandi admin).
- In `level set` azzerare l'exp.

### 15. Lettura dei dati altrui e comandi da console senza bersaglio

**Dove:** `command/sub/PointsCommand.java:46` e `StatsCommand.java:80` (`get`), e gli altri sottocomandi che
usano il mittente come bersaglio predefinito.

**Cosa succede**

- *(da verificare il livello di permesso del ramo)* `get` permette di leggere i dati di un altro giocatore
  anche senza permessi da operatore.
- I sottocomandi eseguiti dalla console senza bersaglio esplicito non fanno nulla e non danno errore.

**Correzione proposta:**

- Richiedere il permesso 2 quando il bersaglio è un altro giocatore.
- Usare `source.getPlayerOrException()` quando il bersaglio manca, così la console riceve un messaggio chiaro.

### 16. `TPPAbilityProvider`: Locale, testo italiano fisso, NBT completo

**Dove:** `integration/tpp/TPPAbilityProvider.java:34`, `:51`, `:82-83`.

**Cosa succede**

- Alla riga 82-83 `toLowerCase()` è senza `Locale.ROOT`, contro la correzione #34. Su un PC con lingua turca
  "Injection Shot" e "Hoo-In" producono un id diverso: "ı" invece di "i", che poi diventa "_". Client e server
  di lingue diverse non si trovano più sugli id salvati nella hotbar.
- Alla riga 51 il motivo del blocco è una stringa italiana fissa ("Richiede ... maestria"), contro la
  convenzione dei file di lingua.
- Alla riga 34 si usa `player.saveWithoutId` (tutto l'NBT del giocatore) per leggere solo le variabili TPP.
  Costa molto, ed esiste già `CapabilityNbt.read`.

**Correzione proposta:**

- `toLowerCase(Locale.ROOT)`.
- Una chiave `gui.crazypiece.ability_hotbar.tpp.requires_mastery` in `en_us` e `it_it`.
- `CapabilityNbt.read(player, "trueprimepiecetwo:player_variables")`, oppure la capability diretta, visto che
  la classe la usa già.

### 17. Lavoro ripetuto in tick e render, e mappe statiche che crescono

Nessuno di questi punti rompe il gioco, ma vanno contro la regola "niente logica pesante nel render o nel tick
client".

**Logica pesante ripetuta**

- `AbilityRegistry`: il refresh viene ritentato ogni secondo per 30 s. Ogni tentativo fa reflection e
  `createInstance` su ogni abilità MMNM.
- `MMNMUtils.readDynamicStats`: invoca, su istanze temporanee, ogni metodo `(LivingEntity) -> AttributeModifier`.
  Se un metodo ha effetti collaterali (contatori, cache), li produce.
- `MasteryScreen.render`: `TppMastery.read` fa `getField` per riflessione a ogni frame. Meglio leggere una
  volta al tick.
- `TppStatsSync.sync`: `Class.forName` e `getField` a ogni chiamata (ogni secondo). Inoltre non chiama
  `syncPlayerVariables`, quindi il client TPP vede la taglia vecchia finché TPP non sincronizza da solo. Meglio
  mettere i riferimenti in cache come fa `MinePieceStatsSync`.

**Mappe statiche che crescono**

- `mixin/minepiece/ObservationExpLimitMixin`: la mappa `crazypiece$windows` ha una voce per ogni attaccante,
  **anche i mob**, e non viene mai svuotata. Cresce per tutta la sessione del server. Si possono togliere le
  voci più vecchie della finestra (20 tick) o usare una cache con scadenza.
- `MinePieceAbilities.LAST_LIST`: non viene svuotata al logout, quindi resta una voce per ogni giocatore mai
  entrato. Basta toglierla in `onLogout`.

### 18. Arena: punto di ritorno, stato statico e riparazione

**Dove:** `arena/ArenaManager.java:57` (`RETURN_POINT_TAG`), stato statico dei raid, `arena/ArenaRepair.java`.

**Cosa succede**

- `arena_return` è salvato alla radice dei persistent data, non in `PlayerPersisted`. Se il giocatore muore
  nell'arena il dato si perde e il ritorno va allo spawn.
- Lo stato del raid è statico. In singleplayer, se si cambia mondo, lo stato del mondo precedente viene
  azzerato solo dal controllo automatico, non subito.
- `ArenaRepair` toglie subito anche i blocchi temporanei messi dalle abilità (muri di ghiaccio, ecc.) dentro
  il volume da riparare, e può interrompere le abilità durante il combattimento.

**Correzione proposta:**

- Salvare il ritorno in `Player.PERSISTED_NBT_TAG`.
- Azzerare lo stato su `ServerStoppedEvent`.
- Riparare solo dopo la fine del raid, o ignorare i blocchi delle mod di abilità.

### 19. La tregua dei Marine copre solo i Marine

**Dove:** `faction/MarineTruce.java:37`.

**Cosa succede**

- La tregua vale solo per gli NPC classificati MARINE, non per gli altri NPC alleati del Governo Mondiale o
  dei Cacciatori di taglie.
- Il danno senza entità sorgente (esplosioni, effetti) la scavalca.
- `FactionTargets.classify` viene calcolato a ogni attacco. Costa poco, ma è ripetuto.

**Correzione proposta:** decidere se estenderla, e mettere in cache la classificazione per tipo di entità.

### 20. Pacchetto dei nodi skill tree senza limite di dimensione

**Dove:** `network/packets/PacketSyncSkillNodes` e `skilltree/SkillTreeDataEvents.java:36-41`.

**Cosa succede:** tutto il JSON dei nodi viaggia in un solo pacchetto. Con datapack grandi ci si può avvicinare
al limite di un pacchetto server → client (circa 1 MB) e il client viene disconnesso.

**Correzione proposta:**

- Scrivere un avviso nel log quando la dimensione supera una soglia.
- In futuro, dividere il pacchetto in più parti.

### 21. Avvisi a ogni avvio sul server dedicato

**Dove:** `config/OtherModDefaults.java:111`.

**Cosa succede:** sul server dedicato le opzioni CLIENT di Void Century non esistono, quindi a ogni avvio
compare "Option ... not found". È rumore nel log.

**Correzione proposta:** impostare le opzioni CLIENT solo con `FMLEnvironment.dist.isClient()`.

### 22. Piccole incoerenze nelle schermate

- **Spunta sulle schede di selezione.** In `CharacterChoicesPage.renderTabs` la spunta ✓ appare appena si
  sceglie una carta, anche se la selezione non è ancora stata confermata. Si può confondere con "già scelto".
- **Blitz Utility nella pagina Extra.** In `ModExtrasPage` la scheda Blitz Utility è commentata, ma `CLAUDE.md`
  dice "solo scheda nella pagina Extra": va allineato uno dei due. Inoltre i nomi delle Black Blade e
  "· Black Blade" sono stringhe fisse, non nei file di lingua.
- **Tasti numerici nella `AbilityHotbarScreen`.** I tasti 1-0 vengono sempre consumati dalla schermata. Va
  bene, ma non c'è un modo da tastiera per assegnare l'abilità evidenziata: è solo una nota.
- **Tooltip del Cacciatore di taglie.** Nella `StatsScreen`, se la fazione non è disponibile, il tooltip dice
  "Mine Mine no Mi non caricata" anche quando il motivo potrebbe essere un altro. Oggi il motivo è solo quello,
  quindi va controllato solo se cambiano le regole di `isAvailable`.

### 23. Void Century: oggetti tolti al login anche se dati da altri

**Dove:** `integration/voidcentury/VoidCenturyStartingItems.java:35-51`.

**Cosa succede:** al login vengono tolti *tutti* gli oggetti Void Century comparsi durante gli handler di login,
anche quelli dati da un'altra mod, da un datapack o da un nostro handler futuro. Oggi è solo un caso teorico.

**Correzione proposta:** limitarlo agli id della guida e degli oggetti missione, oppure solo al primo login del
giocatore.

---

## Cose controllate che risultano a posto

- La lealtà MMNM sul server è un double, quindi `enforceLoyalty` non manda sincronizzazioni a ripetizione.
- `MmnmAbilities.useAbility` rispecchia i controlli di `CUseAbilityPacket` di MMNM.
- La modalità battaglia viene azzerata al logout sia sul client (`AbilityHotbarOverlay.reset`) sia sul server
  (`MinePieceAbilities.onLogout`).
- Gli ability provider registrati sempre in `AbilityRegistry.init()` non importano classi di MMNM, TPP o
  MinePiece: nessun crash se mancano.
- `IntegrationMixinPlugin` salta correttamente i mixin delle mod assenti. `RedLineBlockerMixin` usa solo la
  costante di `Mods`.
- `KnockbackProcedureMixin` ripristina il valore anche se una chiamata precedente era fallita.
- `UpdateBountyProcedureMixin` e `MinePieceStatsSync` usano la stessa unità (migliaia) e la stessa tolleranza.

## Ordine suggerito

1. Correggere subito la #1, perché blocca i giocatori.
2. Poi la #2 e la #5, perché fanno perdere oggetti o funzioni.
3. Poi le #6, #7 e #8, che sono comportamenti visibili.
4. Per le voci *(da verificare)* (#3, #9) serve prima una prova in gioco.
