# Fazione unica: funzionamento completo

Documento scritto il 2026-12-11 leggendo il codice. Descrive **come funziona oggi** il sistema delle fazioni di
Crazy Piece. Per il confronto tra i sistemi di fazione delle singole mod vedi `analisi_fazioni.md`; per i motivi
delle scelte vedi `decisions.md` (2026-12-08 e 2026-12-09).

> **Stato di verifica.** Il codice non è stato compilato su questa macchina. La parte Mine Mine no Mi / HakMinePiece /
> MinePiece ha chiavi e tipi NBT controllati in un salvataggio di prova (2026-12-08). La parte Void Century **non è mai
> stata provata in gioco**: la mod è disattivata in `build.gradle` e il nome della chiave NBT viene dall'analisi dei
> sorgenti. I punti segnati "dedotto dal codice" descrivono cosa fa il codice, non un comportamento visto in gioco.

## 1. In breve

- Crazy Piece salva **una sola fazione per giocatore** (`UnifiedFaction`, dentro `PlayerStats`).
- Quando la fazione cambia viene **scritta in tutte le mod installate**: Mine Mine no Mi (MMNM), HakMinePiece,
  MinePiece e Void Century.
- Se il giocatore cambia fazione **con gli strumenti di un'altra mod** (tradimento o sake cup di MMNM, selettore di
  HakMinePiece, Organization Changer di Void Century, comandi), Crazy Piece **adotta** quel cambio e lo propaga alle
  altre. Non lo sovrascrive.
- I **reset automatici di MinePiece** (al respawn e alla selezione skill rimette tutti a Pirata) non sono scelte del
  giocatore: i suoi tag vengono riscritti.
- Il giocatore sceglie e vede tutto dal **tab Fazione** del menù `C` (`StatsScreen`).
- Tutta la logica gira **sul server**; il client mostra soltanto.
- Crazy Piece **non aggiunge bonus o regole di combattimento** legati alla fazione: gli effetti in gioco (chi attacca
  chi, ranghi, mercanti, ecc.) restano quelli delle singole mod, che ora leggono tutte la stessa fazione.

## 2. Le fazioni e la tabella di verità

Definite in `faction/UnifiedFaction.java`.

| Fazione | Id (NBT e pacchetti) | Mine Mine no Mi | HakMinePiece `organization` | Void Century `voidcentury_organization` | Tag MinePiece (`Pirate` / `Marine` / `Revolutionary`) |
|---|---|---|---|---|---|
| `PIRATE` | `pirate` | `mineminenomi:pirate` | 0 | 0 | id ciurma / `false` / `false` (vedi sotto) |
| `MARINE` | `marine` | `mineminenomi:marine` | 1 | 1 | `0` / `true` / `false` |
| `REVOLUTIONARY` | `revolutionary` | `mineminenomi:revolutionary_army` | 2 | 2 | `0` / `false` / `true` |
| `BOUNTY_HUNTER` | `bounty_hunter` | `mineminenomi:bounty_hunter` | non scritto | non scritto | `0` / `false` / `false` |
| `CELESTIAL_DRAGON` | `celestial_dragon` | `mineminenomi:world_government` | 3 | 3 | `0` / `false` / `false` |
| `NONE` | `""` | non scritto | non scritto | non scritto | non toccati |

Note:

- **`NONE`** vuol dire "non scelta / non gestita": non viene scritto nulla nelle altre mod.
- **Pirata in MinePiece**: se il giocatore ha già un id ciurma (`Pirate` > 0) viene mantenuto; altrimenti vale la
  regola di MinePiece: `10` se ha un personaggio MinePiece (`PlayerSkill1 != 0`, letto via reflection), `0` se non ce
  l'ha. Se il campo non si riesce a leggere si assume che il personaggio ci sia. L'id `10` è quello condiviso con i
  Cappello di Paglia e gli Heart Pirates, che quindi sono alleati.
- **Cacciatore di taglie**: esiste solo in MMNM. In MinePiece è "nessuna fazione", così i suoi Marine non lo
  attaccano. In HakMinePiece e Void Century **non viene scritto nulla**: lì resta il valore che c'era prima (dedotto
  dal codice: le loro meccaniche che leggono direttamente quel valore continuano a usare quello vecchio).
- **Drago Celeste**: esiste solo con Void Century installata. Il `3` in HakMinePiece è lo stesso valore che ci scrive
  Void Century; in MMNM corrisponde al Governo Mondiale.

### Quando una fazione è selezionabile (`isAvailable`)

| Fazione | Serve |
|---|---|
| Pirata, Marina, Rivoluzionario | almeno una tra MMNM, HakMinePiece, MinePiece, Void Century |
| Cacciatore di taglie | Mine Mine no Mi |
| Drago Celeste | Void Century |
| `NONE` | mai selezionabile |

### Conversioni dalle altre mod (cambi adottati)

- `fromMmnmId`: le fazioni di MMNM che qui non esistono (`civilian`, `bandit`, e `world_government` senza Void
  Century) e l'id vuoto diventano `NONE`.
- `fromHmpOrganization`: 0/1/2 → Pirata/Marina/Rivoluzionario; 3 → Drago Celeste solo con Void Century.
- `fromVcOrganization`: 0/1/2/3; qualsiasi altro valore (es. `-1`) → `NONE`.

## 3. Dove sta il dato

| Mod | Dove | Tipo | Come ci arriviamo | Classe |
|---|---|---|---|---|
| Crazy Piece | capability `PlayerStats`, chiave NBT `Faction` | stringa (id) | diretto | `stats/PlayerStats` |
| Mine Mine no Mi | capability `IEntityStats` (`getFaction` / `setFaction` / `setLoyalty`), registro `WyRegistry.FACTIONS` | `Faction` | reflection | `integration/mmnm/MineMineNoMiBridge` |
| HakMinePiece | `ForgeCaps."hakminepiece:player_variables".organization` | double | NBT (`util/CapabilityNbt`) | `integration/hakminepiece/HakMinePieceFactionSync` |
| Void Century | `ForgeData.PlayerPersisted.voidcentury_organization` | double | NBT | `integration/voidcentury/VoidCenturyFactionSync` |
| MinePiece | `ForgeData`: `Pirate` (double), `Marine`, `Revolutionary` (boolean) | — | NBT + reflection per `PlayerSkill1` | `integration/minepiece/MinePieceFactionSync` |

Nessuno di questi adapter importa classi delle mod esterne: usano solo NBT, reflection e API vanilla, quindi non
crashano se la mod manca. Chi li chiama controlla comunque `Mods.isLoaded(...)`.

La fazione di Crazy Piece **sopravvive alla morte**: `PlayerStatsProvider.onPlayerCloned` copia `PlayerStats`
(fazione compresa) nel nuovo giocatore.

## 4. Sincronizzazione sul server (`faction/FactionSync`)

`FactionSync` è registrato sul bus Forge e lavora solo sui `ServerPlayer`. Per ogni giocatore tiene in memoria una
**fotografia** (`Snapshot`) di ciò che le altre mod contenevano dopo l'ultima scrittura o l'ultimo controllo: fazione
MMNM, `organization` di HakMinePiece, organizzazione di Void Century, tag di MinePiece. Serve a distinguere "l'ha
cambiato un'altra mod" da "l'abbiamo scritto noi". La fotografia si perde al logout e viene rifatta al login.

### 4.1 Cambio dal nostro pannello — `FactionSync.change`

1. Il client manda `PacketSetFaction(id)`.
2. Il server rifiuta se la fazione è `NONE`, non disponibile o già quella attuale.
3. Salva la fazione in `PlayerStats` e porta la lealtà a 0.
4. La scrive nelle mod installate (`applyToMods`, punto 4.5).
5. Manda `PacketSyncStats` al client e un messaggio in chat (`message.crazypiece.faction.changed`).

Il cambio è **libero** (nessun limite di volte), ma **azzera la lealtà** (sezione 13): i ranghi dipendono dalla
lealtà e non devono passare alla nuova fazione. Anche un cambio adottato da un'altra mod (punto 4.4) la azzera.

### 4.2 Login

0. Se il salvataggio non ha ancora la lealtà di Crazy Piece (giocatore di una versione precedente) e c'è MMNM, viene
   importata quella di MMNM, una volta sola.
1. Se il giocatore non ha una fazione salvata (`NONE`) e c'è MMNM, prende quella di MMNM (caso di chi l'aveva scelta
   prima che esistesse questo sistema).
2. Se è ancora `NONE` e c'è Void Century, prende quella di Void Century.
3. La fazione risultante viene scritta nelle altre mod e mandata al client.

L'`organization` di HakMinePiece **non** viene usata al login: il suo valore predefinito è `0` (Pirata), quindi non
si distingue una scelta da un valore mai toccato.

### 4.3 Controllo periodico (una volta al secondo)

A fine tick del giocatore, ogni 20 tick, nell'ordine:

1. **MMNM è cambiata da sola?** (sake cup, `/change_character`, selezione personaggio,
   reset) Se l'id della fazione MMNM è diverso da quello della fotografia, la nuova fazione viene adottata e il
   controllo finisce.
2. **Void Century è cambiata da sola?** (Organization Changer, Drago Celeste deposto) Se il valore è diverso dalla
   fotografia e corrisponde a una fazione nota, viene adottata. Un valore sconosciuto viene solo ricordato, per non
   ricontrollarlo. Si guarda prima di MinePiece/HakMinePiece perché Void Century riscrive anche i loro dati.
3. **I tag di MinePiece sono diversi da quelli attesi?** (solo se MinePiece è installata)
   - Se è cambiata anche l'`organization` di HakMinePiece e corrisponde a una fazione nota → è una scelta fatta col
     selettore di HakMinePiece: viene adottata.
   - Altrimenti è un reset di MinePiece (respawn, selezione skill): i tag vengono **riscritti**.
   - Se la fazione è `NONE` non si riscrive nulla: si aggiorna solo la fotografia.

### 4.4 Adozione — `adopt`

Salva la nuova fazione in `PlayerStats`, la scrive nelle altre mod e, se è davvero cambiata, manda `PacketSyncStats`
al client. Così il tab Fazione segue entro circa un secondo anche i cambi fatti altrove.

Conseguenza (dedotta dal codice): se la fazione MMNM diventa vuota o una di quelle non gestite (`bandit`,
`civilian`), la fazione unica diventa `NONE`. Succede ad esempio con `/onepiecemod selection reset`, che azzera la
selezione MMNM. Le altre mod tengono il valore che avevano; quando il giocatore sceglie di nuovo la fazione in MMNM,
il controllo la adotta e la propaga.

### 4.5 Scrittura nelle mod — `applyToMods`

Per ogni mod installata scrive **solo se il valore è diverso**:

- **MMNM**: `MineMineNoMiBridge.setFaction` imposta la fazione dal registro, porta la lealtà a 0 e sincronizza le
  statistiche MMNM con i client. Non tocca razza, stile e abilità (a differenza del character creator di MMNM).
- **HakMinePiece**: scrive `organization`, se la fazione ha un valore per HakMinePiece.
- **Void Century**: scrive `voidcentury_organization`, se la fazione ha un valore per Void Century.
- **MinePiece**: scrive i tre tag secondo la tabella del punto 2.

Alla fine rifà la fotografia. Se una scrittura fallisce viene registrato un `warn` nel log (MMNM e HakMinePiece).
Con `NONE` non scrive nulla e rifà solo la fotografia.

### 4.6 Schema del flusso

```
 Tab Fazione (client)                      Altre mod (tradimento MMNM, selettore HMP,
        │ PacketSetFaction                  Organization Changer VC, comandi)
        ▼                                             │ cambiano i loro dati
 FactionSync.change ──────────┐                       ▼
                              │         FactionSync.check (ogni secondo)
                              │           confronto con la fotografia
                              │              │ scelta di un'altra mod      │ reset di MinePiece
                              ▼              ▼                             ▼
                        PlayerStats.faction ◄── adopt              riscrive i tag MinePiece
                              │
                              ▼
                        applyToMods → MMNM / HakMinePiece / Void Century / MinePiece
                              │
                              ▼
                        PacketSyncStats → client → tab Fazione aggiornato
```

## 5. Ranghi (`faction/FactionRanks`)

Dal 2026-12-11 i ranghi li calcola **Crazy Piece**, da sola, a partire dalle proprie statistiche (taglia o lealtà):
funzionano anche senza Void Century e senza MMNM. Nomi e ordine sono quelli delle catene di Void Century; i
requisiti sono nella sezione 14.

- Il calcolo è una funzione pura di `PlayerStats` (`FactionRanks.progress`), quindi il client lo fa da sé con la
  copia delle statistiche che riceve da `PacketSyncStats`: nessun pacchetto dedicato.
- Il rango è il più alto la cui soglia è ≤ del valore attuale: se la taglia o la lealtà scendono, scende anche lui.
- I titoli sono nei nostri file di lingua (`gui.crazypiece.rank.<id>`).

Catene (dal più basso al più alto):

| Fazione | Misura | Ranghi |
|---|---|---|
| Pirata | taglia | `worst_generation`, `warlord_of_the_sea`, `yonko`, `pirate_king`, `joyboy`, `davy_jones` |
| Marina | lealtà | `seaman_recruit`, `petty_officer`, `lieutenant`, `captain`, `commander`, `rear_admiral`, `vice_admiral`, `admiral`, `fleet_admiral` |
| Rivoluzionario | lealtà | `officer`, `deputy_commander`, `army_commander`, `chief_of_staff`, `supreme_commander`, `new_regime_mastermind`, `new_regime_king` |
| Drago Celeste | lealtà | `cp9`, `cp0`, `commander_in_chief`, `gods_knights`, `gorosei`, `imu` |
| Cacciatore di taglie, `NONE` | — | nessuna catena: non viene mostrato nessun rango |

Void Century, se installata, continua ad assegnare i propri advancement `voidcentury:rank/<id>` con le sue regole:
Crazy Piece non li legge più e non li modifica.

## 6. Tab Fazione (`client/screens/StatsScreen`)

Si apre con il tasto `C`; il tab "Fazione" sta tra Stats e Haki. Dall'alto verso il basso:

1. **Fazione attuale** (grigia se "Nessuna").
2. **Pulsanti di cambio**, su due colonne: Pirata, Marina, Armata Rivoluzionaria, Cacciatore di taglie e, solo con
   Void Century, Drago Celeste (in quel caso le righe sono più strette).
   - La fazione attuale è in oro, disattivata, con tooltip "È la tua fazione".
   - Le fazioni non disponibili sono disattivate, con tooltip che spiega perché.
3. **Conferma**: cliccando una fazione compaiono la domanda "Passare a …?", i pulsanti Conferma / Annulla e, se la
   fazione attuale ha la lealtà, l'avviso in rosso che la lealtà tornerà a 0.
4. Dopo Conferma parte `PacketSetFaction`; i pulsanti restano bloccati finché il server risponde con
   `PacketSyncStats` (al massimo 40 tick), poi il pannello si ridisegna.
5. **Lealtà di Crazy Piece** (sezione 13): "Lealtà: x / 100" con barra verde per Marina, Rivoluzionari, Cacciatori di
   taglie e Draghi Celesti; niente per i Pirati e senza fazione.
6. **Rango** (sezione 5): rango attuale (o "Ancora nessun rango"), prossimo rango con il requisito (lealtà, oppure
   taglia per i Pirati), per Yonko e Re dei Pirati una riga in più sul raid richiesto da Void Century, oppure "Rango
   massimo raggiunto".
7. **Taglia** (quella di Crazy Piece) e **ciurma di MinePiece** (la squadra della scoreboard vanilla).

Le righe troppo lunghe vengono tagliate con "...". Tutti i testi sono in `en_us.json` / `it_it.json` con chiavi
`gui.crazypiece.faction.*`.

Altri punti dell'interfaccia che mostrano una fazione, ma **quella di MMNM** e non la fazione unica: il tab Info di
`StatsScreen` e le pagine di selezione personaggio dello skill tree (`client/screens/skilltree/`). Scegliere la
fazione dalla selezione personaggio passa dal pacchetto di MMNM; la fazione unica la adotta al controllo successivo
(dedotto dal codice).

## 7. Rete

| Pacchetto | Direzione | Contenuto | Quando |
|---|---|---|---|
| `PacketSetFaction` | client → server | id della fazione (max 64 caratteri) | Conferma nel tab Fazione |
| `PacketSyncStats` | server → client | tutte le statistiche, fazione e lealtà (`double`) comprese | al login, a ogni cambio di fazione (nostro o adottato), a ogni variazione di lealtà e nei normali sync delle statistiche |

Il server non si fida del client: `FactionSync.change` ricontrolla che la fazione esista, sia disponibile e sia
diversa da quella attuale. Gli handler lato client stanno in `client/network/ClientPacketHandlers`.

## 8. Cosa succede nei casi tipici

| Situazione | Risultato |
|---|---|
| Cambio dal tab Fazione | Scritta subito in tutte le mod; lealtà a 0; messaggio in chat |
| Morte e respawn | La fazione resta, la lealtà si dimezza. MinePiece rimette i tag da Pirata: vengono riscritti entro un secondo |
| Selezione skill di MinePiece | Come il respawn: i tag vengono riscritti |
| Tradimento (lealtà di Crazy Piece a -5) | Pirata in tutte le mod, lealtà a 0, messaggio in chat |
| Sake cup di MMNM (ingresso in una ciurma) | Adottato: Pirata |
| Selettore di HakMinePiece | Adottato; in MMNM la fazione segue e la lealtà si azzera |
| Organization Changer di Void Century | Adottato entro un secondo |
| `/change_character faction` di MMNM | Adottato; se la fazione non è gestita (es. `bandit`) la fazione unica diventa `NONE` |
| `/onepiecemod selection reset` | La fazione MMNM si svuota → fazione unica `NONE` finché non viene riscelta |
| Primo login con fazione già scelta in MMNM | Presa da MMNM e scritta nelle altre mod |
| Mod mancante | La sua parte viene saltata; le fazioni che nessuna mod installata usa non sono selezionabili |

## 9. Limiti noti

- **HakMinePiece, client non aggiornato**: dopo la scrittura di `organization` le schermate di HakMinePiece possono
  mostrare il valore vecchio fino al relog (non risincronizziamo il suo client).
- **Da `NONE` a Pirata col selettore di HakMinePiece**: non viene rilevato se `organization` era già `0` (il valore
  predefinito).
- **Sblocchi di MMNM**: cambiare la fazione MMNM da qui non rilancia i controlli di sblocco abilità di MMNM.
- **Void Century, titoli**: il cambio dal nostro pannello scrive solo il valore NBT e non passa dalla logica di Void
  Century, quindi non revoca titoli come Ammiraglio della flotta o Flotta dei Sette.
- **Void Century, versione e chiave**: i sorgenti analizzati sono della 6.5-fix, il jar in `libs/` è la 5.1; il nome
  `PlayerPersisted.voidcentury_organization` va verificato con `/data get entity @s ForgeData.PlayerPersisted`.
- **Cacciatore di taglie**: HakMinePiece e Void Century non hanno un valore, quindi tengono quello precedente.
- **Ciurme**: quella di MMNM (Jolly Roger) non è mostrata perché i dati stanno solo sul server; non ci sono
  collegamenti ai menù ciurma delle mod (ordini NPC di MinePiece, pannello Ciurma di MMNM).
- **Ritardo**: i cambi fatti dalle altre mod vengono visti al controllo successivo, quindi fino a un secondo dopo.
- **Nessun comando** di Crazy Piece per impostare la fazione: si passa dal tab o dagli strumenti delle altre mod.
- **Mob di True Prime Piece**: non hanno dati di fazione; contano per la lealtà solo se il loro id è nei tag
  `crazypiece:pirates` / `marines` / `revolutionaries`, oggi **vuoti** (sezione 13.3).
- **Ranghi di Void Century**: i nostri usano gli stessi nomi ma regole nostre; gli advancement di Void Century
  possono non coincidere con il rango mostrato nel tab.

## 10. Prove da fare in gioco

Raccolte da `PROGRESS.md` (nessuna è stata ancora confermata lì):

- Login di un giocatore con fazione già scelta in MMNM: in `/data get entity @s ForgeData` compaiono i tag giusti e
  `organization` di HakMinePiece corrisponde.
- Respawn da Marina: entro un secondo `Marine` torna `true`.
- Cambio con l'oggetto di HakMinePiece: la fazione MMNM segue e la lealtà si azzera.
- Tradimento (`/onepiecemod loyalty set -4` e poi uccidere un NPC alleato): Pirata in tutte le mod, messaggio in chat.
- Cambio dal tab: messaggio in chat, pannello aggiornato, lealtà a 0 (anche in MMNM), rango corretto.
- Lealtà: Marine che uccide un pirata di MMNM / MinePiece → +0,5 sopra la hotbar; Rivoluzionario che uccide un
  Marine NPC → +0,5; morte → metà; decimali conservati al relog; `/loyalty` di MMNM non cambia nulla.
- Migrazione: un giocatore salvato prima di questa versione parte dalla lealtà che aveva in MMNM.
- Senza MMNM: lealtà e ranghi funzionano lo stesso; Cacciatore di taglie disattivato.
- Pirata: "Prossimo: Peggior Generazione (taglia 100.000.000)"; per Yonko e Re dei Pirati compare la riga sul raid.
- Con Void Century (da aggiungere a mano a `build.gradle`): chiave `voidcentury_organization` presente; cambio
  dall'Organization Changer → il tab segue; cambio dal tab → Void Century segue.
- Tab Fazione con GUI scale alta: il testo non esce dalla finestra.

## 11. File coinvolti

| File (sotto `com/aknoia/crazypiece/`) | Ruolo |
|---|---|
| `faction/UnifiedFaction.java` | enum delle fazioni, tabella di verità, disponibilità, conversioni |
| `faction/FactionSync.java` | sincronizzazione sul server: cambio, login (con import della lealtà MMNM), controllo periodico, adozione |
| `faction/FactionLoyalty.java` | regole della lealtà: uccisioni, guadagno giornaliero, morte, tradimento, scrittura in MMNM |
| `faction/FactionTargets.java` | a quale schieramento appartiene un NPC ucciso (tag, MinePiece, MMNM) |
| `faction/FactionRanks.java` | catene dei ranghi e calcolo di rango attuale e prossimo |
| `integration/mmnm/MineMineNoMiBridge.java` | `getFactionId`, `setFaction`, `getLoyalty`, `enforceLoyalty` |
| `integration/mmnm/MmnmLoyaltyBlocker.java` | annulla ogni variazione di lealtà fatta da MMNM (`LoyaltyEvent.Pre`) |
| `integration/hakminepiece/HakMinePieceFactionSync.java` | lettura/scrittura di `organization` |
| `integration/minepiece/MinePieceFactionSync.java` | lettura/scrittura dei tag (anche degli NPC), regola dell'id ciurma |
| `integration/voidcentury/VoidCenturyFactionSync.java` | lettura/scrittura di `voidcentury_organization` |
| `util/CapabilityNbt.java` | accesso alle capability delle altre mod via NBT |
| `stats/PlayerStats.java` | campi `faction` e `loyalty`, NBT `Faction` e `Loyalty`, copia alla morte |
| `network/packets/PacketSetFaction.java` | richiesta di cambio |
| `network/packets/PacketSyncStats.java` | porta fazione e lealtà al client |
| `command/sub/LoyaltyCommand.java` | `/onepiecemod loyalty add|set` |
| `client/screens/StatsScreen.java` | tab Fazione |
| `data/crazypiece/tags/entity_types/{pirates,marines,revolutionaries}.json` | mob di altre mod da contare per la lealtà |
| `assets/crazypiece/lang/en_us.json`, `it_it.json` | testi `gui.crazypiece.faction.*`, `gui.crazypiece.rank.*`, `message.crazypiece.faction.*`, `message.crazypiece.loyalty.*` |

## 12. Come estenderlo

- **Nuova fazione**: aggiungere il valore in `UnifiedFaction` con i tre riferimenti (path MMNM, valore HakMinePiece,
  valore Void Century), il caso in `isAvailable` e in `MinePieceFactionSync.desired`, la chiave
  `gui.crazypiece.faction.name.<id>` nelle due lingue, la voce in `FACTION_CHOICES` di `StatsScreen`, se ha la lealtà
  il caso in `FactionLoyalty.usesLoyalty` e `killReward`, e se ha ranghi la catena in `FactionRanks.CHAINS` con i
  titoli `gui.crazypiece.rank.<id>`.
- **Nuova mod con una fazione propria**: un adapter in `integration/<mod>/` (solo NBT o reflection, come gli altri),
  un campo in più nella fotografia di `FactionSync`, la scrittura in `applyToMods` e, se la mod permette di cambiare
  fazione da sé, un passo nel controllo periodico. Poi aggiornare la tabella del punto 2.

## 13. Lealtà ("fiducia") — `faction/FactionLoyalty`

Dal 2026-12-11 la lealtà è **di Crazy Piece**: salvata in `PlayerStats` (NBT `Loyalty`, decimale), sincronizzata col
client in `PacketSyncStats`, calcolata con regole nostre. Non dipende più da Mine Mine no Mi. Le regole riprendono
quelle di MMNM (guadagno giornaliero, metà alla morte, tradimento a -5), con le uccisioni estese a True Prime Piece,
MinePiece e ai Rivoluzionari.

### 13.1 Valori

- Decimale, limitato tra **-5** e **100**. I decimali restano anche dopo il relog (con MMNM si perdevano: la
  rileggeva come intero; era il punto 7 delle richieste).
- Il **rango** non è salvato: si calcola dalla lealtà (sezione 14).

### 13.2 Chi la usa

| Fazione | Lealtà | Ranghi da lealtà |
|---|---|---|
| Marina | sì | sì (9) |
| Armata Rivoluzionaria | sì | sì (7) |
| Drago Celeste | sì | sì (6) |
| Cacciatore di taglie | sì | no |
| Pirata | no (ranghi dalla taglia) | — |
| Nessuna | no | — |

### 13.3 Come si guadagna e come si perde

| Azione | Variazione | Chi |
|---|---|---|
| Uccidere un **NPC pirata** | **+0,5** | Marina, Cacciatore di taglie, Drago Celeste |
| Uccidere un **NPC della Marina** | **-0,5** | Marina, Cacciatore di taglie, Drago Celeste |
| Uccidere un **NPC della Marina** | **+0,5** | Rivoluzionari |
| Uccidere un **NPC rivoluzionario** | **-0,5** | Rivoluzionari |
| Passare del tempo | **+1** una volta per giorno di gioco (ogni 24000 tick del tempo del mondo) | chi ha lealtà, se è sotto 100 **e** ha almeno il livello 20 di Crazy Piece **oppure** lealtà ≤ 15 |
| Morire | si tiene il **50 %** | tutti |
| Cambiare fazione (dal tab, dalle altre mod o per tradimento) | torna a **0** | tutti |
| `/onepiecemod loyalty add <quantità> [giocatori]` | quantità indicata (anche negativa) | admin (permesso livello 2) |
| `/onepiecemod loyalty set <-5..100> [giocatori]` | valore indicato | admin (permesso livello 2) |

Chi è "pirata", "Marina" o "rivoluzionario" (`FactionTargets.classify`, in quest'ordine):

1. **Tag di tipo entità** `crazypiece:pirates`, `crazypiece:marines`, `crazypiece:revolutionaries`
   (`data/crazypiece/tags/entity_types/`). Servono per **True Prime Piece**, i cui mob non hanno dati di fazione. Oggi
   sono **vuoti**: vanno riempiti con gli id dei mob (si trovano con `/summon trueprimepiecetwo:` e l'autocompletamento).
   Un datapack può aggiungere altri id senza ricompilare.
2. **MinePiece**: tag nei dati persistenti dell'NPC: `Marine = true` → Marina, `Revolutionary = true` →
   rivoluzionario, `Pirate > 0` → pirata.
3. **Mine Mine no Mi**: fazione dell'NPC (`mineminenomi:pirate`, `marine`, `revolutionary_army`).

Note:

- Le uccisioni di **giocatori** non cambiano la lealtà: contano solo gli NPC.
- Le regole di MMNM sul furto dalle casse, sugli schiavi liberati e sul colpire un Drago Celeste **non** sono
  riprodotte.
- Il guadagno giornaliero dipende dal tempo totale del mondo, non dall'ora del giorno: dormire non lo fa scattare prima.
- Le variazioni compaiono sopra la hotbar ("+0,5 lealtà (12,5 / 100)").

### 13.4 Tradimento

Se una perdita porta la lealtà a **-5**, il giocatore diventa **Pirata** in tutte le mod (`FactionSync.change`), la
lealtà torna a 0 e in chat compare il messaggio di tradimento. I comandi `loyalty` non provocano tradimento: impostano
il valore e basta.

### 13.5 Rapporto con Mine Mine no Mi

- **Blocco**: `MmnmLoyaltyBlocker` annulla ogni `LoyaltyEvent.Pre` di MMNM, quindi uccisioni, furti, tempo, morte e
  il comando `/loyalty` di MMNM non cambiano più nulla.
- **Scrittura**: una volta al secondo la nostra lealtà viene scritta nelle statistiche MMNM (`setLoyalty`, che non
  lancia eventi) se è diversa. Così le abilità e i comandi di MMNM legati al rango (Muster, Buster Call, …) seguono
  la lealtà di Crazy Piece. MMNM continua però a usare i **suoi** ranghi (sezione 14.5) e a troncare i decimali.
- **Migrazione**: ai giocatori salvati prima di questa versione (senza `Loyalty` nel salvataggio), al primo login
  viene importata la lealtà che avevano in MMNM.

## 14. Requisiti dei ranghi

Nomi e ordine sono quelli di Void Century. Il rango è il più alto la cui soglia è ≤ del valore attuale.

### 14.1 Pirati (taglia di Crazy Piece)

Soglie di taglia uguali a quelle di Void Century.

| Rango | Taglia minima | Nota |
|---|---|---|
| Peggior Generazione | 100.000.000 | |
| Membro della Flotta dei Sette | 1.000.000.000 | |
| Imperatore (Yonko) | 3.000.000.000 | in Void Century serve anche il raid di Onigashima: mostrato, non controllato |
| Re dei Pirati | 5.000.000.000 | in Void Century serve anche la battaglia di Laugh Tale: mostrato, non controllato |
| JoyBoy | 20.000.000.000 | |
| Davy Jones | 30.000.000.000 | |

### 14.2 Marina (lealtà)

| Rango | Lealtà minima |
|---|---|
| Recluta | 0 |
| Sottufficiale | 10 |
| Tenente | 20 |
| Capitano | 30 |
| Commodoro (id `commander`) | 40 |
| Contrammiraglio | 55 |
| Viceammiraglio | 70 |
| Ammiraglio | 85 |
| Grand'Ammiraglio | 100 |

### 14.3 Armata Rivoluzionaria (lealtà)

| Rango | Lealtà minima |
|---|---|
| Ufficiale | 10 |
| Vicecomandante | 25 |
| Comandante d'armata | 40 |
| Capo di Stato Maggiore | 55 |
| Comandante supremo | 70 |
| Mente del Nuovo Regime | 85 |
| Re del Nuovo Regime | 100 |

### 14.4 Draghi Celesti (lealtà)

| Rango | Lealtà minima |
|---|---|
| CP9 | 10 |
| CP0 | 25 |
| Comandante in capo | 40 |
| Cavalieri di Dio | 60 |
| Gorosei | 80 |
| Imu | 100 |

I Cacciatori di taglie hanno lealtà ma nessun rango.

### 14.5 Ranghi delle altre mod (non mostrati)

- **Mine Mine no Mi** calcola ancora i propri ranghi dalla lealtà che le scriviamo (Marina: Chore Boy 0, Seaman 5,
  Petty Officer 10, Lieutenant 15, Commander 20, Captain 25, Commodore 40, Vice Admiral 50, Admiral 70, Fleet Admiral
  100; Rivoluzionari: Member 0, Officer 30, Commander 50, Chief of Staff 80, Supreme Commander 100). Decidono cosa
  sbloccano le abilità di MMNM (es. Muster da Captain, Buster Call da Admiral), non il rango mostrato nel tab.
- **Void Century** assegna i suoi advancement `voidcentury:rank/<id>` con le sue regole (taglia di MinePiece, che
  riceve la taglia di Crazy Piece; "fama", Liberazione e Influenza per Marina, Rivoluzionari e Draghi Celesti; raid).
  Possono non coincidere con il rango del tab.


## 15. Tregua tra NPC di mod diverse — `faction/NpcFactionTruce`

Due NPC **non giocatori** della **stessa parte** (`FactionTargets.classify`: Marina, Pirati o Rivoluzionari) che
vengono da **mod diverse** (namespace del tipo di entità diverso, es. `minepiece:` e `mineminenomi:`) non si attaccano
più. Le coppie della stessa mod restano come le ha fatte la mod; Marina contro Pirati continua a combattere.

Perché si ammazzavano:

- **MinePiece**: i suoi Marine e Pirati hanno un `NearestAttackableTargetGoal` su **tutti** i `Mob`; il filtro di
  MinePiece (`LogicAttackTargetStartProcedure`, tag `Marine`/`Pirate`/`Revolutionary`) guarda il bersaglio *attuale*,
  non il candidato, quindi senza bersaglio prende il mob più vicino, anche un Marine di MMNM.
- **Mine Mine no Mi**: `MobsHelper.addBasicNPCGoals` cerca `Mob` con `FactionHelper.isEnemyFactions`, che considera
  nemico chiunque non abbia le statistiche di MMNM (quindi tutti gli NPC di MinePiece).
- **True Prime Piece**: i suoi NPC cercano solo giocatori, ma reagiscono quando vengono colpiti (`HurtByTargetGoal`).
- **HakMinePiece**: solo personaggi singoli, niente Marine/Pirati generici; usa i tag `Marine`/`Pirate` di MinePiece,
  che `classify` legge già.
- **Void Century**: Marine già nel tag `crazypiece:marines` (`akainu_envoy`, `kizaru_egghead`); aggiunto
  `fishman_pirate` (raid e storia dell'Isola degli Uomini-Pesce) a `crazypiece:pirates`.

Come funziona (tre livelli):

1. `mixin/vanilla/TargetingConditionsMixin`: `TargetingConditions.test` risponde `false` per un alleato di un'altra
   mod, quindi la ricerca del bersaglio (goal vicini, "colpito da", goal di MinePiece e MMNM) lo salta e passa al
   nemico vero.
2. `LivingChangeTargetEvent` (priorità HIGHEST): annullato ogni altro `setTarget` verso un alleato (procedure
   MCreator, allarmi).
3. `LivingAttackEvent` (HIGHEST): colpi, proiettili e aree tra alleati non fanno nulla (si guarda il proprietario del
   proiettile), così non parte la reazione.

In più, ogni secondo un mob che ha già un alleato come bersaglio (salvataggi vecchi) lo lascia. La parte di ogni NPC
viene ricalcolata al massimo ogni 100 tick (cache), perché la ricerca dei bersagli è frequente.

Tag aggiornati: `crazypiece:pirates` ora contiene i pirati generici di TPP (`pirate`, `pirate_captain`,
`pirate_sniper`, `piratewild`, `buggys_pirate`, `kuros_pirate`) e `voidcentury:fishman_pirate`. I personaggi con nome
di TPP (Buggy, Kuro, Arlong...) non sono stati aggiunti: contano anche per la lealtà.

Limiti: danni che una mod applica senza `hurt` (es. `setHealth` diretto in una procedura) non passano dagli eventi.
