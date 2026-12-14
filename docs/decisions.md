# Registro delle decisioni

Ogni voce: data, decisione, motivo, conseguenze. Le voci più recenti in fondo.

---

## 2026-12-07 — Nuova struttura dei package

**Decisione:** tutto il codice sta sotto `com.aknoia.crazypiece`, diviso per area funzionale:

| Package | Contenuto |
|---------|-----------|
| `(root)` | solo `CrazyPiece` (entry point) |
| `arena/` | arena boss e raid (costruzione, protezione, riparazione, gestione raid) |
| `client/` | solo codice client: `screens/`, `hud/`, `input/`, `camera/`, `network/` (handler dei pacchetti), `skilltree/` (cache client), `gui/` (helper grafici condivisi) |
| `command/` | `/onepiecemod` e sottocomandi in `command/sub/` |
| `config/` | configurazione Forge |
| `fruit/` | regole sui Frutti del Diavolo tra mod diverse |
| `integration/` | `Mods` (mod id + `isLoaded`), plugin dei mixin, un sotto-package per ogni mod esterna (`mmnm/`, `tpp/`, `minepiece/`, `photon/`, `valkyrienskies/`, ...) |
| `item/` | item della mod |
| `mixin/` | mixin divisi per mod bersaglio: `vanilla/`, `client/`, `tpp/`, `minepiece/`, `playeranimator/`, `valkyrienskies/` |
| `network/` | canale `SimpleChannel` e pacchetti |
| `registry/` | `DeferredRegister` |
| `skilltree/` | modello dati dello skill tree caricato dai datapack |
| `stats/` | statistiche giocatore, haki, capability |
| `util/` | utility generiche |

**Motivo:** prima i mixin stavano tutti in `com.aknoia.firemixin`, la logica arena in `items`, la protezione navi in un package separato (`com.aknoia.shipprotection`), e c'era un package in camelCase (`voidFruitHandler`). Era difficile capire dove mettere le cose nuove.

**Classi rinominate:** `CrazyItems` → `ModItems`, `ModCommandsUtils` → `CommandUtils`, `PlayerNBTDump` → `NbtDumpCommand`, `AbilityReloadListener` → `SkillNodeReloadListener`, `TTPGoldChestTileEntityMixin` + altri 4 → un unico `TPPChestTileEntityMixin`, `TPPLoadRemoveDupeAbitiesMixin` → `TPPLoadRemoveDupeAbilitiesMixin`.

---

## 2026-12-07 — Mixin delle mod opzionali gestiti da un plugin

**Decisione:** `crazypiece.mixins.json` usa `integration/IntegrationMixinPlugin`. Ogni sotto-package di `mixin/` è legato a una mod (`tpp` → `trueprimepiecetwo`, `minepiece` → `minepiece`, `playeranimator` → `playeranimator`, `valkyrienskies` → `valkyrienskies`) e i suoi mixin vengono applicati solo se quella mod è installata. `vanilla/` e `client/` sono sempre applicati. I mixin che toccano classi solo-client sono nella sezione `"client"` del json.

**Motivo:** con `required: true` e nessun plugin, la mancanza di True Prime Piece, MinePiece, PlayerAnimator o Valkyrien Skies faceva crashare il gioco. Due mixin client erano nella lista comune (crash su server dedicato).

**Come usarlo:** un nuovo mixin verso una mod esterna va nel sotto-package di quella mod; se la mod è nuova, aggiungere la riga in `REQUIRED_MOD` del plugin e la costante in `Mods`.

---

## 2026-12-07 — Codice che importa mod esterne isolato e protetto

**Decisione:**
- `integration/Mods` contiene tutti i mod id e `isLoaded()`; nessun'altra classe usa stringhe di mod id o `ModList` direttamente.
- Le classi che importano classi di una mod esterna stanno solo in `integration/<mod>/` e vengono chiamate solo dopo `Mods.isLoaded(...)`.
- Mine Mine no Mi: `MineMineNoMiBridge` è solo reflection (sicuro da caricare senza MMNM); l'accesso diretto all'API delle abilità è in `MmnmAbilities`.
- `ShipProtection` (Valkyrien Skies) viene registrata in `CrazyPiece` solo se VS è presente.
- `PacketUseAbility` non importa più MMNM.

**Motivo:** regola 1-3 del CLAUDE.md ("nessuna mod esterna è garantita presente").

---

## 2026-12-07 — Handler client dei pacchetti separati

**Decisione:** i pacchetti server → client non usano più `Minecraft.getInstance()`; chiamano `client/network/ClientPacketHandlers` (o `ClientSkillCache`) tramite `DistExecutor.unsafeRunWhenOn(Dist.CLIENT, ...)`.

**Motivo:** le classi dei pacchetti vengono caricate anche sul server dedicato; riferimenti a classi client possono causare crash "invalid dist".

---

## 2026-12-08 — Abilità della hotbar equipaggiate negli slot nascosti di MMNM

**Decisione:** quando il giocatore usa dalla hotbar CrazyPiece un'abilità che non ha nella barra di Mine Mine no Mi,
il server la equipaggia in uno degli ultimi 10 slot dell'array di MMNM (70-79) e usa quell'istanza
(`MmnmAbilities.useAbility`). L'overlay legge il cooldown dall'istanza equipaggiata sul client.

**Motivo:** MMNM fa avanzare, salva e sincronizza solo le abilità equipaggiate. Prima veniva creata un'istanza nuova
a ogni uso: il cooldown non esisteva (abilità usabile a ripetizione) e il client non riceveva nulla da mostrare.
L'alternativa (istanze tenute e fatte avanzare da CrazyPiece, con un pacchetto proprio) avrebbe richiesto di
replicare tick, salvataggio e sync, e carica/uso continuo non sarebbero arrivati al client.

**Conseguenze:** nessun pacchetto nuovo e nessun dato salvato da CrazyPiece; il giocatore non deve toccare la barra
MMNM. Limiti in `docs/integrations/mineminenomi.md` (config "Ability Bars" > 8, costante 80 da ricontrollare).

---

## 2026-12-08 — Potenziamenti del giocatore solo da CrazyPiece; ricompense e sync col server

**Decisioni (confermate dall'utente):**
- `StatAttributes` (valori base forzati) e `PassiveBuffLimiter` (rimozione degli effetti lunghi/infiniti da
  qualsiasi fonte) sono **voluti**: MinePiece e le altre mod potenziano il giocatore con effetti e attributi, e
  i potenziamenti devono scalare solo tramite le statistiche CrazyPiece (bug #2 e #3 chiusi come "voluto").
- EXP e taglia per le uccisioni solo per mostri ostili e giocatori (#4).
- Statistiche e skill tree si aggiornano sul client solo dopo la risposta del server, niente aggiornamenti
  ottimistici (#11, #12).

**Motivo:** un unico punto di bilanciamento per la forza del giocatore; il client non deve mostrare valori che
il server può rifiutare.

---

## 2026-12-08 — Slot della hotbar salvati sul server

**Decisione (confermata dall'utente):** i 10 slot della hotbar unificata si salvano nel `PlayerStats` del giocatore
(NBT `AbilityHotbar`), come soli ID con namespace della mod (`mineminenomi:...`). Il client manda ogni modifica
(`PacketSetHotbarSlot`) e riceve gli ID al login (`PacketSyncHotbar`); nome e icona si ricostruiscono sul client
dalle abilità sbloccate. Il server non controlla che l'abilità sia sbloccata quando la salva: lo controlla già
quando viene usata.

**Alternativa scartata:** file locale per mondo/server sul PC (niente pacchetti, ma la hotbar resta legata a quel
computer).

**Motivo:** ogni mondo e server ha la sua hotbar, che segue il giocatore e sopravvive alla morte (copiata da
`PlayerStatsProvider` al clone); il formato con namespace è pronto per le abilità di altre mod.

---

## 2026-12-08 — Fazione unica tra le mod

**Decisione (confermata dall'utente):** Crazy Piece salva una sola fazione (`PlayerStats`, `faction/UnifiedFaction`)
e la scrive in Mine Mine no Mi, HakMinePiece e MinePiece secondo la tabella di `docs/analisi_fazioni.md`. Il cambio
dal nostro pannello è libero ma azzera la lealtà MMNM. I cambi fatti dalle altre mod (menù HakMinePiece, tradimento e
sake cup di MMNM, comandi) vengono adottati e propagati; i reset automatici di MinePiece (respawn, selezione skill)
vengono riscritti. Il Cacciatore di taglie esiste solo in MMNM: per MinePiece è "nessuna fazione".

**Alternative scartate:** Crazy Piece sempre vincente (romperebbe i menù delle altre mod); MMNM come unica fonte
(senza MMNM non ci sarebbe fazione); cambio permesso una volta sola come in MMNM (scelta dell'utente: libero).

**Motivo:** un solo punto di scelta senza togliere funzioni alle altre mod; azzerare la lealtà evita di passare a
un'altra fazione con il rango già al massimo.

---

## 2026-12-07 — Lingue

**Decisione:** codice, nomi e commenti in inglese; documenti `.md` in italiano; tutti i testi visibili al giocatore in `assets/crazypiece/lang/en_us.json` e `it_it.json`.

---

## 2026-12-09 — Void Century nella fazione unica e taglia di Crazy Piece come unica fonte

**Decisione (scelta dall'utente):**
- La fazione unica comprende anche l'organizzazione di Void Century (`voidcentury_organization`) e un quinto valore,
  **Drago Celeste** (`UnifiedFaction.CELESTIAL_DRAGON`): 3 in Void Century e in HakMinePiece (come fa Void Century),
  `mineminenomi:world_government` in MMNM, nessuna fazione per MinePiece. Esiste solo con Void Century installata.
  I cambi fatti con l'Organization Changer di Void Century vengono adottati come quelli delle altre mod.
- I ranghi di Void Century (advancement `voidcentury:rank/*`) restano calcolati da Void Century: Crazy Piece li
  legge e li mostra nel tab Fazione (rango della catena della fazione attuale e il prossimo).
- La taglia di Crazy Piece comanda: ogni secondo viene riscritta in `PlayerBounty` di MinePiece se è diversa,
  annullando le modifiche di MinePiece e Void Century (kill, taglia di ciurma, ritmo di crescita, comandi).

**Alternative scartate:** ranghi calcolati da Crazy Piece (duplicherebbe le regole di Void Century, che dipendono
anche dai suoi raid); sommare alla nostra taglia gli aumenti fatti dalle altre mod.

**Conseguenze:** i ranghi di Void Century basati sulla taglia seguono la taglia di Crazy Piece; le funzioni di Void
Century che congelano o limitano la taglia (Flotta dei Sette, limite 5B) non hanno più effetto. Cambiare fazione dal
nostro pannello non passa dalla logica di Void Century (es. non revoca i titoli di Ammiraglio della flotta o della
Flotta dei Sette). Le abilità di Void Century nella schermata Abilità sono rimandate.

## 2026-12-11 — Lealtà e ranghi di Crazy Piece, indipendenti da MMNM

**Decisione:**
- La lealtà ("fiducia") è di Crazy Piece: decimale in `PlayerStats`, regole in `faction/FactionLoyalty` (uccisioni di
  NPC di MMNM, MinePiece e True Prime Piece, +1 al giorno, 50 % alla morte, tradimento a -5, 0 al cambio di fazione).
- MMNM non cambia più la lealtà: `MmnmLoyaltyBlocker` annulla `LoyaltyEvent.Pre`; la nostra viene scritta in MMNM
  ogni secondo, così le sue abilità legate al rango la seguono.
- I ranghi mostrati sono calcolati da Crazy Piece (`faction/FactionRanks`) con i nomi e l'ordine di Void Century:
  Pirati dalla taglia (soglie di Void Century, raid solo mostrati), Marina/Rivoluzionari/Draghi Celesti dalla lealtà
  (soglie nostre, 0–100). Il pacchetto e la lettura degli advancement di Void Century sono stati tolti.
- I mob di True Prime Piece, senza dati di fazione, si classificano con tag di tipo entità di Crazy Piece.
- Ogni punto statistica costa 1 TP (prima il costo cresceva col totale).

**Motivo:** richiesta dell'utente di non dipendere da MMNM; MMNM troncava la lealtà a intero al caricamento e nella
sincronizzazione col client; i ranghi devono funzionare anche senza Void Century.

**Conseguenze:** sostituisce la parte "ranghi di Void Century letti da Void Century" della decisione del 2026-12-09.
I ranghi interni di MMNM e gli advancement di Void Century possono non coincidere con quelli del tab. Le regole di
MMNM su furti, schiavi e colpi ai Draghi Celesti non esistono più.

## 2026-12-11 — Un solo haki: quello di MinePiece, con Void Century e HakMinePiece

**Decisione (confermata dall'utente):** il player allena solo l'haki di MinePiece. Le abilità haki di Mine Mine no Mi si sbloccano così,
senza guardare i doriki:

| Abilità MMNM | Requisito |
|---|---|
| Hardening, Imbuing | Armatura livello 1 |
| Full Body Hardening | Armatura livello 5 |
| Emission, Internal Destruction | Ryuo di Void Century |
| Aura | Osservazione livello 1 |
| Future Sight | Future Sight di Void Century |
| Haoshoku | Haoshoku di MinePiece |
| Infusion | Haoshoku Infusion di Void Century |

L'haki exp di MMNM viene scritta ogni secondo dal livello MinePiece (10 = massimo), perché danni e gradi di MMNM la leggono. Nella
battle mode di Crazy Piece l'haki posseduto conta come attivo. I mob tengono l'haki di MMNM.

**Come:** eventi di MMNM (`UnlockAbilityEvent`, `HakiExpEvent.Pre`) più due mixin: `AbilityCore.canUnlock`, perché gli addon lo chiamano
direttamente, e i controlli "haki attivo" di `HakiHelper`, che non hanno eventi.

**Conseguenze:** l'haki exp MMNM dei mondi esistenti viene sovrascritta; `/hakiexp` di MMNM non ha effetto sui player. Senza Void
Century il livello 10 sostituisce gli haki avanzati; senza MinePiece MMNM resta com'era. Schivate e danni al muro di Void Century
non hanno progresso nel tab, perché le loro chiavi sono offuscate.

---

## 2026-12-11 — Stile di combattimento condiviso e Musician

**Decisione:** la scelta fatta in Mine Mine no Mi (dal nostro pannello o dal suo libro) viene copiata alle altre mod quando arriva il suo
evento `SetPlayerDetailsEvent`. Le corrispondenze stanno in `integration/SharedStyle`.

| Mine Mine no Mi | True Prime Piece | MinePiece / Void Century |
|-----------------|------------------|--------------------------|
| Brawler | Fighter | Fighter |
| Swordsman | Swordsman | Swordsman |
| Sniper | Sniper | Gunman / Sniper |
| Doctor | Medic | (non esiste) |
| Musician (aggiunto da noi) | Musician | (non esiste) |

Musician è un vero `FightingStyle` registrato nel registro di Mine Mine no Mi, come fanno Blitz e Carta Addon con i loro stili: così viene
salvato e sincronizzato da MMNM e il personaggio non resta "incompleto". Si registra solo con True Prime Piece installata.

**Conseguenze:** la procedura di MinePiece che imposta lo stile azzera personaggio, frutto ed effetti, quindi si usa solo se il player non ha
un frutto MinePiece né un personaggio diverso dai tre generici; altrimenti resta tutto com'è e il player riceve un messaggio. I
personaggi già creati ricevono al login solo la classe di True Prime Piece, se non ne hanno una. Gli oggetti iniziali di True Prime Piece
si ricevono solo con la prima classe. La copia va in un solo verso: cambiare stile dentro MinePiece o True Prime Piece non cambia gli altri.

---

## 2026-12-11 — Un frutto per mondo anche per True Prime Piece e Mine Mine no Mi

**Decisione:** Void Century limita solo i frutti del sistema MinePiece. Per True Prime Piece, che non ha un limite suo, `fruit/TppFruitLimit`
registra in `FruitLimitData` (dati del mondo) chi ha mangiato ogni frutto. Finché il proprietario lo ha, gli altri non possono mangiarne
una copia e le nuove copie che compaiono nel mondo senza essere lanciate da un giocatore vengono annullate. Il frutto torna libero
quando il proprietario lo perde, cosa che si controlla ogni 5 secondi e all'uscita dal gioco. Per Mine Mine no Mi si usa la sua opzione
"One Fruit per World": `MmnmOneFruitDefault` la porta da NONE a SIMPLE la prima volta che un mondo si apre con la nostra mod.

**Conseguenze:** le copie già esistenti (nei bauli o messe come blocco) restano, ma non si possono mangiare. Riprendere una copia
messa come blocco la fa sparire. I proprietari non perdono il frutto se restano offline a lungo, a differenza di Void Century.
Il valore di Mine Mine no Mi si imposta una volta sola: se poi viene rimesso su NONE, resta NONE.

## Schermate e scala GUI (2026-12-12)
 scala GUI 3-4 le schermate non avevano spazio. Invece di ridisegnare ogni layout, `GuiScaleFit` abbassa la scala GUI mentre la schermata è aperta (in `init()`) e la ripristina in `removed()`. Ogni schermata dichiara la sua misura minima.

---

## 2026-12-12 — Scelte nelle correzioni della revisione

- **HakMinePiece conta come MinePiece** nell'esclusività dei frutti: è un suo addon e usa i due slot frutto di
  MinePiece, quindi un frutto HMP non blocca uno MinePiece e viceversa.
- **Lock-on:** oltre agli animali propri e alle entità invisibili, sono esclusi i villager. Gli altri animali
  passivi restano agganciabili (si cacciano).
- **PvP:** uccidere lo stesso giocatore dà exp e taglia una volta ogni 10 minuti per coppia uccisore/vittima, contro
  il farming con un secondo account. La perdita di taglia di chi muore resta sempre.
- **Arena:** a fine raid tutti tornano indietro dopo 10 secondi, senza bisogno della chiave.
- **Tregua dei Marine (revisione #19):** resta solo per gli NPC Marine, non si estende agli altri NPC del Governo
  Mondiale o dei Cacciatori di taglie (scelta di Federico, 2026-12-12). Voce chiusa.

---

## 2026-12-13 — Soldi: un totale nostro, le mod come specchi

- Il saldo vero è `PlayerStats.money`; ogni mod riceve una copia. Le modifiche delle mod si leggono come differenza
  rispetto all'ultima copia scritta (polling), non con mixin sulle loro procedure: copre ogni modo in cui una mod
  aggiunge o toglie soldi (negozi, item, morte, comandi) senza conoscerli uno per uno.
- Se una mod ha un tetto più basso (Mine Mine no Mi: 999.999.999) tiene il valore al tetto; il totale resta giusto.

---

## 2026-12-13 — Isole prese da una mappa scaricata: file regione, non strutture

**Decisione:** le isole prese dalla mappa "One Piece World Project" (prima: Enies Lobby) si spediscono come file
regione `.mca` nel jar e si copiano nel salvataggio prima del caricamento dei mondi (`island/MapIslandInstaller`), in
una dimensione con mare piatto alla stessa quota della mappa. Nuovo package `island/` (isole della mod che non
dipendono da altre mod), separato da `integration/voidcentury/`.

**Motivo:** le isole sono grandi (Enies Lobby 1440 x 690 blocchi): con i `.nbt` di struttura (massimo 48 blocchi per
lato) sarebbero centinaia di pezzi. I file regione tengono tutto (blocchi, bauli, stendardi) e Minecraft converte da
solo i chunk vecchi. Altezza della dimensione 0-256 come la mappa, così la conversione non lascia vuoti sotto y 0.

**Conseguenze:** la copia avviene una volta per salvataggio; per aggiornare un'isola si alza `VERSION` e si
sovrascrivono anche le modifiche dei giocatori. **Licenza:** la mappa è di The_Varian; per pubblicare la mod con
queste isole serve il suo permesso.


## 2026-12-13 — Tregua tra NPC della stessa parte di mod diverse

**Scelta:** la regola vale solo per coppie di NPC con namespace diverso e stessa parte (`FactionTargets.classify`), e
blocca la *ricerca* del bersaglio con un mixin su `TargetingConditions.test`, oltre agli eventi Forge.

**Motivo:** annullare solo `setTarget` lasciava `NearestAttackableTargetGoal` bloccato sull'alleato più vicino, senza
mai arrivare al nemico dietro. Il mixin vanilla copre MinePiece, MMNM e TPP insieme senza mixin per mod. Le coppie
della stessa mod restano alle regole della mod (es. ciurme diverse di MinePiece). I personaggi con nome di TPP non
entrano nel tag dei pirati perché il tag decide anche la lealtà.

## 2026-12-14 — Tecniche MinePiece bloccate dalla taglia: secondo elenco senza il limite di costo

**Decisione:** per mostrare le tecniche che MinePiece nasconde per la taglia, l'elenco viene costruito due volte con
la stessa procedura di MinePiece; nella seconda un mixin su `ChangeTechniqueTestProcedure` fa vedere costo 0. La
differenza tra i due elenchi sono le tecniche bloccate solo dalla taglia.

**Motivo:** MinePiece non ha un elenco delle tecniche; copiare le sue tabelle violerebbe la regola di non copiare
codice e si romperebbe a ogni aggiornamento. Ignorando solo il costo, restano valide tutte le altre condizioni
(personaggio, arma, advancement).

**Conseguenze:** la taglia richiesta è calcolata dal costo base con la tabella dei gradi (`BOUNTY_GRADES`); se
MinePiece cambia i gradi va aggiornata. Il pannello mostra bloccate solo le tecniche MinePiece, non quelle di TPP.

## 2026-12-14 — Ciurme MinePiece: il team dei membri ricordato da noi, non corretto in Void Century

**Decisione:** CrazyPiece ricorda il team di ogni membro di ciurma (entità con OWNER_UUID) quando viene scartato e lo
rimette quando un'entità con lo stesso UUID rientra nel mondo (`integration/minepiece/CrewTeamKeeper`, SavedData
`crazypiece_crew_teams`). Nessun mixin su Void Century e nessun riparo periodico dei membri senza team.

**Motivo:** lo storage della ciurma di Void Century 6.52 (`o/uxps`) non salva né ripristina il team, e il discard
vanilla toglie l'entità dal team. Agganciarsi agli eventi Forge di uscita e ingresso evita di dipendere dai nomi
offuscati, che cambiano tra 6.5-fix e 6.52. L'`EntityLeaveLevelEvent` parte da `onTrackingEnd`, prima di
`onDestroyed` → `Scoreboard.entityRemoved` (`PersistentEntitySectionManager.Callback.onRemove`), quindi il team è
ancora leggibile. L'utente ha scelto di non aggiungere il riparo periodico.

**Conseguenze:** vale per qualsiasi discard di un membro, non solo per lo storage; le voci di entità scartate e mai
tornate restano nel file. I membri persi prima di questa modifica vanno rimessi a mano nel team.