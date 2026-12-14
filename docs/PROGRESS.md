# Stato di avanzamento

## 2026-12-14 — Raid di MinePiece solo a mano

- Caso: i raid di MinePiece devono partire solo con la Raid Flag. Prima la regola `minepieceAutoRaidStart` era solo
  messa a false all'avvio del server (`MinePieceWorldDefaults`): un `/gamerule` la riattivava.
- Nel jar (ver15) l'unico avvio automatico è in `PlayerTickEventProcedure`, dietro quella regola; gli altri ingressi
  sono la Raid Flag (`RaidFlagItem` → `RaidFlagRightclickedProcedure`) e il comando operatore di MinePiece.
- Fatto: `mixin/minepiece/NoAutoRaidMixin` fa leggere sempre false alla regola in quella procedura (niente raid né
  messaggi di conto alla rovescia). Build ok. Da provare in gioco.

## 2026-12-14 — Membri della ciurma MinePiece persi dopo lo storage di Void Century

- Caso: un membro messo nello storage della ciurma (pulsante di Void Century nella GUI membri di MinePiece) e poi
  richiamato non era più nella ciurma, anche senza nessun altro cambiamento.
- Causa: lo store fa il discard dell'entità e vanilla, in modo sincrono (`Scoreboard.entityRemoved` da
  `ServerLevel.EntityCallbacks.onDestroyed`), toglie il suo UUID dal team dello scoreboard; il team non sta nell'NBT
  dell'entità. Void Century 6.52 (classe `o/uxps`) al recall ricarica l'entità con lo stesso UUID e OWNER_UUID ma non
  la rimette nel team. La 6.5-fix (`o/yitf`) salvava il nome del team e lo ripristinava; nella 6.52 quel codice
  manca. Per MinePiece un membro senza il team del capitano non è della ciurma.
- Nuova classe `integration/minepiece/CrewTeamKeeper` (registrata solo con MinePiece; solo API vanilla/Forge):
  all'`EntityLeaveLevelEvent` di un'entità non player scartata (`DISCARDED`) con OWNER_UUID e un team, salva
  UUID → nome del team in una SavedData del mondo (`crazypiece_crew_teams`); all'`EntityJoinLevelEvent` (priorità
  LOWEST) toglie la voce e, se l'entità ha ancora OWNER_UUID, non ha un team e il team esiste, ce la rimette.
- Senza riparo periodico (scelta dell'utente): i membri già persi in questi giorni vanno riaggiunti a mano
  (`/team join <team> <uuid del membro>`).
- Build `--offline` riuscita.
- Da provare in gioco: store e recall di un membro (con pirata e con un Marine con ciurma), anche con un riavvio del
  server tra store e recall.

## 2026-12-14 — Tecniche MinePiece bloccate dalla taglia visibili nel pannello

- Caso: chi mangia il Soru Soru (MinePiece) vedeva solo Overhead Attack e Sweep. MinePiece nasconde ogni tecnica che
  costa più del limite del grado di taglia (advancement `minepiece:grade_*_m`: senza grado 200, 30M 250, 100M 300,
  300M 400, 400M 500, 500M 600, 1500M 1000, 3000M qualsiasi). Soru Soru: Thunder Bolt, Heavenly Fire, Fulgora (250,
  30M), Marma-Raid (300, 100M), Ikoku Sovereignty (500, 400M).
- Nuovo mixin `minepiece/ChangeTechniqueTestProcedureMixin`: mentre `MinePieceAbilities.listTechniques` fa un secondo
  passaggio, il costo vale 0. Le tecniche trovate solo lì arrivano al client con la taglia richiesta
  (`MinePieceTechnique.requiredBountyMillions`, nel pacchetto `PacketSyncTechniques`).
- `AbilityHotbarScreen` mostra queste tecniche in grigio con "BLOCCATA" e il requisito nell'ispettore; non si possono
  mettere negli slot. L'uso resta deciso da MinePiece. Le abilità bloccate di TPP restano nascoste come prima.
- Build `--offline` riuscita. Controllato col bytecode che i gradi intermedi funzionano davvero (il `!` del
  decompilato era un errore di JADX).
- Da provare in gioco: player con Soru Soru senza taglia (5 tecniche grigie), poi con 30M e 100M.

## 2026-12-13 — Sabaody e Thriller Bark: un solo esemplare per personaggio

- Causa dei doppioni: il limite contava solo i mob nei chunk caricati, e i personaggi ammessi arrivavano anche dagli
  spawn naturali delle mod (MinePiece e TPP aggiungono i loro mob a tutti i biomi) e da più mod (Kizaru, Perona,
  Hatchan, Luffy, Zoro esistono sia in MinePiece sia in TPP).
- Nuova classe `island/MapIslandCharacters` (SavedData della dimensione): per ogni personaggio l'UUID del suo unico
  mob e l'ultima posizione. Un nuovo esemplare (spawn dell'isola, naturale, uovo, comando, da qualsiasi mod) viene
  annullato finché quello registrato esiste, anche in chunk non caricati; se al caricamento dei chunk ne compare un
  secondo già salvato, viene tolto. Il personaggio si libera quando il mob muore, viene rimosso o cambia dimensione.
- Personaggi (`MapIsland.characterOf`): Thriller Bark Moria, Perona, Oars, Ryuma, Kumacy, Brook, Kuma; Sabaody Drago
  Celeste, Charlos, Kizaru, Sentomaru, Kuma, Rayleigh, Hatchan, Luffy, Zoro, Law, Killer, Apoo, Drake, Urouge.
  Restano senza limite i mob comuni (pirati, Marine, Pacifista, zombie).

## 2026-12-13 — Arcipelago Sabaody dalla mappa "One Piece World Project"

- Nuova dimensione `crazypiece:sabaody`: chunk 1398..1474 x 41..111 della mappa (blocchi 22368..23599 x 656..1791,
  con l'isoletta di Exocet a ovest), spostati di -1436/-76 chunk. 16 file regione in `crazypiece_islands/sabaody/`
  (~24 MB su disco). 1158 chunk erano già nel formato 1.20 (il mondo è stato aperto in 1.20): l'estrazione li
  adatta all'altezza 0-256 (tiene le sezioni 0-15, toglie heightmap e blending, luce da ricalcolare). Svuotati 2
  command block.
- Item `sabaody_pass` (ricetta: diamanti, oro, palla di slime al centro), arrivo a X 90 Y 59 Z 24 accanto al
  teletrasporto della mappa.
- Mob ammessi: pirati e Marine generici delle tre mod, Draghi Celesti (MMNM) e Saint Charlos, Pacifista, Kizaru,
  Sentomaru, Kuma, Rayleigh (vecchio), Hatchan, Supernove presenti (Luffy e Zoro Grand Line, Law Grand Line, Killer,
  Apoo, Drake, Urouge). Eustass Kid, Hawkins, Bonney, Bege, Duval, Camie e Shakky non esistono nelle mod.
- Spawn: pirati e Marine vicino al giocatore, fino a 2 Draghi Celesti e 2 Pacifista, un esemplare per personaggio
  (MinePiece). Terreno cercato sotto y 100 (le chiome delle mangrovie arrivano a y 200).

## 2026-12-13 — Thriller Bark dalla mappa "One Piece World Project"

- Nuova dimensione `crazypiece:thriller_bark` (stesso tipo e mare di Enies Lobby): chunk 1037..1105 x 68..127 della mappa
  (blocchi 16592..17695 x 1088..2047, isola-nave con la muraglia ottagonale), spostati di -1070/-97 chunk. 8 file
  regione in `crazypiece_islands/thriller_bark/` (~18 MB su disco). Svuotato il command block del teletrasporto.
- Item `thriller_bark_pass` (ricetta: diamanti, oro, osso al centro), arrivo a X -4 Y 87 Z -8, accanto al teletrasporto
  della mappa davanti alla villa.
- Spawn (`MapIsland.onlyMobs`): nella dimensione entrano solo pirati generici (MMNM `pirate_*`, MinePiece `pirate` e
  `corps_pirates`, TPP `pirate*`), zombie vanilla e i personaggi di Thriller Bark presenti nelle mod (MinePiece
  `gecko_moria`, `perona`, `oars`, `ryuma`, `kumacy`, `brook`, `kuma`; TPP `perona`). Absalom, Hogback e Cindry non
  esistono in nessuna mod. Ogni altro mob nuovo viene annullato (salvo quelli con padrone e quelli di Crazy Piece).
- `MapIslandSpawns` mantiene vicino al giocatore pirati e zombie e un esemplare per personaggio (Moria, Perona TPP,
  Oars, Ryuma, Kumacy, Brook) sull'isola. Gli spawn cercano il terreno sotto `spawnMaxY` (190): il tetto di nebbia
  (lana e vetro) è a y 198-200.

## 2026-12-13 — Marine e Pirati di mod diverse non si attaccano più

- Nuova classe `faction/NpcFactionTruce`: due NPC della stessa parte (Marina, Pirati, Rivoluzionari) di mod diverse
  non si prendono come bersaglio e non si fanno danno (anche proiettili e aree). Stessa mod: invariato; Marina contro
  Pirati: invariato. Dettagli e cause per mod in `FAZIONI.md` §15.
- Nuovo mixin `mixin/vanilla/TargetingConditionsMixin` (registrato in `crazypiece.mixins.json`): esclude gli alleati
  dalla ricerca del bersaglio, così gli NPC passano al nemico vero invece di restare fermi sull'alleato più vicino.
- Mob che avevano già un alleato come bersaglio (salvataggi vecchi) lo lasciano entro un secondo.
- Tag `crazypiece:pirates`: aggiunti i pirati generici di TPP e `voidcentury:fishman_pirate`.
- Build offline riuscita (jar 18:14). Da provare in gioco: Marine di MinePiece accanto a Marine di MMNM (non si
  attaccano), Pirati delle due mod idem, Marine contro Pirati di mod diverse (combattono ancora).
## 2026-12-13 — Enies Lobby dalla mappa "One Piece World Project"

- Nuova dimensione `crazypiece:enies_lobby` (tipo `crazypiece:map_island`, y 0-256, mare piatto con acqua fino a y 50
  come nella mappa). L'isola viene dalla mappa di The_Varian (`One Piece World Project MAP npcs`): chunk 952..1041 x
  264..306 (blocchi 15232..16671 x 4224..4911: buco della cascata, città, Tribunale, Torre della Giustizia, ponte e
  Porte della Giustizia), spostati di -982/-285 chunk, quindi il centro del buco è su 0,0.
- I chunk restano nel formato della mappa (1.15/1.16): 6 file regione in `src/main/resources/crazypiece_islands/enies_lobby/`
  (~16 MB su disco, ~3 MB nel jar). `island/MapIslandInstaller` li copia nella cartella della dimensione del salvataggio
  a `ServerAboutToStartEvent` (prima che i mondi si carichino), una volta per salvataggio (file `crazypiece_island.txt`);
  Minecraft li aggiorna al primo caricamento. Nell'estrazione: tolti 33 item a terra, svuotato l'unico command block
  (teletrasportava alla lobby della mappa), azzerate le strutture.
- Nuovo item `enies_lobby_pass` (ricetta: diamanti, oro, sbarre di ferro al centro), arrivo fisso a X -367 Y 56 Z 0
  (cancello d'ingresso, dove arrivava il teletrasporto della mappa). Non serve nessun'altra mod.
- Abitanti: `island/MapIslandSpawns`, ogni 200 tick vicino ai giocatori sull'isola: fino a 12 `minepiece:marine` e un
  CP9 per tipo (Lucci, Kaku, Jabra, Kalifa, Blueno di MinePiece) sull'isola della Torre della Giustizia. Senza MinePiece
  non compare nessuno.
- Build offline riuscita (jar 17:57). Da provare in gioco: aggiornamento dei chunk vecchi, luce, arrivo, spawn.
- Script di estrazione (Python, fuori dal progetto) nei file del progetto Claude, cartella `enies-lobby/tools/`: per
  altre isole si riusa cambiando l'intervallo di chunk.

## 2026-12-13 — Pesci e Sea King cavalcabili con la sella

- Nuova classe `util/FishRiding` (solo server, eventi Forge): sella con tasto destro su pesci vanilla (`AbstractFish`,
  `WaterAnimal`: merluzzi, salmoni, pesci palla e tropicali, calamari, delfini), fighting fish / squali / balene di
  MMNM, MinePiece e TPP (Laboon compreso), Sea King di Void Century (`sea_king_*`); altri tipi col tag
  `crazypiece:rideable_fish`. Mano vuota: si sale; Shift + mano vuota: si riprende la sella; la sella cade alla morte.
- Guida: W/S, telecamera per direzione e profondità; IA e bersaglio della creatura sospesi mentre è cavalcata, la
  creatura non colpisce il suo cavaliere, il cavaliere respira sott'acqua.
- Da verificare in gioco: fluidità del movimento (posizione calcolata sul server), altezza del cavaliere sulle
  creature grandi, sella non visibile sul modello.
## 2026-12-12 — Questline per archi e quest FTB Quests (fase 1, senza codice)

- `docs/questline.md`: 19 archi nell'ordine del manga, tutti sbloccati, taglia anche come ricompensa delle quest.
- Quest FTB Quests generate per tutti gli archi + eventi Film (261 quest) da `tools/questgen/`, uscita in
  `eclipse_workplace/ftbquests_crazypiece/`. Stato, scelte e cose da provare: `docs/questline_progress.md`.
- Nessuna modifica al codice della mod. Da provare in gioco, a partire dagli archi 1–2.
- Sera: "uccidi una versione qualsiasi" per i personaggi presenti in più mod: nuova classe
  `quest/QuestKillAdvancements` + tag e advancement generati in `data/crazypiece/` (37 personaggi). Build offline
  riuscita (jar 18:38), da provare in gioco. Shop di federico reso ripetibile con consumo degli smeraldi. Dettagli in
  `docs/questline_progress.md`.
- Cartella finale delle quest: `eclipse_workplace/ftbquests/` (capitoli scelti dalla config originale, che ora è
  `ftbquests_old/`). Su richiesta di federico tolte alcune quest e unite quelle dei sottoposti dei boss (243 quest).
- Nuovo item `skypiea_pass` (`item/SkypieaPassItem`): porta nella dimensione `voidcentury:skypiea` di Void Century
  e riporta indietro. Ricompensa della quest "La iena di Mock Town" o ricetta (piuma, 4 oro, 4 diamanti). Da provare
  in gioco.

## 2026-12-13 — Abitanti di Void Century nelle dimensioni delle isole

- `integration/voidcentury/VoidCenturyIslandSpawns`: ogni 200 tick, per ogni giocatore dentro l'area dell'isola in
  `crazypiece:dressrosa|whole_cake|elbaph` (con `doMobSpawning`), chiama per reflection i metodi privati della classe
  di spawn di Void Century (6.5-fix `hzk`, 6.52 `xenq`) con l'area dell'isola, nello stesso ordine e con gli stessi
  argomenti del suo `onServerTick`: Dressrosa `tzpx`/`eocf` + `exr`/`xkdi(level, area)`; Whole Cake spawner
  generico (villager dell'isola, max 100, 10 per giro) + `exr`/`xkdi(level, area)`; Elbaph `bxi`/`awd` (giganti
  sull'albero, y 330-380) + `pxvu`/`ric`. Nomi verificati con javap sulla 6.52. Area: `VoidCenturyIslands.area`.
- `dimension_type/island.json` portato ad altezza 672 (come l'overworld di Void Century): con 384 l'albero di Elbaph
  veniva tagliato a y 319.
- Pass per Elbaph: arrivo fisso a X 148 Y 333 Z 25 (scelto da federico), con `DimensionPassItem.fixedArrival()`;
  Dressrosa e Whole Cake cercano ancora il terreno vicino a 0,0.
- I villager delle isole restano del tipo generico (Void Century sceglie il tipo Dressrosa/Whole Cake solo
  nell'overworld). Build riuscita, da provare in gioco.

## 2026-12-13 — Menù razza di Void Century bloccato

- `client/screens/VoidCenturyRaceScreenBlocker`: annulla l'apertura della schermata "Choose your race" di Void
  Century (riconosciuta dalla chiave del titolo `voidcentury.race.title`, uguale in ogni build). La razza si sceglie
  solo nella selezione personaggio di Crazy Piece. Se manca Mine Mine no Mi la schermata resta. Build riuscita, da
  provare in gioco.
- `integration/voidcentury/VoidCenturyRaceItemRemover`: toglie l'item della razza che Void Century dà al primo
  accesso. L'id dell'item è cifrato nel jar, quindi si riconosce dal login: prima e dopo l'handler di Void Century
  (priorità HIGHEST/LOWEST) confronta le chiavi di `PlayerPersisted` e gli item `voidcentury` nell'inventario; se è
  comparsa una chiave con `race_item` (`voidcentury_race_item_given`), toglie gli item Void Century aggiunti. Gli item
  dati prima di questa versione restano negli inventari.
- Spawn nelle dimensioni delle isole (letto, nulla cambiato): nessun mob vanilla; MinePiece (87), TPP (~24) e
  HakMinePiece (7) aggiungono spawn a tutti i biomi (`forge:any`), quindi anche lì; Mine Mine no Mi e Void Century
  usano tag che il bioma `crazypiece:island_sea` non ha. Gli spawn delle isole di Void Century (`hzk.onServerTick`
  nella 6.5-fix) girano solo nell'overworld alla posizione della mappa: nelle nostre dimensioni no.

## 2026-12-13 — Tetto di taglia per capitolo delle quest

- Scelte di federico: tetti = taglie di Luffy a fine arco; il capitolo conta quando batti il boss finale del
  capitolo prima; chi è già sopra il tetto non sale; la taglia oltre il tetto resta da parte (scelta A).
- `stats/BountyCaps` (tabella: cap. 1-3 30M, 4-5 100M, 6-8 300M, 9-11 400M, 12 500M, 13-14 1,5B, 15-18 3B, 19
  nessun tetto). `PlayerStats.addBounty` rispetta il tetto e mette il resto in `PendingBounty`; nuovi NBT
  `BountyChapter` (default 1) e `PendingBounty`. `setBounty` (comando set, morte, sync client) non ha tetto. Tutte
  le fonti passano da `addBounty` (quest, uccisioni, poster TPP); MinePiece, Void Century e TPP vengono
  riscritti dalla taglia di Crazy Piece.
- Comandi `/onepiecemod bounty chapter reach|set <n> [giocatori]`: `reach` lo usano le quest (ricompensa del
  boss finale di ogni arco, in `gen_quests.py`; per Marineford gli Ammiragli), `set` serve agli admin per i
  giocatori che avevano già completato capitoli prima del tetto (partono dal capitolo 1).
- Build riuscita, capitoli cp_01–cp_18 rigenerati. Da provare in gioco.

## 2026-12-13 — Dressrosa, Whole Cake ed Elbaph in dimensioni proprie

- Prima prova (isole nel mondo normale con mixin + config `crazypiece-common.toml`) **tolta** su richiesta di federico.
- Void Century costruisce ogni isola chunk per chunk con una feature (`voidcentury:dressrosa`, `wholecake`, `elbaph`)
  che da sola lavora solo nell'overworld alla posizione della sua mappa. Tre dimensioni nuove `crazypiece:dressrosa`,
  `crazypiece:whole_cake`, `crazypiece:elbaph` (tipo `crazypiece:island`, mare piatto: fondale a y ~30, livello del
  mare 63, bioma `crazypiece:island_sea`). Nel bioma gira `integration/voidcentury/VoidCenturyIslandFeature`
  (registrata in `registry/ModFeatures`), che chiama per reflection il metodo pubblico della feature di Void Century
  `(WorldGenLevel, origine chunk, angolo isola) -> boolean` con l'isola centrata su 0,0 (`VoidCenturyIslands`). Il
  metodo si trova dalla firma (vale per ogni build); la dimensione dell'isola si legge con i nomi della 6.5-fix e
  della 6.52, altrimenti angolo a -256,-256.
- Tre item `dressrosa_pass`, `whole_cake_pass`, `elbaph_pass` (`item/DimensionPassItem`, base comune anche dello
  Skypiea Pass): vanno e tornano come lo Skypiea Pass, arrivo sul primo terreno asciutto vicino a 0,0. Ricette:
  spago / torta / arbusto di quercia al centro, 4 oro, 4 diamanti. Ricompense delle quest Vergo (arco 11), Jack di
  Zou (arco 13), Astri di Saggezza (arco 16).
- Quest `dress`, `wci`, `elbaph` con task Dimensione sulle nuove dimensioni (`cp_11`, `cp_12`, `cp_13`, `cp_16`, `cp_17`).
- Build riuscita. Da provare in gioco. Le dimensioni si creano anche in un mondo già esistente.

## 2026-12-12 — Correzioni della revisione (`docs/REVISIONE_2026-12-12.md`)

Build `gradlew.bat build --offline` riuscita (solo avvisi di deprecazione già presenti). Da provare in gioco.

**Fatto**

- #1, #18 Arena: a fine raid (vinto, o senza nemici) tutti i giocatori nell'arena tornano indietro dopo 10 s, anche
  chi non ha la chiave; nuovo raid bloccato durante il ritorno. Punto di ritorno in `PlayerPersisted` (sopravvive
  alla morte; letto anche dal vecchio posto). Chi rientra nell'arena dopo un riavvio viene riportato fuori. Stato
  azzerato su `ServerStoppedEvent`. `ArenaRepair` aspetta la fine del raid.
- #2 Limite frutti TPP: non cancella più i frutti lasciati da un giocatore morto né quelli usciti da un contenitore
  rotto/esploso.
- #3 Il frutto TPP viene registrato solo se è davvero cambiato dopo averlo mangiato.
- #4 Esclusività frutti: aggiunta HakMinePiece (`DevilFruitNum`), trattata come MinePiece (è il suo addon). Void
  Century 6.52 non ha frutti propri. Id dei frutti verificati nei jar.
- #5 Hotbar e scheda Abilità funzionano anche senza Mine Mine no Mi (MinePiece o TPP bastano).
- #6 Lock-on: esclusi animali propri, cavalcatura/passeggeri, villager e entità invisibili.
- #7 `findLiveNode`: corrispondenza esatta; quella parziale solo se unica.
- #8 Skill tree: i nodi legati a MMNM mostrano lo stato di MMNM; i nodi senza nodo MMNM hanno il pulsante
  disattivato ("Non disponibile per il tuo personaggio").
- #9 Poster taglia TPP: il valore "prima" viene letto solo lato server.
- #10 Red Line solo nell'Overworld (biome source con biomi `#is_overworld`).
- #11 Vita piena al respawn dopo la morte.
- #12 FakePlayer esclusi da ricompense e lealtà.
- #13 PvP: lo stesso giocatore dà ricompensa allo stesso uccisore una volta ogni 10 minuti (scelta di design,
  facile da togliere: `KillRewardHandler.PVP_REPEAT_COOLDOWN_TICKS`).
- #14 `stats set/add` limitati a 200; `level set` azzera l'exp se il livello cambia.
- #15 `stats get`/`points get` su un altro giocatore richiedono permesso 2; da console senza bersaglio c'è un errore.
- #16 `TPPAbilityProvider`: `Locale.ROOT`, testi nei file di lingua, `CapabilityNbt.read`, nessuna abilità senza TPP.
- #17 (parte) `TppStatsSync` con riflessione in cache e sync al client quando la taglia cambia; mappa di
  `ObservationExpLimitMixin` ripulita; `LAST_LIST` svuotata al logout.
- #20 Avviso nel log se il pacchetto dei nodi supera 512 KiB.
- #21 Opzioni CLIENT di Void Century saltate sul server dedicato.
- #22 (parte) Titolo Black Blade nei file di lingua.
- #23 Oggetti Void Century tolti solo al primo login.

**Non fatto**

- #17: retry di `AbilityRegistry`, `MMNMUtils.readDynamicStats`, riflessione per frame in `MasteryScreen`.
- #19 tregua dei Marine: chiusa, resta solo per i Marine (scelta di design, vedi `decisions.md`).
- #22: spunta delle schede di selezione, scheda Blitz Utility.

## 2026-12-11 — Tecniche MinePiece nel pannello e nella hotbar

### Fatto
- `integration/minepiece/MinePieceAbilities` e `MinePieceAbilityProvider`: lista delle tecniche utilizzabili (letta sul
  server), uso con R, rilascio del tasto, cooldown sulla hotbar. Quattro pacchetti nuovi (vedi `CODEBASE_INDEX.md`).
- Hotbar: le abilità senza icona mostrano due lettere del nome. Build riuscita.
- `PassiveBuffLimiter` blocca anche Speed, Jump Boost, Haste e Night Vision dati dalle altre mod (effetti con particelle nascoste, o
  infiniti). Pozioni e faro restano; restano anche i Jump Boost di livello >= 128, usati per impedire il salto. Da provare
  in gioco. Conseguenza: Gear 2, haki e passivi di razza di True Prime Piece non danno più velocità, salto o haste.
- Selezione della razza: aggiunte Gigante, Skypiean e Buccaneer di Void Century (`VoidCenturyRace`, `VoidCenturyRaceSync`,
  `PacketChooseRace`). In Void Century la razza si applica col suo comando `voidcentury race`; in Mine Mine no Mi il player
  risulta umano. Scegliere una razza MMNM toglie una di queste tre. Tolti i pulsanti Profilo e Selezione da quel pannello.
  Da provare in gioco.
- Versione della mod portata a 1.0.1 (`gradle.properties` e `mods.toml`, dove il numero è scritto a mano).
- Icone delle tre razze di Void Century: `textures/races/race_<id>.png` (fatte dall'utente); senza file restano le iniziali.
- Scheda delle tre razze di Void Century: elenco di bonus e tecniche, scritto nei file di lingua con i valori letti nel codice
  della 6.5-fix (da ricontrollare se Void Century si aggiorna). Da provare in gioco.
- Guardia di MinePiece nella nostra battle mode, per tutti i giocatori: parte accovacciandosi. Chi ha un personaggio o un frutto MinePiece
  ce l'ha sempre (non dipende dalla battle mode, e mancava solo l'icona); agli altri la avvia `MinePieceAbilities.guardWithoutCharacter`
  finché la nostra battle mode è accesa (il client lo dice al server con `PacketBattleMode`). Non parte in creativa, come in MinePiece. `client/hud/GuardIndicator` la disegna a destra del crosshair con le texture
  di MinePiece: scudo, scudo con lampo (guardia perfetta), scudo barrato (guardia perfetta in ricarica). Da provare in gioco.
- Skill tree: cinque tecniche di Blitz non comparivano. `ifrit_jambe` non aveva l'estensione `.json`; `beouf_burst`, `honesty_impact`,
  `galaxy_divide` e `galaxy_impact` avevano in `needed_haki` valori che non esistono, quindi il nodo veniva scartato (errore nel log).
  Nuovo requisito `needed_abilities` (id di abilità MMNM): vale se l'abilità è sbloccata o sbloccabile, come in Blitz. Tolto anche il
  prerequisito vuoto da `ryu_no_kagizume` e `kachiage_haisoku`, che li teneva sempre bloccati. Da provare in gioco.
- Haki unico (2026-12-11, sostituisce le due barre per tipo e il moltiplicatore sull'haki MMNM descritti sotto): conta solo quello di
  MinePiece con Void Century e HakMinePiece. `integration/mmnm/MmnmHakiLink` e i mixin `mixin/mmnm/` sbloccano le abilità haki di
  Mine Mine no Mi dal nostro haki, scrivono la sua haki exp dal livello MinePiece (livello × 10 % del limite) e, nella nostra
  battle mode, fanno contare come attivo l'haki posseduto. Il tab Haki ha una scheda per tipo con la barra exp e, a destra, i dettagli di quella
  scelta: passi successivi con requisiti (`HakiStep`, `HakiRequirement`, `VoidCenturyHaki`) e come si guadagna l'exp. Senza MinePiece resta l'haki di MMNM. Build riuscita, da provare in gioco:
  avvio (due mixin nuovi), sblocco delle abilità, rinascita, tecniche Blitz che chiedono haki attivo.
- Pannelli Stats, Fazione e Info ridisegnati nello stile del tab Haki (2026-12-11): `FlatButton` (pulsanti e tab) e
  `ScrollPanel` (dettagli con scorrimento, usato anche da `HakiScreen`) in `client/gui/`. Stats mostra l'effetto di ogni attributo,
  Fazione l'elenco di tutti i gradi. Build riuscita, grafica da controllare in gioco.
- Evocazione dei boss con la chiave dell'arena (2026-12-12): colonna "Evoca qui" in `RaidSelectScreen`, `PacketSummonBoss`,
  `arena/BossSummoner` (10 s, nel punto in cui era il giocatore). Elenco in `arena/BossSummon`: per ora solo Alvida (MinePiece,
  poi TPP, poi MMNM). Build riuscita, da provare.
- Exp e taglia anche dai mob ostili non `Enemy` (2026-12-12): `KillRewardHandler.isRewardedKill` conta anche i mob di categoria
  MONSTER e quelli di una fazione (pirati e Marine di TPP, come i Kuro Pirates, sono TamableAnimal). Niente ricompensa per i mob
  addomesticati da qualcuno. Build riuscita, da provare.
- Crash del server dedicato in Void Century (2026-12-12): `mixin/voidcentury/VoidCenturyShipLookupMixin` trasforma l'errore della ricerca
  per riflessione dei metodi di Valkyrien Skies (classe con metodi `ClientLevel`) in `NoSuchMethodException`, che Void Century gestisce. Sul server dedicato le due ricerche restituiscono "non trovato" già in HEAD (il solo redirect non bastava).
  Sul server dedicato i controlli delle navi di Void Century restano spenti. Build riuscita, da provare.
- Animazioni delle armi nella nostra battle mode (2026-12-12): `MinePieceAbilities.followHotbarBattleMode` accende la battle mode di
  MinePiece insieme alla nostra per chi ha un personaggio o un frutto MinePiece (attacco con l'arma, combo e animazioni di
  MinePiece, Void Century e HakMinePiece). Build riuscita, da provare.
- I Marine NPC non combattono i giocatori Marines (2026-12-12): `faction/MarineTruce` annulla bersaglio e danni dei Marine NPC
  (`FactionTargets.classify`) verso i giocatori Marines. Tag `crazypiece:marines` riempito con i Marine di TPP e due NPC di Void Century
  (vale anche per la lealtà). Build riuscita, da provare.
- Exp dell'Haki dell'Osservazione dai colpi a distanza (2026-12-12): `mixin/minepiece/ObservationExpLimitMixin` limita il guadagno di
  `WhenEntityTakesDamageProcedure` a un colpo (2 guadagni) per attaccante ogni secondo. Build riuscita, da provare.
- Esplosioni finte dei Marine TPP contro bar stool e sofa (2026-12-12): `mixin/minepiece/BlasterAwayGroundMixin` salta l'effetto
  "scaraventato via" di MinePiece per chi è a terra e non è stato colpito. Causa probabile, da verificare in gioco.
- Oceano circa 60%, terra 40% (2026-12-12): spostamento della continentalità in `overworld/continents.json` da -0,35 a -0,27
  (stima: soglia oceano vanilla -0,19, rumore circa normale). Solo chunk nuovi. Build riuscita, da provare.
- Niente piuma iniziale di HakMinePiece (2026-12-12): `mixin/hakminepiece/HakMinePieceFeatherMixin`; `IntegrationMixinPlugin` salta il
  sottopacchetto `hakminepiece` se la mod manca. Build riuscita, da provare.
- Effetti delle tecniche di Giant, Skypiean e Buccaneer nel pannello razze (2026-12-12): testi `race.<id>.techniques` nei lang,
  ricavati da `SkillGiantProcedure` di MinePiece e dalle tecniche di Void Century. Build riuscita, da provare.
- Raid MinePiece ogni 60 minuti nei mondi nuovi (2026-12-12): `MinePieceWorldDefaults` imposta `minepieceAutoRaidFrequency` a 3600
  alla creazione del mondo. Build riuscita, da provare.
- Niente item iniziali di MinePiece e Void Century (2026-12-12): `mixin/minepiece/StartMinePieceItemsMixin` (Skill Selector, bussola,
  bandiera raid) e `integration/voidcentury/VoidCenturyStartingItems` (toglie gli item voidcentury aggiunti durante il login). Più spazio
  sotto l'icona nei dettagli della selezione (`DETAILS_ICON_GAP`). Build riuscita, da provare.
- Anteprima tecniche di Bludgeon e Twin Barrel (2026-12-12): `CharacterChoicesPage` prende le tecniche dal nostro skill tree dello stile
  quando il character creator di MMNM non ne elenca. Build riuscita, da provare.
- Stile MinePiece/Void Century predefinito Fighter (2026-12-12): `MmnmStyleLink` usa Fighter per Doctor, Musicista e stili degli addon,
  e al login lo imposta a chi ha scelto lo stile ma non ha personaggio né frutto MinePiece. Build riuscita, da provare.
- Schermata Maestrie (2026-12-12): scheda "Maestrie" nel pannello C, `client/screens/MasteryScreen` con i dati letti da
  `integration/tpp/TppMastery` (livello e barra exp: Combattimento base, gli stili spada/gamba imparati o con progressi, il frutto TPP). Build riuscita, da provare.
- Messaggi taglia doppi in chat (2026-12-12): `mixin/minepiece/UpdateBountyProcedureMixin` fa girare `UpdateBountyProcedure` di
  MinePiece solo quando `PlayerBounty` è uguale alla taglia CrazyPiece (niente annunci per le modifiche di VC/MinePiece che annulliamo). Build riuscita, da provare.
- Bounty poster di TPP (2026-12-12): `mixin/tpp/TPPBountyPosterMixin` aggiunge alla taglia CrazyPiece quanto il poster ha dato
  alla taglia di TPP (prima la nostra sync la sovrascriveva). Build riuscita, da provare.
- Schermate con GUI grande (2026-12-12): `client/gui/GuiScaleFit` abbassa la scala GUI mentre una nostra schermata è aperta, finché
  ha lo spazio minimo (Stats/Haki 440x290/270, Skill Tree 800x450, Hotbar 660x380, Raid 240x200), e la rimette alla chiusura. Build riuscita, da provare.
- Contatore Cola nella hotbar abilità (2026-12-12): `AbilityHotbarOverlay` lo disegna sopra l'energia solo per i Cyborg di MMNM
  (`MmnmAbilities.getCola`). Build riuscita, da provare.
- Cielo, nuvole e meteo nell'Overworld (2026-12-12): gli effetti cielo di MinePiece dicevano "già disegnato" anche senza nulla
  di proprio, quindi niente nuvole/pioggia (e cielo/sole se nessuno si era registrato). `mixin/minepiece/MinePieceSkyEffectsMixin` (client)
  restituisce false in quel caso. Build riuscita, da provare.
- Menù iniziale di TPP al login bloccato (2026-12-12): `mixin/tpp/TPPJoinMenuMixin` toglie l'apertura da `OpenmainmenuProcedure`;
  i 5 giri razza iniziali restano, il menù si apre ancora col tasto di TPP. Build riuscita, da provare.
- Blocchi non rompibili senza personaggio MinePiece (2026-12-12): MinePiece parte con `PlayerBattleMode` attivo (annulla il
  click sui blocchi) e lo fa spegnere solo a chi ha un personaggio; `MinePieceAbilities` lo spegne per gli altri. Build riuscita, da provare.
- Crash del server per Gum Pistol di TPP (2026-12-12): `mixin/tpp/TPPGumPistolEffectsMixin` toglie gli effetti uno per uno
  da una copia invece di `removeAllEffects` (ConcurrentModificationException in `VenisonEntity.tick`). Build riuscita, da provare.
- Autotarget in terza persona (2026-12-12): `ThirdPersonTargeting` ignora le entità non colpibili col mirino e quelle in
  `autoTargetExclusions` (config client, id o prefisso con *; di base le entità tecnica di MinePiece). Build riuscita, da provare.
- Oggetti iniziali delle classi di True Prime Piece (2026-12-12): `TppStyle` li dà una volta per classe (registro in
  `crazypiece_tpp_kits` nei dati persistenti del giocatore), anche dopo un reset o al login se la classe c'è già. Oggetti allineati
  alla schermata di TPP dove esistono. Build riuscita, da provare.
- Razza in True Prime Piece (2026-12-12): `integration/tpp/TppRace`, chiamata da `MmnmStyleLink` alla creazione del personaggio e al login
  (solo se TPP non ha ancora una razza). Cyborg diventa Human; Giant, Skypiean e Buccaneer di Void Century hanno la loro. Build riuscita, da provare.
- Fazione iniziale (2026-12-12): `FactionSync` non adotta più il Pirata di partenza (HakMinePiece lo dà a tutti, Void Century lo copia)
  finché la fazione non è scelta nella selezione del personaggio. Build riuscita, da provare con un giocatore nuovo.
- Valori di base per opzioni di altre mod (2026-12-12): `config/OtherModDefaults` scrive una sola volta alcune opzioni di Void Century
  (common e client, una volta per installazione, elenco in `config/crazypiece-applied-defaults.txt`) e di Mine Mine no Mi
  (server, una volta per mondo). Poi le modifiche del giocatore restano. Build riuscita, da provare.
- Un frutto per mondo (2026-12-11): `fruit/TppFruitLimit` (frutti di True Prime Piece, proprietari in `FruitLimitData`) e
  `integration/mmnm/MmnmOneFruitDefault` (porta "One Fruit per World" di Mine Mine no Mi da NONE a SIMPLE una sola volta per mondo).
  Build riuscita, da provare in gioco.
- Selezione personaggio, stili (2026-12-11): sotto gli stili condivisi ci sono le icone dei bonus di classe di True Prime Piece
  (`integration/tpp/TppClassPerks`: texture e chiavi di lingua di TPP, nulla copiato); al passaggio del mouse il testo di TPP. Build riuscita, da provare.
- Skill tree, classi richieste (2026-12-11): `MineMineNoMiBridge.styleClassKey` fa corrispondere gli id di Art of Weather, Axe, Bisento,
  Nitoryu e Okama (`art_of_weather`, `axe_style`, `bisento_style`, `nitoryu_style`, `okama_kenpo`) alle chiavi `needed_class` dei nodi.
  Prima i nodi riservati a queste classi non si potevano sbloccare dal pannello. Build riuscita, da provare in gioco.
- Stile di combattimento condiviso (2026-12-11): scegliendo Brawler, Swordsman, Sniper o Doctor nella creazione del personaggio,
  `MmnmStyleLink` imposta lo stesso stile in True Prime Piece (`TppStyle`) e, per i primi tre, in MinePiece e Void Century
  (`MinePieceStyle`, `VoidCenturyStyle`). Nuovo stile "Musician" di True Prime Piece, registrato in Mine Mine no Mi. Build riuscita,
  da provare in gioco: avvio, scelta di ogni stile, personaggio esistente, `/onepiecemod selection reset` e nuova scelta.
- Quick cast: `quickCast = true` in `crazypiece-client.toml` (spento di base); in battle mode il numero dello slot usa subito
  l'abilità, e tenerlo premuto vale come tenere il tasto "usa tecnica". Build riuscita, da provare in gioco.
- Tab Fazione: rango attuale, prossimo rango e nota sul raid vanno a capo invece di essere tagliati con "...". Da provare in gioco.
- Corretto un crash nel tab Info (2026-12-11): con Void Century installata e un player umano senza una delle sue tre razze,
  `VoidCenturyRaceSync.getShownRace` restituiva `null` dentro `LazyOptional.map`, che in Forge lancia un'eccezione. Regola: la
  funzione passata a `LazyOptional.map` non deve mai restituire `null`.
- Tab Haki: mostra i valori reali di Mine Mine no Mi (grado, exp / limite della config) e MinePiece (livello 0-10, exp verso 3000 per
  l'armatura e 300 per l'osservazione; dopo un livello MinePiece ne tiene una parte, 2000 e 100). Haoshoku: sbloccato o no; in Mine
  Mine no Mi la barra è la somma degli altri due, in MinePiece è un avanzamento senza exp. I valori li manda il server ogni secondo
  mentre il tab è aperto (`PacketRequestHaki` / `PacketSyncHaki`, `MmnmHakiProgress`, `MinePieceHakiProgress`), perché Mine Mine no
  Mi aggiorna il client solo quando si sblocca un'abilità. Build riuscita, da provare in gioco.
- Moltiplicatori dei guadagni, uno per mondo e uguali per tutti (`stats/ProgressionMultipliers`, salvati in
  `data/crazypiece_multipliers.dat`, base 1): `/onepiecemod multiplier get`, `set <haki|bounty|xp|tp> <0..1000>`, `reset` (admin).
  - `xp` e `bounty`: ricompense delle uccisioni, indipendenti tra loro. `tp`: punti per livello, arrotondati all'intero, anche
    con `level add`. Non cambiano `points add`, `bounty add`, la perdita di taglia alla morte e i livelli già presi.
  - `haki`: haki exp di Mine Mine no Mi (`MmnmHakiExpMultiplier`, evento `HakiExpEvent.Pre`) e di MinePiece
    (`GainHakiExpProcedureMixin`). Si somma ai loro moltiplicatori (config e gamerule), moltiplicandoli.
  - L'haki exp di `PlayerStats` non viene aumentata da nessun codice e non si mostra più: resta solo nei dati salvati.
  - Build riuscita, da provare in gioco (soprattutto il mixin: colpire un mob con l'haki di MinePiece).
- Pannelli della battle mode di Void Century nascosti (`client/hud/VoidCenturyHudHider`): combattimento, movimento, guardia,
  abilità, stato. Restano Belly, energia Haki e missioni. Si riattivano con `hideVoidCenturyBattleHud = false` nella config
  client di Crazy Piece. Build riuscita, da provare in gioco.
- Tab Fazione disattivato finché il player non ha una fazione: la prima scelta si fa solo nella selezione (tab Info). Il server
  rifiuta anche il pacchetto (`FactionSync.isFirstChoiceMissing`). Senza Mine Mine no Mi il tab resta attivo, perché la
  selezione non esiste. Da provare in gioco.
- Pannelli: tolti i pulsanti Chiudi (si esce con ESC) e il pulsante Profilo dello Skill Tree con la sua pagina, non più
  raggiungibile (fazione, razza e stile restano nel tab Info). Nel tab Stats compaiono i Doriki di Mine Mine no Mi, accanto
  al livello, solo se la mod è installata. Da provare in gioco.
- Scheda di razze, fazioni e stili: passando il mouse su una tecnica o un bonus si leggono la descrizione e le statistiche
  ufficiali della mod (`MmnmAbilityTooltips`), anche per Oni e Lunarian di Cart's addon. La tabella fissa `ABILITY_STATS`
  resta solo come riserva. Da provare in gioco.
- Tab Fazione: tolta la scritta sulla lealtà per le fazioni che non la usano (la riga non compare più).
- Schermata di selezione delle abilità: tab Tutte / MinePiece / True Prime Piece / Mine Mine no Mi / Passive (tolto
  Attive); il tab di una mod c'è solo se la mod è installata; con finestre strette i tab vanno su più righe.
- Night Vision: resta a chi ha un passivo Mine Mine no Mi che la dà (frutto Neko, uomini pesce sott'acqua, passivi
  `*_night_vision` degli addon), vedi `MmnmAbilities.hasNightVisionPassive`. Da provare in gioco.
- Schermata di selezione delle abilità: le abilità senza icona (tutte quelle MinePiece) mostrano le iniziali nella lista,
  negli slot e nel dettaglio, come nella hotbar (`GuiDraw.initials` / `drawInitials`). Da provare in gioco.
- Contatore dell'energia MinePiece a destra della hotbar, visibile con la nostra modalità battaglia attiva se il player ha un
  personaggio o un frutto MinePiece (da provare in gioco). Il consumo di energia dalla hotbar è confermato dall'utente.
- Modalità battaglia di MinePiece spenta: accesa dalla hotbar finché la tecnica è in corso, poi rispenta. La prima versione
  (accesa solo all'avvio) non funzionava in gioco; questa è da provare.

### Da verificare in gioco
- Lista con personaggio, con frutto e con entrambi; cambio arma e riapertura del pannello.
- Tecniche istantanee, caricate e continue: inizio e fine con R. Z di MinePiece funziona come prima.
- Slot MinePiece dopo il rientro nel mondo, anche con un'arma diversa in mano.

### Prossimi passi
- Icone per le tecniche MinePiece.

## 2026-12-11 — Mosse Combat di True Prime Piece dalla hotbar

### Fatto
- `integration/tpp/TppAbilities`: uso sul server delle 6 mosse Combat (maestria, mossa in corso, cooldown) chiamando
  la procedura TPP dello stile; cooldown scalato da noi per le mosse fuori dagli slot TPP.
- `PacketUseAbility` riceve l'ID completo e lo smista per namespace (`tpp:` a TPP, il resto a MMNM).
- `TPPAbilitysList`: campo `move` (numero usato da TPP) per le mosse Combat. Messaggio di cooldown in en/it.

- Build Gradle eseguita in locale (`gradlew.bat build --offline`): riuscita. Regola di `CLAUDE.md` aggiornata.

- Le mosse funzionano in gioco con R (confermato dall'utente).
- Cooldown TPP disegnato sulla hotbar: `PacketSyncCooldown` (inviato all'uso e ogni 10 tick finché il cooldown è
  attivo) → `client/hud/ClientCooldowns` → `AbilityHotbarOverlay`. Build riuscita.

- Altri stili e frutti: `TppAbilities` e `TPPAbilityProvider` estesi dall'utente (controllo di frutto/stile); campo `move`
  aggiunto a tutte le 119 mosse, verificato sui sorgenti TPP. Build riuscita.

- Chiave del frutto TPP corretta (`devilfruit` minuscolo) in `TPPAbilityProvider`, `FruitExclusivityHandler` e
  `VoidFruitHandler`; "nessun frutto" in TPP vale due virgolette (`\"\"`), non vuoto. Build riuscita.

### Da verificare in gioco
- Frutto TPP: blocca i frutti MMNM/MinePiece; il frutto del vuoto lo toglie e svuota il pannello.
- Senza frutti: si può mangiare il primo frutto di ogni mod; il frutto del vuoto non mostra messaggi.
- Conto alla rovescia sulle icone TPP: dopo l'uso con R e con Z, dopo il rientro nel mondo, azzerato dopo la morte.
- La stessa mossa usata con Z (slot TPP) condivide il cooldown con la hotbar.
- Le abilità MMNM funzionano come prima.

### Prossimi passi
- Provare in gioco i singoli frutti e stili; icone delle mosse non Combat.

## 2026-12-11 — Hotbar abilità: icone e ID

### Fatto
- Bug #38: percorso delle icone True Prime Piece corretto in `TPPAbilityProvider`.
- Bug #39: ID delle abilità MMNM senza il doppio prefisso (`MMNMAbilityProvider`, `AbilityBarInput`,
  `AbilityHotbarOverlay`): uso con R, cooldown e salvataggio degli slot.

### Da verificare in Eclipse / in gioco
- Compilazione (non eseguita qui).
- Icone True Prime Piece nella schermata e nella hotbar.
- Abilità MMNM: si attiva con R, mostra il cooldown, resta nello slot dopo essere usciti e rientrati.
- Attivazione delle abilità True Prime Piece con R: vedi la sezione sopra.

## 2026-12-11 — Lealtà e ranghi propri, costo statistiche

### Fatto
- Lealtà di Crazy Piece (`faction/FactionLoyalty`): campo `loyalty` decimale in `PlayerStats` (NBT `Loyalty`), in
  `PacketSyncStats`. Regole: +0,5 per NPC pirata ucciso (Marina, Cacciatore, Drago Celeste), -0,5 per NPC Marina;
  Rivoluzionari +0,5 per NPC Marina, -0,5 per NPC rivoluzionario; +1 al giorno (livello ≥ 20 o lealtà ≤ 15); 50 %
  alla morte; -5 → tradimento e Pirata; 0 a ogni cambio di fazione. Corregge la lealtà troncata da MMNM.
- `faction/FactionTargets`: NPC classificati da tag `crazypiece:pirates|marines|revolutionaries` (per True Prime
  Piece, oggi vuoti), tag MinePiece, fazione MMNM.
- MMNM: `MmnmLoyaltyBlocker` annulla tutte le sue variazioni di lealtà; la nostra viene scritta in MMNM ogni secondo;
  import una tantum dalla lealtà MMNM per i salvataggi vecchi.
- `faction/FactionRanks`: ranghi calcolati da Crazy Piece con i nomi di Void Century (Pirati dalla taglia, gli altri
  dalla lealtà). Tab Fazione riscritto: lealtà, rango, prossimo rango con requisito, nota raid per Yonko/Re dei Pirati.
- Eliminati `VoidCenturyRanks`, `PacketSyncVoidCenturyRank`, `ClientVoidCenturyRank`.
- Comando `/onepiecemod loyalty add|set <quantità> [giocatori]` (admin) e righe di aiuto.
- Ogni punto statistica costa sempre 1 TP (`PlayerStatsConfigs.STAT_POINT_COST`); il reset rimborsa 1 TP per punto.
- `docs/FAZIONI.md` sezioni 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14 aggiornate.

### Da verificare in Eclipse / in gioco
- Compilazione (non eseguita qui).
- Riempire i tag di entità con gli id dei mob di True Prime Piece.
- Prove elencate in `FAZIONI.md`, sezione 10.
- Bilanciamento: con 1 TP per punto i giocatori di alto livello hanno molti più punti spendibili.

## 2026-12-11 — Documentazione delle fazioni

### Fatto
- Nuovo `docs/FAZIONI.md`: funzionamento completo della fazione unica (tabella di verità, dove sta il dato in ogni
  mod, sincronizzazione sul server, ranghi Void Century, tab Fazione, pacchetti, casi tipici, limiti, prove da fare).
- Aggiunte a `docs/FAZIONI.md`: regole della lealtà di MMNM (verificate nei sorgenti decompilati 0.11.6) e requisiti
  di tutti i ranghi MMNM e Void Century (Void Century: dalle descrizioni degli advancement, codice cifrato).
- Da verificare: abilità Command di MMNM (nel decompilato il controllo di rango è sempre vero); lealtà mostrata senza
  decimali perché MMNM la rilegge come intero.
- Nessuna modifica al codice.

## 2026-12-09 — Void Century: fazione, ranghi, taglia

### Fatto
- Fazione `CELESTIAL_DRAGON` (Drago Celeste) in `faction/UnifiedFaction`, visibile solo con Void Century; MMNM
  `world_government`, HakMinePiece 3, MinePiece nessuna fazione.
- `integration/voidcentury/VoidCenturyFactionSync`: organizzazione di Void Century (NBT). `FactionSync` la scrive a ogni
  cambio, adotta i cambi fatti da Void Century e al login la usa se non c'è altra fazione.
- `integration/voidcentury/VoidCenturyRanks` + `PacketSyncVoidCenturyRank` + `client/network/ClientVoidCenturyRank`:
  rango Void Century attuale e prossimo nel tab Fazione (ogni 2 s, inviato solo se cambia). Pulsanti fazione su
  tre righe più strette quando c'è il Drago Celeste; righe lunghe tagliate con "...".
- `MinePieceStatsSync.enforce`: la taglia di Crazy Piece viene riscritta in `PlayerBounty` ogni secondo se diversa
  (handle reflection cercati una volta sola).
- Testi nuovi in `en_us`/`it_it`.

### Da verificare in Eclipse / in gioco
- Compilazione (non eseguita qui). Void Century non è in `build.gradle`: va aggiunta a mano per provarla.
- Con Void Century: `/data get entity @s ForgeData.PlayerPersisted` contiene `voidcentury_organization`; cambio
  dall'Organization Changer → il tab Fazione segue entro un secondo; cambio dal tab → Void Century segue.
- Rango mostrato e "Prossimo" corretti per Pirata/Marina/Rivoluzionario/Drago Celeste; nessuna riga per Cacciatore.
- Taglia: kill o `/minepiece bounty add` → entro un secondo torna quella di Crazy Piece; taglie sopra 5B.
- Pannello Fazione con GUI scale alta: testo che non esce dalla finestra.

### Rimandato
- Abilità di Void Century nella schermata Abilità (la ruota di Void Century le elenca scorrendo
  `KeyChangeTechniqueOnKeyPressedProcedure` di MinePiece: vedi `docs/integrations/voidcentury.md`).

## 2026-12-09 — Analisi di Void Century

### Fatto
- Analizzati i sorgenti decompilati `../decompiled/voidcentury_src/` (versione 6.5-fix, codice offuscato e stringhe
  cifrate: non decifrate). Risultato in `docs/integrations/voidcentury.md`: dipendenze, mixin e rischi di crash,
  worldgen (tipo di mondo OnePiece, override di `dimension_type` overworld, Red Line), sistemi, tasti, dati giocatore.
- Nessuna modifica al codice.

### Aperto
- I sorgenti sono della 6.5-fix, il jar in `libs/` è la 5.1: decidere quale versione usare prima di riattivarla.
- Conflitti da risolvere se si riattiva: tasto Alt sinistro, fascia Red Line di `RedLineBlockerMixin`, taglia
  MinePiece riscritta durante i raid, fazione Void Century fuori da `faction/UnifiedFaction`.

## 2026-12-08 — Fazione unica, fase 2 (pannello)

### Fatto
- Tab "Fazione" nel menù C (`StatsScreen`, tra Stats e Haki): fazione attuale, quattro pulsanti di cambio con
  conferma (avvisa che la lealtà MMNM torna a 0), lealtà con barra, rango e prossimo rango MMNM, taglia, ciurma
  MinePiece (squadra della scoreboard).
- La barra dei tab è più larga della finestra (fino a 310 px, si stringe sugli schermi stretti) per farci stare sei tab.
- `PacketSyncStats` porta anche la fazione; `FactionSync` lo manda quando la fazione cambia.
- `MineMineNoMiBridge.getFactionStatus`: lealtà e rango letti dai dati MMNM già sincronizzati sul client.
- Pulsanti disattivati per le fazioni che nessuna mod installata usa (Cacciatore di taglie: serve MMNM).

### Da verificare in Eclipse / in gioco
- Compilazione; aspetto della barra con sei tab (anche con GUI scale alta) e del pannello.
- Cambio fazione dal pannello: messaggio in chat, pannello aggiornato, lealtà MMNM a 0, rango corretto.
- Senza MMNM: riga "Lealtà e ranghi richiedono Mine Mine no Mi", Cacciatore di taglie disattivato.

### Aperto
- Ciurma di MMNM (Jolly Roger) non mostrata: i dati stanno solo sul server (`FactionsWorldData`).
- Nessun collegamento ai menù ciurma delle mod (ordini NPC di MinePiece, pannello Ciurma di MMNM).

## 2026-12-08 — Fazione unica, fase 1 (server)

Analisi di partenza: `docs/analisi_fazioni.md`. Void Century è esclusa (disattivata in `build.gradle`).

### Fatto
- Nuovo package `faction/`: `UnifiedFaction` (Pirata, Marina, Rivoluzionario, Cacciatore di taglie, NONE) con la
  tabella di verità verso MMNM, HakMinePiece e MinePiece; `FactionSync` (sincronizzazione lato server).
- Fazione salvata in `PlayerStats` (NBT `Faction`, copiata alla morte).
- Adapter: `integration/minepiece/MinePieceFactionSync` (tag `Pirate`/`Marine`/`Revolutionary` in `ForgeData`),
  `integration/hakminepiece/HakMinePieceFactionSync` (`organization`), `MineMineNoMiBridge.getFactionId/setFaction`
  (cambiare fazione MMNM azzera la lealtà). Chiavi e tipi NBT controllati in un salvataggio di prova.
- Cambi fatti dalle altre mod adottati e propagati (controllo ogni secondo); i reset di MinePiece (respawn,
  selezione skill) vengono riscritti. Al login, chi non ha una fazione salvata prende quella di MMNM.
- Pacchetto `PacketSetFaction` (client → server) con messaggio di conferma; nomi delle fazioni in en/it.

### Da verificare in Eclipse / in gioco
- Compilazione.
- Login di un giocatore che aveva già scelto la fazione in MMNM: in `/data get entity @s ForgeData` compaiono i tag
  giusti e `organization` di HakMinePiece corrisponde.
- Respawn da Marina: entro un secondo `Marine` torna `true` (MinePiece lo azzera).
- Cambio con l'oggetto di HakMinePiece: la fazione MMNM segue (e la lealtà si azzera).
- Tradimento MMNM (lealtà ≤ -5 → Pirata): HakMinePiece e MinePiece seguono.
- Il cambio dal pannello si prova con la fase 2.

### Limiti noti
- Dopo la scrittura di `organization` le schermate di HakMinePiece possono mostrare il valore vecchio fino al
  relog (non risincronizziamo il loro client: classe non verificabile qui).
- Un giocatore senza fazione (NONE) che sceglie Pirata con HakMinePiece non viene rilevato se `organization` era già
  0 (valore predefinito di HakMinePiece).
- Cambiare fazione MMNM da qui non rilancia i controlli di sblocco abilità di MMNM.

### Prossimi passi
- Fase 2 fatta (sezione sopra).

## 2026-12-08 — Bug minori (#17, #19, #27, #29, #33)

### Fatto
- #17: la pagina Progressioni ha le tab di categoria come la selezione personaggio.
- #19: senza Mine Mine no Mi le tab Skill Tree e Abilità sono disattivate; nelle schermate i numeri seguono la lingua
  del gioco (`client/gui/ClientNumberFormat`).
- #27: nuovo `util/CapabilityNbt` (legge/scrive solo le capability del giocatore). Corretto anche il controllo frutto
  TPP, che poteva leggere il `devilFruit` di MMNM.
- #33: i warning di reflection MMNM compaiono una volta sola.
- #29: solo analizzato (struttura 47×12×47), valori invariati.

### Da verificare in Eclipse / in gioco
- Compilazione.
- Nel log all'avvio non deve comparire "CapabilityProvider.serializeCaps/deserializeCaps not found".
- Selezione personaggio → Progressioni → tornare a Fazione/Razza/Stile con le tab; layout della pagina Progressioni.
- Taglia e doriki: "1.000.000" in italiano, "1,000,000" in inglese.
- Frutti: blocco del secondo frutto tra MMNM, MinePiece, TPP; frutto del vuoto.

### Aperto
- #19: comandi ancora in `Locale.ITALY`.
- #29: decidere se allineare volume di riparazione e confini alla struttura.
- #8: Haki del Re non collegato.

### Prossimi passi
- Tutti i bug di `BUGS.md` sono corretti, voluti o in attesa di una decisione (#8, #19 comandi, #29).
- Compilare e provare in Eclipse tutto il lavoro del 2026-12-08.

## 2026-12-08 — Bug #21: aggancio in terza persona

### Fatto
- Ricerca del bersaglio e reindirizzamento dell'attacco usano la stessa misura di distanza
  (`ThirdPersonTargeting.isInRange`, dagli occhi al centro del bersaglio): un bersaglio agganciato è sempre colpibile.
- Bersaglio e matrici della camera si azzerano uscendo dal mondo.

### Da verificare in Eclipse / in gioco
- Compilazione.
- Terza persona: agganciare un mob a ~5 blocchi e colpirlo (anche mob alti o piccoli); cambiare mondo e controllare
  che il mirino non resti spostato.

### Prossimi passi
- Blocco 3 finito. Bug minori: vedi sopra.

## 2026-12-08 — Bug #8: cache Haki

### Fatto
- `HakiHelper` ha una cache per giocatore invece di una sola voce condivisa (niente più dati di un giocatore usati per
  un altro, né scambi tra client e server integrato).
- Verificato che `logic_armament_haki2` è una chiave di HakMinePiece (salvataggio di prova).

### Da verificare in Eclipse / in gioco
- Compilazione.
- Skill tree: i requisiti Haki (chip verdi/rossi) corretti, anche con due giocatori sul server.

### Aperto
- Haki del Re (Conqueror), e Observation per HakMinePiece, non sono collegati a nessuna mod: serve sapere da quale
  chiave/attributo leggerli.

### Prossimi passi
- Blocco 3: #21 fatto (vedi sopra).

## 2026-12-08 — Bug #30: scia Photon del Venom (True Prime Piece)

### Fatto
- La scia `photon:demontrail` del frutto Venom trasformato si crea sul client invece che sul server
  (`PatchedPlayerTickLogic`); `PhotonDemonTrailHelper` è ora solo client.

### Da verificare in Eclipse / in gioco
- Compilazione.
- Con Photon installato, Venom trasformato: la scia si vede ogni 5 tick, sia in singolo sia su server dedicato
  (sul dedicato non deve crashare).
- Un altro giocatore probabilmente non la vede, se TPP manda le variabili solo al proprietario: dimmi se serve.

### Prossimi passi
- Blocco 3: #8 fatto (vedi sopra); poi #21.

## 2026-12-08 — Bug #26: frutto del vuoto

### Fatto
- `VoidFruitHandler` non ricarica più tutto il giocatore (`player.load`): riscrive solo le variabili di True Prime Piece
  e HakMinePiece che ha cambiato, tramite `CapabilityProvider.deserializeCaps` (reflection).
- `removedf` di Mine Mine no Mi parte solo se il giocatore ha un suo frutto; il messaggio "poteri rimossi" solo se
  qualcosa è stato tolto. Rimosso il gestore inutile del click destro.

### Da verificare in Eclipse / in gioco
- Compilazione.
- Nel log all'avvio non deve comparire "CapabilityProvider.deserializeCaps not found" (il nome del metodo Forge
  non l'ho potuto controllare su questa macchina).
- Mangiare il frutto del vuoto con un frutto TPP, HMP o MMNM: il frutto sparisce e arriva il messaggio; senza
  frutti: nessun messaggio. Controllare che inventario, vita e posizione restino invariati.
- La schermata di TPP/HMP potrebbe aggiornarsi solo dopo la loro prossima sincronizzazione (come prima).

### Prossimi passi
- Blocco 3: #30 fatto (vedi sopra); poi #8, #21.

## 2026-12-08 — Bug #28: raid dell'arena

### Fatto
- Un raid interrotto dal riavvio del server viene annullato (scelta dell'utente: non si salva lo stato del raid).
  I nemici del raid hanno un tag e vengono rimossi quando si caricano senza raid attivo; chi rientra nell'arena
  riceve l'avviso `message.crazypiece.arena.raid_interrupted`.
- La chiave fuori dall'arena cancella il punto di ritorno; senza punto di ritorno porta allo spawn dell'Overworld.
- Se nessun nemico compare, il raid viene annullato (niente più "Raid completato").

### Da verificare in Eclipse / in gioco
- Compilazione.
- Raid normale fino alla fine ("Raid completato").
- Riavvio del server a raid in corso: al rientro niente nemici, avviso in chat, la chiave riporta fuori.
- Raid con un nemico che non può comparire: messaggio di errore e raid annullato.

### Prossimi passi
- Blocco 3: #26 fatto (vedi sopra); poi #30, #8, #21.

## 2026-12-08 — Bug #20: salvataggio della hotbar

### Fatto
- Gli slot della hotbar unificata si salvano sul server con il giocatore (`PlayerStats`, NBT `AbilityHotbar`).
- Nuovi pacchetti `PacketSetHotbarSlot` (client → server) e `PacketSyncHotbar` (server → client, al login).
- Il client ricostruisce gli slot dalle abilità sbloccate; uscendo dal server la hotbar si svuota.

### Da verificare in Eclipse / in gioco
- Compilazione.
- Assegnare abilità, uscire e rientrare nel mondo (e riavviare il gioco): gli slot devono ricomparire entro pochi secondi.
- Morire e rinascere: gli slot restano.
- Due mondi diversi: ognuno ha la sua hotbar.
- Abilità tolta (es. reset del frutto): lo slot resta vuoto, senza errori.

### Prossimi passi
- Blocco 3: #28 fatto (vedi sopra); poi #26, #30, #8, #21.

## 2026-12-08 — Bug blocco 2 (ricompense kill, conferma dal server)

### Fatto
- #4: EXP e taglia solo per l'uccisione di mostri ostili e giocatori (`KillRewardHandler.isRewardedKill`).
- #11: il "+" delle statistiche invia la richiesta e disattiva i pulsanti; i valori cambiano solo quando arriva la sincronizzazione dal server (timeout 2 s).
- #12: lo sblocco nello skill tree invia la richiesta a MMNM e aspetta la conferma (pulsante "Sblocco in corso..."); niente più punti scalati in locale. Nuova chiave di lingua `gui.crazypiece.skill_tree.unlock_button.pending`.

### Da verificare in Eclipse / in gioco
- Compilazione.
- Uccidere una mucca o un villager: nessuna EXP/taglia; uno zombie o un giocatore: sì.
- Statistiche: "+" con e senza punti, anche su server lento (i pulsanti tornano attivi dopo la risposta).
- Skill tree: sblocco riuscito (suono e nodo verde dopo la conferma), sblocco rifiutato dal server (il nodo resta disponibile dopo ~2 s). Nodi del datapack senza nodo MMNM collegato non si possono più sbloccare: controllare che non ce ne siano di voluti.

### Prossimi passi
- Blocco 3: #20 fatto (vedi sopra); poi #28, #26, #30, #8, #21.
- Bug minori aperti: #17, #19, #27, #29, #33.

## 2026-12-08 — Bug blocco 1 (correzioni senza decisioni di design)

### Fatto
- Corretti #5, #6, #7, #9, #10, #13, #14, #15, #16, #18, #23, #24, #25, #31, #32, #34, #35, #37 (dettagli in `BUGS.md`).
- #2 e #3 chiusi come comportamento voluto; decise le regole per #4, #11, #12 (`decisions.md`).

### Da verificare in Eclipse / in gioco
- Compilazione.
- `/onepiecemod stats get`, `stats reset` (rimborso), `stats add vitality 5`, `level add 500` (si ferma a 100), `help`.
- Barra EXP che si riempie; schermata Haki (barra e "MAX" al grado 4).
- Skill tree: si apre sull'albero della propria classe, titoli delle tab, "Tutte (19)".
- Taglia visibile anche in Mine Mine no Mi (#37: prima non arrivava mai, ora la sovrascrive con quella CrazyPiece).

### Prossimi passi
- Blocco 2: fatto (vedi sopra).

## 2026-12-08 — Bug di priorità A

### Fatto
- #1 statistiche applicate due volte: eliminata `stats/StatsEvents`. Effetto in gioco: danno da Forza, riduzione
  da Difesa e schivata ora contano una volta sola (i giocatori faranno e subiranno danni diversi da prima).
- #22 `dumpHaki` / `dumpNBT` ora richiedono permessi da operatore (livello 2).

### Da verificare
- Compilazione in Eclipse; vita massima, danno e schivata dopo login e respawn.
- Un giocatore non operatore non vede più `dumpHaki` / `dumpNBT`.

## 2026-12-08 — Cooldown nella hotbar unificata

### Fatto
- Analizzata la gestione dei cooldown di Mine Mine no Mi (note in `docs/integrations/mineminenomi.md`).
- `MmnmAbilities`: le abilità usate dalla hotbar e non equipaggiate in MMNM vengono equipaggiate dal server negli
  slot riservati 70-79, così hanno un cooldown vero (prima erano usabili a ripetizione). Nuovo `getCooldownTicks`.
- `AbilityHotbarOverlay`: slot scurito e secondi restanti mentre l'abilità è in cooldown.

### Da verificare in Eclipse / in gioco
- Compilazione (non eseguita su questa macchina).
- Abilità **non** presente nella barra MMNM: al primo uso parte, compare il conto alla rovescia, non è riusabile
  prima della fine; il cooldown resta dopo logout/login.
- Abilità a carica e continue usate solo dalla hotbar CrazyPiece (attivazione e disattivazione).
- La barra originale di MMNM continua a funzionare e non mostra le abilità degli slot riservati.

### Prossimi passi
- Mostrare nell'overlay anche carica e durata delle abilità continue.

## 2026-12-07 — Pulizia e riorganizzazione del codice

### Fatto
- Nuova struttura dei package (tutto sotto `com.aknoia.crazypiece`, un package per area e per mod esterna).
- Mod esterne davvero opzionali: plugin dei mixin, mixin client separati, codice con import esterni isolato
  in `integration/<mod>/` e chiamato solo dopo `Mods.isLoaded`.
- Pacchetti server → client senza riferimenti a classi client (`client/network/ClientPacketHandlers`).
- Rimossi codice morto e log di debug (es. ~350 righe commentate in `StatsSyncHandler`, dump di debug in `AbilityInfo`).
- Divisi i file grandi: `SkillTreeScreen` (1.873 righe → coordinatore + 12 classi in `client/screens/skilltree/`),
  `StatsSyncHandler` (→ 5 classi in `stats/` + sync per mod in `integration/`), `KeyBindings` (→ + `AbilityBarInput`).
- Testi visibili spostati nei file di lingua (234 chiavi, `en_us` + `it_it`).
- Indentazione uniformata a 4 spazi, commenti in inglese, Javadoc di classe.
- Documenti: `decisions.md`, `BUGS.md`, `integrations/`, `CODEBASE_INDEX.md` aggiornato.

### Da verificare subito
- **Compilare in Eclipse**: il codice non è stato compilato (niente JDK 17 né jar di Minecraft su questa macchina).
  Dopo un refresh del progetto Gradle in Eclipse, correggere eventuali errori.
- Provare in gioco: menù (tasto C), skill tree, hotbar abilità, comandi, arena, e l'avvio **senza** True Prime Piece
  / MinePiece / Valkyrien Skies per verificare che non crashi.

### Prossimi passi
1. Correggere i bug di `docs/BUGS.md`, partendo da quelli con priorità A (#1 statistiche doppie, #22 permessi dei dump).
2. Localizzare i testi rimasti in `integration/mmnm/MmnmDisplayData` (richiede di restituire chiavi o `Component`).
3. Salvare gli slot della hotbar unificata (bug #20).
4. Hotbar unificata: modello abilità comune con namespace per mod, poi adapter per MinePiece e True Prime Piece
   (vedi `NOTE_ABILITA_MINEPIECE_TPP.md`).

## 2026-12-13 — Saldo unico dei soldi

- Valute trovate: Mine Mine no Mi (`belly`, long nelle entity stats, max 999.999.999), True Prime Piece (`beli`,
  double nelle player variables; gli item Beli si convertono lì), Void Century (`voidcentury_belly`, long in
  `PlayerPersisted`, chiave letta dalla tabella stringhe del jar 6.52). MinePiece e HakMinePiece non hanno valuta.
- `stats/MoneySync`: ogni 10 tick confronta il saldo di ogni mod con quello lasciato l'ultima volta, somma le
  differenze al totale (`PlayerStats.money`, salvato) e riscrive il totale in tutte le mod. Al primo login il totale
  è la somma dei saldi. Adapter: `integration/mmnm/MmnmMoney`, `integration/tpp/TppMoney`,
  `integration/voidcentury/VoidCenturyMoney` (scrive col comando `voidcenturybelly set`, che aggiorna il suo HUD).
- Card "Soldi" nel pannello Stats (sincronizzata con `PacketSyncStats`). Build riuscita, da provare in gioco.
### 2026-12-13: knockback ricevuto dai giocatori dimezzato
- Nuovo `stats/PlayerKnockbackReduction`: su `LivingKnockBackEvent` dimezza la forza del knockback quando il bersaglio è un giocatore. Vale per colpi corpo a corpo, proiettili e per le mod che passano da `LivingEntity.knockback`; le abilità che impostano direttamente la velocità (molte di MMNM, TPP, Void Century) non sono toccate, su richiesta di federico (niente tetto di velocità). Resta anche il dimezzamento del knockback di MinePiece (`KnockbackProcedureMixin`, per tutti i bersagli). Build ok, da provare in gioco.
