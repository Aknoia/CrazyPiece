# Questline per archi narrativi

> Progetto delle quest di Crazy Piece divise per archi, nello stesso ordine del manga di One Piece.
> Fonte dei nemici: `docs/catalogo_mob_mod.csv` (fasce di taglia da `docs/mob_difficolta_bounty_V3.csv`).
> Valori di gioco presi dal codice al 2026-12-12: `stats/PlayerStatsConfigs`, `stats/haki/HakiType`,
> `integration/minepiece/MinePieceHakiProgress`, `integration/voidcentury/VoidCenturyHaki`, `stats/KillRewardHandler`.
> Documento di progetto: nessuna modifica al codice. Pensato per un server multiplayer e per essere poi
> trascritto in FTB Quests (vedi sezione 6).

Sigle delle mod: **MP** MinePiece, **HMP** HakMinePiece, **VC** Void Century, **TPP** True Prime Piece,
**MMNM** Mine Mine no Mi. Gli id sono quelli della colonna `Mob` del catalogo.

---

## 1. Regole di base

### 1.1 Cosa offre oggi la mod

| Sistema | Valore reale nel codice |
|---|---|
| Livello giocatore | 1–100 (`MAX_LEVEL`), exp per livello = `100 × livello^1,6`, 5 punti allenamento per livello |
| Statistiche | VIT, STR, DEF, AGI, massimo 200 punti ciascuna (`MAX_PER_STAT`); con 495 punti a liv. 100 non si possono massimizzare tutte |
| Haki dell'Osservazione e dell'Armamento | livelli MinePiece 0–10 (attributi `observation_haki_level`, `armament_haki_level`) |
| Haki del Re | sbloccato o no (advancement di MinePiece), nessun livello |
| Haki avanzati (Void Century) | **Visione del futuro**: Osservazione liv. 10 + taglia 500M · **Ryuo**: taglia 1,5B · **Infusione di Haoshoku**: taglia 1,5B |
| Ricompensa per uccisione | exp = max(5, 1,5 × vita massima della vittima) × 1,25 (mob ostili); taglia = 10 × exp |
| Morte | −15% della taglia |
| Comandi utili come ricompensa | `/onepiecemod bounty add <quantità> <giocatori>`, `/onepiecemod level add <quantità> <giocatori>`, `/onepiecemod points add ...`, `/onepiecemod multiplier ...` |

Gli Haki dei mob nel catalogo (colonne `ArmamentHaki`, `ObservationHaki`) usano la stessa scala 0–10 di
MinePiece: per questo i consigli sotto sono espressi in livelli MinePiece.

### 1.2 Ritmo e taglia

1. **Archi tutti sbloccati** (decisione di federico, 2026-12-12). Il livello minimo di ogni arco è solo un
   consiglio: chi va avanti troppo presto trova mob più forti. Senza blocchi, la durata di circa una settimana per
   arco dipende dal numero di quest, dai boss di gruppo e dalle giornaliere. Attenzione: dal livello 1 all'8
   bastano circa 7.000 exp (un paio d'ore), quindi nei primi archi la settimana la fanno le quest, non i livelli.
2. **La taglia guadagnata uccidendo è troppo bassa per gli Haki avanzati.** Arrivare al livello 100 dà circa
   6 milioni di exp in totale, cioè circa 60M di taglia dalle uccisioni. Visione del futuro (500M) e Ryuo (1,5B)
   resterebbero irraggiungibili. Per questo **la taglia è anche una ricompensa delle quest**
   (`/onepiecemod bounty add`), tarata sulle taglie di Rufy nel manga: 30M dopo Arlong Park, 100M dopo Alabasta,
   300M dopo Enies Lobby, 400M dopo Marineford, 500M dopo Dressrosa, 1,5B dopo Whole Cake, 3B dopo Wano. Così
   Visione del futuro si sblocca proprio per Whole Cake (contro Katakuri) e Ryuo per Wano, come nel manga.
   Le cifre per quest sono nella sezione 6.3.

### 1.3 Struttura consigliata di ogni arco (circa una settimana reale)

| Giorni | Contenuto |
|---|---|
| 1–2 | Quest di arrivo e di trama sui nemici comuni + **taglie giornaliere** ripetibili |
| 3–5 | Mini-boss dell'arco, uno al giorno; quest di allenamento Haki o statistiche |
| 6–7 | **Boss finale di gruppo** (consigliato 2–4 giocatori) e quest di chiusura con la taglia dell'arco |
| sempre | Duelli opzionali con alleati e versioni della ciurma di Cappello di Paglia (non sono nemici nella trama) |

Gli archi non dipendono l'uno dall'altro. Dentro un arco le quest di trama sono in catena (una apre la
successiva); giornaliere e duelli sono sempre aperti.

---

## 2. Bilanciamento dei mob per arco

### 2.1 Come sono state calcolate le soglie

Il catalogo dà vite da 20 a 999 e un `Atk` quasi sempre 1 (il danno vero dei mob MinePiece viene dalle loro
tecniche). Un giocatore a fine gioco ha invece fino a 200 STR (+80 danni a colpo) e centinaia di cuori: senza
scaling i boss del catalogo cadono in pochi colpi. Le soglie sotto partono da un giocatore "medio" che mette
circa un terzo dei punti in STR e un terzo in VIT, con un'arma normale e **senza** contare i Frutti del Diavolo:

- danno a colpo del giocatore ≈ 5 + 0,7 × (livello − 1)
- vita del giocatore: dalla formula di `VIT_SCALING_MIN/MAX` e `VIT_KNEE` con 1,75 punti VIT per livello
- **comune**: muore in ~3 colpi, toglie ~5% della vita del giocatore a colpo
- **boss** (in solitaria): muore in ~25 colpi, toglie ~14% della vita a colpo
- **gruppo**: vita del boss × (1 + 0,5 per ogni giocatore oltre il primo), massimo × 2,5
- **Imperatore / leggenda**: vita e danno del boss × 2

Sono valori di partenza: vanno provati in gioco, soprattutto con i frutti, che possono fare molti più danni.

### 2.2 Tabella delle soglie

| Arco | Liv. min | Vita giocatore | Vita comune | Danno comune | Vita boss (solo) | Danno boss | Armatura extra | Haki dei comuni (Arm/Oss) |
|---|---|---|---|---|---|---|---|---|
| 1 Romance Dawn | 1 | 20 | 15–20 | 1 | 125 | 3 | +0 | 0/0 |
| 2 East Blue | 8 | 33 | 30 | 2 | 250 | 5 | +0 | 0/0 |
| 3 Verso la Rotta Maggiore | 16 | 51 | 47 | 2,5 | 390 | 7 | +1 | 0/0 |
| 4 Alabasta | 22 | 67 | 60 | 3,5 | 490 | 10 | +2 | 0/0 |
| 5 Jaya e Skypiea | 28 | 84 | 72 | 4 | 600 | 12 | +2 | 0/1 |
| 6 Water 7 ed Enies Lobby | 34 | 103 | 85 | 5 | 700 | 15 | +3 | 1/0 |
| 7 Thriller Bark | 40 | 123 | 97 | 6 | 810 | 18 | +3 | 1/1 |
| 8 Arcipelago Sabaody | 45 | 141 | 107 | 7 | 900 | 20 | +4 | 2/1 |
| 9 Amazon Lily e Impel Down | 50 | 161 | 118 | 8 | 980 | 23 | +4 | 2/2 |
| 10 Marineford | 55 | 181 | 128 | 9 | 1.070 | 26 | +5 | 3/3 |
| 11 Isola degli Uomini-pesce e Punk Hazard | 62 | 212 | 143 | 11 | 1.190 | 30 | +6 | 4/3 |
| 12 Dressrosa | 67 | 234 | 154 | 12 | 1.280 | 33 | +6 | 4/4 |
| 13 Zou e Whole Cake Island | 73 | 260 | 166 | 13 | 1.390 | 37 | +7 | 5/5 |
| 14 Wano, atti 1–2 | 79 | 286 | 179 | 14 | 1.490 | 41 | +8 | 6/5 |
| 15 Wano, Onigashima | 84 | 308 | 189 | 15 | 1.580 | 44 | +8 | 6/6 |
| 16 Egghead e Hachinosu | 88 | 326 | 198 | 16 | 1.650 | 47 | +9 | 7/6 |
| 17 Elbaph | 92 | 343 | 206 | 17 | 1.720 | 49 | +10 | 7/7 |
| 18 God Valley (flashback di Elbaph) | 95 | 356 | 212 | 18 | 1.770 | 51 | +10 | 8/8 |
| 19 Saga finale (oltre il manga) | 98 | 369 | 219 | 18,5 | 1.820 | 53 | +12 | 9/9 |

Come usarla:

- **Moltiplicatore di vita di un mob** = vita della tabella / vita del catalogo. Esempio: Kaidou ha 800 nel
  catalogo, all'arco 15 è un Imperatore (1.580 × 2 = 3.160), quindi × 4 circa da solo, × 10 per 4 giocatori.
- Per i mob con statistiche **ND o "Da verificare"** (tutti quelli di Void Century, quasi tutti quelli di TPP e
  MMNM) si usano direttamente i valori della tabella.
- I comuni generici (`marine`, `pirate`, `bandit`, `marine_grunt`, `pirate_grunt`, `piratewild`, ecc.) sono gli
  stessi in tutti gli archi: vanno scalati in base all'arco della **zona** in cui compaiono, come già suggerito
  dalla nota "scaling sul bounty" del file V3.
- **Exp**: la ricompensa dipende dalla vita massima, quindi lo scaling alza da solo l'exp. Con la tabella sopra
  un'ora di gioco (circa 100 comuni e 2 boss) dà dal 25% al 40% dell'exp dell'arco; il resto lo danno le quest
  e i giorni successivi. Se il ritmo risulta troppo veloce si abbassa `/onepiecemod multiplier` per l'XP.
- **Haki dei mob**: se un boss del catalogo ha Haki "No" ma la tabella ne chiede, si alza al valore della
  tabella. Gli Haki già presenti nel catalogo non si abbassano.

### 2.3 Potenziamenti per tipo di nemico

| Tipo | Potenziamento suggerito |
|---|---|
| Rogia (Smoker, Crocodile, Enel, Ammiragli, Barbanera dopo Marineford) | Dall'arco 8 in poi colpibili solo con l'Armamento attivo (nel manga serve l'Haki). Prima dell'arco 8 ricevono il 50% di danni dagli attacchi normali e il 100% con l'acqua o con le debolezze della trama (es. acqua contro Crocodile). |
| Utilizzatori di Osservazione alta (Enel, Katakuri, Ammiragli) | Schivata extra = 3% per livello di Osservazione del mob, annullata se il giocatore ha Osservazione ≥ quella del mob. Katakuri: annullata solo con Visione del futuro. |
| Haki del Re (catalogo "Si") | Al primo terzo di vita un'onda che stordisce 3 secondi chi non ha l'Haki del Re sbloccato. |
| Giganti (Oars, Dorry, Brogy, Elbaph) | Resistenza alle spinte massima, vita × 1,5, lenti. |
| Zoan ibridi e forme bestia (Five Elders "beast", Loki ibrido, Jack, Kaido) | Seconda fase sotto il 50% di vita: danni × 1,3. |
| Rigenerazione (Five Elders, Imu) | Si rigenerano del 2% al secondo finché qualcuno non li colpisce con Ryuo o Infusione di Haoshoku. |

Queste meccaniche non esistono ancora nel codice: sono proposte da implementare dopo, se servono.

---

## 3. Haki e abilità consigliate per arco (riepilogo)

| Arco | Osservazione | Armamento | Haki del Re | Haki avanzati | Taglia a fine arco |
|---|---|---|---|---|---|
| 1 Romance Dawn | — | — | — | — | 3M |
| 2 East Blue | — | — | — | — | 30M |
| 3 Verso la Rotta Maggiore | — | — | — | — | 50M |
| 4 Alabasta | — | — | — | — | 100M |
| 5 Jaya e Skypiea | 1–2 (contro il Mantra di Enel) | — | — | — | 100M (+ taglie extra) |
| 6 Water 7 ed Enies Lobby | 2 | 1–2 (Lucci ha Arm 2) | — | — | 300M |
| 7 Thriller Bark | 2–3 | 2–3 | — | — | 300M |
| 8 Sabaody | 3 | 3 (obbligatorio contro i Rogia) | — | — | 300M |
| 9 Amazon Lily e Impel Down | 3–4 | 3–4 | consigliato sbloccarlo (Amazon Lily) | — | 300M |
| 10 Marineford | 4–5 | 4–5 | sbloccato | — | 400M |
| 11 Uomini-pesce e Punk Hazard | 5–6 | 5–6 | sbloccato | — | 400M |
| 12 Dressrosa | 6–7 | 7 | sbloccato | — | 500M |
| 13 Zou e Whole Cake | 10 | 7–8 | sbloccato | **Visione del futuro** (Oss 10 + 500M) | 1,5B |
| 14 Wano, atti 1–2 | 10 | 8–9 | sbloccato | Visione del futuro + **Ryuo** (1,5B) | 1,5B (+ taglie extra) |
| 15 Onigashima | 10 | 10 | sbloccato | Ryuo + **Infusione di Haoshoku** (1,5B) | 3B |
| 16 Egghead | 10 | 10 | sbloccato | tutti | 3B |
| 17–19 | 10 | 10 | sbloccato | tutti | oltre 3B |

---

## 4. Gli archi

### Arco 1 — Romance Dawn e Orange Town (saga di East Blue)

- **Manga**: capitoli 1–21. **Livello minimo**: 1. **Taglia a fine arco**: 3M.
- **Abilità consigliate**: nessun Haki. Scegliere razza e stile, primi punti in STR e VIT.
- **Nemici**
  - Comuni: `bandit` (MP, TPP), `bandit_grunt`, `bandit_brute`, `bandit_sniper` (MMNM), `banditwild` (TPP),
    `marine`, `marine_recruiter` (TPP), `marine_grunt` (MMNM), `buggys_pirate`, `pirate_sniper` (TPP)
  - Mini-boss: `higuma` (MP, TPP, MMNM), `alvida` (MP, TPP, MMNM), `helmeppo` (MP), `mohji` (TPP),
    `richie` (MP), `cabaji` (MP, TPP, MMNM)
  - Boss: `morgan` (MP, MMNM), `buggy` (MP, TPP, MMNM)
  - Duelli opzionali: `luffy_east_blue` (MP)
- **Quest**
  1. *Il cappello di paglia*: parla con l'NPC iniziale e scegli la fazione (tab Fazione).
  2. *I banditi del villaggio Foosha*: sconfiggi 10 banditi e `higuma`.
  3. *La pirata con la mazza*: sconfiggi `alvida`.
  4. *Shells Town*: sconfiggi 15 marine di Morgan, poi `helmeppo` e `morgan`.
  5. *Il circo di Buggy*: sconfiggi `mohji` con `richie`, poi `cabaji`.
  6. *Boss: Buggy il Clown* (gruppo): sconfiggi `buggy`.
  7. Giornaliera: *Taglie di East Blue*, 20 comuni dell'arco.
- **Scaling**: le vite del catalogo sono già vicine alla tabella; `buggy` (150) e `morgan` (80) vanno portati a
  ~125 da soli. `richie` ha Atk 15: abbassare a 3.

### Arco 2 — Villaggio Syrup, Baratie e Arlong Park (saga di East Blue)

- **Manga**: capitoli 22–95. **Livello minimo**: 8. **Taglia a fine arco**: 30M (prima taglia di Rufy).
- **Abilità consigliate**: nessun Haki. 15–20 punti tra STR e VIT; schivare con AGI aiuta contro Kuro.
- **Nemici**
  - Comuni: `kuros_pirate`, `fishman` (TPP), `pirate`, `pirate_grunt`, `pirate_brute` (MMNM)
  - Mini-boss Syrup: `sham`, `buchi` (MP, MMNM), `jango` (MP, TPP, MMNM)
  - Mini-boss Baratie: `fullbody` (MP), `pearl` (MMNM), `gin` (MP, MMNM)
  - Mini-boss Arlong Park: `momoo` (TPP), `chu`/`chew` (MP/MMNM), `hatchan` (MP, TPP), `kuroobi` (MP, TPP, MMNM)
  - Boss: `kuro` (MP, TPP, MMNM), `krieg`/`don_krieg` (MP/MMNM), `arlong` (MP, TPP, MMNM)
  - Duelli opzionali: `zoro_east_blue`, `sanji_east_blue`, i cacciatori di taglie `jonny` e `yosaku` (MP)
  - Incontro da cui fuggire: `mihawk` (MP) al Baratie, invincibile in questo arco (sopravvivi 60 secondi)
- **Quest**
  1. *Capitan Kuro dei cento piani*: sconfiggi `sham` e `buchi`, poi `jango`.
  2. *Boss: Kuro* (giorno 2).
  3. *Il ristorante sul mare*: sconfiggi `fullbody`, poi `gin` e `pearl`.
  4. *L'occhio di falco*: sopravvivi a `mihawk` (non va ucciso).
  5. *Boss: Don Krieg* (giorno 4).
  6. *Arlong Park*: sconfiggi `momoo`, poi `chu`, `hatchan` e `kuroobi`.
  7. *Boss finale: Arlong* (gruppo, giorni 6–7). Ricompensa: taglia fino a 30M.
  8. Giornaliera: *Pirati di East Blue*, 25 comuni.
- **Scaling**: `arlong`, `kuroobi`, `chu`, `hatchan` hanno Atk 10 nel catalogo: abbassare a 5 per i boss e 2,5
  per i mini-boss. `mihawk` resta con le statistiche originali (480 vita, Haki 10/10): è una fuga.

### Arco 3 — Verso la Rotta Maggiore: Loguetown, Reverse Mountain, Whisky Peak, Little Garden, Drum

- **Manga**: capitoli 96–154. **Livello minimo**: 16. **Taglia a fine arco**: 50M.
- **Abilità consigliate**: nessun Haki. Contro `smoker` (Rogia) servono acqua o fuga (sezione 2.3).
- **Nemici**
  - Comuni: `marine`, `marine_grunt`, `marine_sniper` (MMNM), `marinecaptain` (TPP), `pirate_captain` (TPP, MMNM)
  - Mini-boss: `alvida_2`, `alvida2` (MP/MMNM, ora con Buggy), `tashigi` (MP), `mr_9`, `mr_13` (MP),
    `mr_5`, `mr5`, `ms_valentine`, `miss_valentine` (MP/MMNM), `ms_goldenweek` (MP), `waporu` (MP)
  - Boss: `buggy` (ritorno a Loguetown), `smoker` (MP, fuga o vittoria con l'acqua), `mr3` (MMNM), `waporu`
  - Incontro speciale: `laboon` (TPP) a Reverse Mountain, va **calmato**, non ucciso (resisti 2 minuti)
  - Duelli opzionali: `chopper` (TPP)
- **Quest**
  1. *La città dell'inizio e della fine*: sconfiggi `alvida_2` e `buggy` a Loguetown.
  2. *Il cacciatore bianco*: sopravvivi a `smoker` e `tashigi` (o battili con l'acqua).
  3. *La balena di Reverse Mountain*: resisti a `laboon` 2 minuti.
  4. *Baroque Works*: sconfiggi `mr_9`, `mr_13`, poi `mr_5` e `ms_valentine` a Whisky Peak.
  5. *Little Garden*: sconfiggi `ms_goldenweek` e `mr3`. (Dorry e Brogy compaiono solo come NPC, il loro duello è
     nell'arco 17.)
  6. *Boss: Wapol di Drum* (gruppo).
  7. Giornaliera: *Agenti di Baroque Works*, 20 comuni + 1 agente.
- **Scaling**: `laboon` ha 700 di vita e Atk 15: per l'incontro abbassare il danno a 3. `smoker` a 390 di vita.

### Arco 4 — Alabasta (saga di Alabasta)

- **Manga**: capitoli 155–217. **Livello minimo**: 22. **Taglia a fine arco**: 100M.
- **Abilità consigliate**: nessun Haki. Contro `crocodile` (Rogia di sabbia) serve l'acqua: prima vittoria
  impossibile, seconda con debolezza (sezione 2.3), come Rufy nel manga.
- **Nemici**
  - Comuni: `marine`, `marine_brute` (MMNM), `pirate_brute`, `bandit_captain` (MMNM)
  - Fauna: `bananawani` (MP), `kungfu_jugon` (MP)
  - Mini-boss: `mr_1`/`mr1` (MP/MMNM), `bon_clay` (MP), `mr3` (rivincita), `smoker` (di nuovo, fuga)
  - Boss: `crocodile` (MP, TPP), `mr0` (MMNM, stesso personaggio)
  - Duelli opzionali: `ace_1` (MP), alleato nel manga
- **Quest**
  1. *Il deserto*: sconfiggi 10 `kungfu_jugon` (o diventaci amico) e 5 `bananawani`.
  2. *Gli agenti Numero*: sconfiggi `bon_clay` e `mr_1`.
  3. *Prima sfida a Crocodile*: affronta `crocodile` senza acqua (la quest si completa anche perdendo).
  4. *Seconda sfida*: porta un secchio d'acqua e sconfiggi `crocodile`.
  5. *Boss finale: Mr. 0* (gruppo, `mr0` o `crocodile` potenziato). Ricompensa: taglia fino a 100M.
  6. Giornaliera: *Ribellione di Alabasta*, 25 comuni.
- **Scaling**: `bananawani` ha Atk 15: abbassare a 3,5. Il `crocodile` di HMP (Haki 3/4) è troppo forte qui:
  usare quello MP (Haki 0) o quello TPP.

### Arco 5 — Jaya e Skypiea (saga dell'Isola nel Cielo)

- **Manga**: capitoli 218–302. **Livello minimo**: 28. **Taglia a fine arco**: 100M più taglie extra.
- **Abilità consigliate**: **Osservazione 1–2** (Enel ha Osservazione 5, il "Mantra"). Gli attacchi elettrici
  non gli fanno nulla: meglio attacchi fisici.
- **Nemici**
  - Comuni: `pirate`, `pirate_grunt`, `piratewild` (TPP), `pirate_notorious_captain` (MMNM)
  - Mini-boss: `bellamy_grand_line` (MP), `jesus_burgess` (MP, incontro a Jaya), `kalgara` e `mont_blanc_noland` (MP,
    flashback di Skypiea: duello tra i due personaggi del passato)
  - Boss: `enel` (MP, TPP)
  - Incontro senza combattimento: `marshall_d_teach` (MP) a Jaya (dialogo, non va affrontato)
- **Quest**
  1. *La iena di Mock Town*: sconfiggi `bellamy_grand_line`.
  2. *L'uomo che ride*: trova `marshall_d_teach` e parlaci (checkmark).
  3. *Il campione di Barbanera*: sconfiggi `jesus_burgess` (facoltativo, è più forte dell'arco).
  4. *Il guerriero di Shandora*: sconfiggi `kalgara` e `mont_blanc_noland`.
  5. *Allenamento del Mantra*: raggiungi Osservazione liv. 1.
  6. *Boss finale: il Dio Enel* (gruppo).
  7. Giornaliera: *Pirati di Jaya*, 25 comuni.
- **Scaling**: `enel` del TPP ha 1.000 di vita: portarla a 600 da solo. `jesus_burgess` resta come nel catalogo.

### Arco 6 — Long Ring Long Land, Water 7 ed Enies Lobby (saga di Water 7)

- **Manga**: capitoli 303–441. **Livello minimo**: 34. **Taglia a fine arco**: 300M.
- **Abilità consigliate**: **Armamento 1–2** (Lucci ha Armamento 2), Osservazione 2.
- **Nemici**
  - Comuni: `marine`, `marine_brute`, `marine_sniper`, `marine_captain` (MMNM), `marinewild` (TPP)
  - Mini-boss: `foxy` (MP, Davy Back Fight), `franky` (MP, TPP, all'inizio è un nemico), `nero` (MP, solo anime),
    `kalifa_cp_9`, `blueno_cp_9`, `jabra_cp_9` (MP), `kaku_cp_9` (MP)
  - Boss: `lucci_cp_9` (MP), `rob_lucci` (TPP)
  - Incontro da cui fuggire: `aokiji` (MP) alla fine di Long Ring Long Land
  - Duelli opzionali: `luffy_1`, `zoro_1`, `sanji_1` (MP)
- **Quest**
  1. *Davy Back Fight*: sconfiggi `foxy`.
  2. *L'ammiraglio Aokiji*: sopravvivi 60 secondi.
  3. *La Franky Family*: sconfiggi `franky`.
  4. *Il CP9 a Galley-La*: sconfiggi `kalifa_cp_9` e `blueno_cp_9`.
  5. *Enies Lobby*: sconfiggi `jabra_cp_9`, `kaku_cp_9` (e `nero` se usato).
  6. *Primo Armamento*: raggiungi Armamento liv. 1.
  7. *Boss finale: Rob Lucci* (gruppo). Ricompensa: taglia fino a 300M.
  8. Giornaliera: *Assalto a Enies Lobby*, 30 marine.
- **Scaling**: i CP9 hanno vita 160–200: portarli a ~400 come mini-boss; `rob_lucci` (TPP) ha 400 di vita e Atk 10:
  portarlo ai valori boss della tabella (700 di vita da solo, 15 di danno).

### Arco 7 — Thriller Bark (saga di Thriller Bark)

- **Manga**: capitoli 442–489. **Livello minimo**: 40. **Taglia a fine arco**: 300M.
- **Abilità consigliate**: Osservazione 2–3 (Moria ha Osservazione 3), Armamento 2–3. Si combatte di notte.
- **Nemici**
  - Comuni: zombie della nave (vanilla `zombie` scalati come comuni), `pirate`
  - Mini-boss: `kumacy` (MP), `perona` (MP, TPP), `ryuma` (MP, lo zombie con l'ombra di Brook)
  - Boss: `oars` (MP, gigante), `gecko_moria` (MP)
  - Incontro da cui fuggire: `kuma` (MP) alla fine dell'arco ("niente è successo")
  - Duelli opzionali: `brook` (MP)
- **Quest**
  1. *La nave fantasma*: sconfiggi 30 zombie.
  2. *La principessa fantasma*: sconfiggi `perona` e `kumacy`.
  3. *Il samurai senza ombra*: sconfiggi `ryuma`.
  4. *Boss: Oars* (gruppo, giorno 5).
  5. *Boss finale: Gecko Moria* (gruppo).
  6. *Niente è successo*: sopravvivi a `kuma`.
- **Scaling**: `oars` 500 di vita, da gigante (× 1,5 → 1.200 da solo). `kumacy` ha Atk 15: abbassare.

### Arco 8 — Arcipelago Sabaody (saga della Guerra al Vertice)

- **Manga**: capitoli 490–513. **Livello minimo**: 45. **Taglia a fine arco**: 300M.
- **Abilità consigliate**: **Armamento 3 e Osservazione 3**. Da qui i Rogia si colpiscono solo con l'Armamento.
- **Nemici**
  - Comuni: `marine`, `marine_captain`, `pacifista` (MP, MMNM) come élite
  - Mini-boss (Supernove): `urouge_san`, `killer`, `scratchmen_apoo`, `x_drake` (MP),
    `trafalgar_d_water_law_grand_line` (MP), con la sua ciurma `bepo`, `penguin`, `killer_whale` (probabilmente Shachi) (MP)
  - Boss: `sentomaru` (MP), più `pacifista` in gruppo
  - Eventi: `charlos` e `celestial_dragon` (MP, MMNM): colpirli fa comparire `kizaru` (fuga) e un ordine di cattura
  - Incontri da cui fuggire: `kizaru` (MP), `kuma`
  - Alleato e maestro: `silvers_rayleigh_old` (MP): duello opzionale che sblocca la quest Haki
- **Quest**
  1. *Le Supernove*: sconfiggi due tra `urouge_san`, `killer`, `scratchmen_apoo`, `x_drake`.
  2. *Il chirurgo della morte*: duello con `trafalgar_d_water_law_grand_line`.
  3. *Il Drago Celeste*: (scelta) colpisci `charlos` e sopravvivi all'arrivo di `kizaru`. Pirati e Rivoluzionari
     ottengono taglia; la Marina perde lealtà.
  4. *Pacifista*: sconfiggi 3 `pacifista`.
  5. *Boss finale: Sentomaru e i Pacifista* (gruppo).
  6. *Il Re Oscuro*: duello con `silvers_rayleigh_old` e Armamento liv. 3.
- **Scaling**: `pacifista` (100 vita, armatura 25) a 300 di vita come élite; `kizaru` resta originale (fuga).

### Arco 9 — Amazon Lily e Impel Down (saga della Guerra al Vertice)

- **Manga**: capitoli 514–549. **Livello minimo**: 50. **Taglia a fine arco**: 300M.
- **Abilità consigliate**: Armamento 3–4, Osservazione 3–4, **Haki del Re da sbloccare** (Rufy lo risveglia ad
  Amazon Lily).
- **Nemici**
  - Comuni: guardie (`marine_brute`, `marine_sniper`), `pirate_brute` (prigionieri)
  - Amazon Lily: `boa_hancock` (MP, duello nell'arena) e `gloriosa` (VC, alleata, duello opzionale)
  - Mini-boss Impel Down: `buggy`, `mr3`, `bon_clay` (alleati che si combattono e poi aiutano), `mr_1`, `crocodile`
  - Boss: `shiryu` (MP, capo delle guardie)
  - Duelli opzionali: `jinbe` (MP) in cella
- **Quest**
  1. *L'isola delle donne*: sconfiggi `boa_hancock` nell'arena (non letale nella trama: basta portarla al 10%).
  2. *Il Re si sveglia*: sblocca l'Haki del Re.
  3. *Livelli 1–3 di Impel Down*: 40 guardie.
  4. *Vecchi nemici*: sconfiggi `buggy` e `mr3`, poi `mr_1`.
  5. *L'alleanza con Crocodile*: sconfiggi `crocodile` (con Armamento).
  6. *Boss finale: Shiryu della Pioggia* (gruppo).
- **Scaling**: `boa_hancock` (Haki 8/8, Re 6) resta forte: è una prova da non uccidere. `shiryu` (Haki 9/7) alla vita
  di un boss di gruppo.

### Arco 10 — Marineford (saga della Guerra al Vertice)

- **Manga**: capitoli 550–597. **Livello minimo**: 55. **Taglia a fine arco**: 400M.
- **Abilità consigliate**: Armamento 4–5, Osservazione 4–5, Haki del Re sbloccato. Arco di gruppo: sono pensate
  guerre con molti giocatori.
- **Nemici** (dipendono dalla fazione, vedi 5)
  - Comuni: `marine`, `marine_grunt`, `marine_brute`, `jango_marine`, `pacifista`, `marine_vice_admiral` (MMNM)
  - Vice-ammiragli: `momonga`, `doberman`, `yamakaji`, `stainless`, `strawberry` (MP, HMP)
  - Marina giovane: `coby` (MP, risveglia l'Osservazione), `helmeppo`
  - Pirati di Barbabianca: `marco`, `jozu`, `vista`, `izo`, `haruta`, `atmos`, `blenheim`, `curiel`, `namur`,
    `kingdew`, `fossa`, `speed_jil`, `rakuyo`, `bramenko` (MP) e `edward_newgate` / `whitebeard` (MP, TPP).
    `thatch` è morto prima della guerra: solo in una quest di ricordo
  - Flotta dei Sette: `kuma`, `gecko_moria`, `mihawk`, `boa_hancock`, `jinbe`, `crocodile`
  - Barbanera: `marshall_d_teach`, `jesus_burgess`, `van_augur`, `shiryu`
  - Boss: `akainu`, `aokiji`, `kizaru` (MP), `sengoku`, `monkey_d_garp` (MP)
  - Fine della guerra: `shanks`, `benn_beckman`, `lucky_roux`, `yasopp` (MP) arrivano a fermare tutto
  - Da proteggere: `ace_1` (MP)
- **Quest**
  1. *Lo schieramento*: sconfiggi 50 marine e 3 vice-ammiragli.
  2. *I comandanti di Barbabianca*: sconfiggi (o affianca) 3 comandanti.
  3. *I Sette della Flotta*: sconfiggi `gecko_moria` e un altro membro.
  4. *Proteggi Ace*: tieni in vita `ace_1` per 5 minuti.
  5. *Gli Ammiragli*: sconfiggi uno tra `kizaru`, `aokiji`, `akainu` (gruppo).
  6. *Boss finale: Barbabianca* oppure *Sengoku e Garp* (in base alla fazione).
  7. *La fine della guerra*: arriva `shanks` (checkmark) e chiusura con taglia 400M.
- **Scaling**: arco più grande, quindi due settimane se il server è piccolo. Ammiragli e Barbabianca contano come
  Imperatori (× 2). Barbabianca del TPP ha 1.000 di vita: usare quella come base.

### Arco 11 — Isola degli Uomini-pesce e Punk Hazard (dopo i due anni)

- **Manga**: capitoli 598–699 (ritorno a Sabaody, Isola degli Uomini-pesce, Punk Hazard). **Livello minimo**: 62.
  **Taglia a fine arco**: 400M.
- **Abilità consigliate**: Armamento 5–6, Osservazione 5–6 (l'allenamento di due anni).
- **Nemici**
  - Comuni: `fishman` (TPP), `fishman_pirate` (VC), `pacifista` (ritorno a Sabaody)
  - Mini-boss: `smoker_2_years`, `tashigi_2_years` (MP, Marina a Punk Hazard)
  - Boss: `hody_jones` (MP), `vergo` (MP)
  - Duelli opzionali: `luffy_2_years_later`, `zoro_2_years_later`, `sanji_2_years_later`, `franky_2_years_later`,
    `nami` (TPP), `trafalgar_d_water_law_seven_warlordsofthe_sea` (MP), `kinemon` (MP, a Punk Hazard)
- **Quest**
  1. *Due anni dopo*: duello con uno dei Cappello di Paglia "2 anni dopo" e Armamento liv. 5.
  2. *I Pacifista di Sabaody*: sconfiggi 5 `pacifista`.
  3. *I Nuovi Pirati Uomini-pesce*: sconfiggi 30 `fishman_pirate`/`fishman`.
  4. *Boss: Hody Jones* (gruppo).
  5. *Punk Hazard*: sconfiggi `smoker_2_years` e `tashigi_2_years` (per la Marina: duello di allenamento).
  6. *Boss finale: Vergo* (gruppo).
- **Scaling**: `hody_jones` ha Atk 10 e nessun Haki: portarlo ad Armamento 4. `vergo` già 6/3.

### Arco 12 — Dressrosa (saga di Dressrosa)

- **Manga**: capitoli 700–801. **Livello minimo**: 67. **Taglia a fine arco**: 500M.
- **Abilità consigliate**: Armamento 7, Osservazione 6–7. Senza Armamento alto la gabbia di Doflamingo è letale.
- **Nemici**
  - Comuni: `pirate_brute`, `pirate_notorious_captain`, gladiatori (`pirate_grunt` scalati)
  - Colosseo Corrida: `bellamy_new_world`, `chinjao`, `elizabello_ii`, `hack`, `jesus_burgess` (MP)
  - Mini-boss: `kyros` (MP, duello), `fujitora` (MP, élite)
  - Boss: `doflamingo` / `donquixote_doflamingo` (VC)
  - Duelli opzionali: `sabo`, `sabo_flame_emperor`, `koala` (MP), `monkey_d_luffy_gear_4` (TPP),
    `trafalgar_d_water_law_seven_warlordsofthe_sea`
- **Quest**
  1. *Il Colosseo Corrida*: vinci 3 incontri tra `bellamy_new_world`, `elizabello_ii`, `hack`, `chinjao`.
  2. *Il frutto Foco-Foco*: sconfiggi `jesus_burgess` (premio finale del torneo).
  3. *Il soldato giocattolo*: duello con `kyros`.
  4. *L'ammiraglio cieco*: sopravvivi o sconfiggi `fujitora` (gruppo grande).
  5. *La gabbia*: sconfiggi 40 comuni dentro la zona chiusa entro il tempo limite.
  6. *Boss finale: Donquijote Doflamingo* (gruppo). Ricompensa: taglia fino a 500M.
- **Scaling**: `doflamingo` (VC, ND) con i valori boss della tabella e Haki 8/8, Haki del Re sì.

### Arco 13 — Zou e Whole Cake Island (saga dell'Imperatrice)

- **Manga**: capitoli 802–908 (Zou, Whole Cake Island, Reverie). **Livello minimo**: 73. **Taglia a fine arco**: 1,5B.
- **Abilità consigliate**: **Osservazione 10** e **Visione del futuro** (serve anche la taglia di 500M, ottenuta a
  fine Dressrosa): senza di essa Katakuri è quasi imbattibile. Armamento 7–8, Haki del Re.
- **Nemici**
  - Zou: `jack` (MP) come boss di metà arco; alleati `nekomamushi`, `inuarashi` (duelli)
  - Comuni: `biscuit_warrrior` (MP), `pirate_brute`
  - Mini-boss: `charlotte_cracker`, `charlotte_perospero` (MP), `charlotte_snack` (sfida bonus: nel manga lo sconfigge
    Urouge, fuori scena)
  - Boss: `charlotte_katakuri` (MP), `katakuri` (TPP)
  - Imperatrice: `charlotte_linlin` (MP), fuga o raid finale
- **Quest**
  1. *L'elefante che cammina*: sconfiggi `jack`.
  2. *Il Ducato Mokomo*: duelli con `nekomamushi` e `inuarashi` (facoltativi).
  3. *I soldati di biscotto*: sconfiggi 40 `biscuit_warrrior` e poi `charlotte_cracker`.
  4. *Visione del futuro*: sblocca la tecnica (Osservazione 10 + 500M).
  5. *Lo specchio*: sconfiggi `charlotte_katakuri` (gruppo, giorno 6).
  6. *Fuga da Totland*: sopravvivi a `charlotte_linlin` e sconfiggi `charlotte_perospero`.
  7. Ricompensa di fine arco: taglia fino a 1,5B (sblocca Ryuo e Infusione).
- **Scaling**: `katakuri` (TPP) ha 700 di vita e Atk 13: usare come base. Big Mom conta come Imperatrice (× 2).

### Arco 14 — Wano, atti 1–2 (saga dei Quattro Imperatori)

- **Manga**: capitoli 909–~980. **Livello minimo**: 79. **Taglia a fine arco**: 1,5B più taglie extra.
- **Abilità consigliate**: Osservazione 10, Armamento 8–9, **Ryuo** (si impara nel manga proprio qui).
- **Nemici**
  - Comuni: `pirate_grunt`, `pirate_brute` scalati (Gifters); niente Marina, Wano è chiusa
  - Mini-boss: `x_drake`, `scratchmen_apoo`, `killer` (MP), `page_one`, `ulti` (MP)
  - Boss: `jack` (ritorno), `whos_who` (MP)
  - Duelli opzionali e flashback: `kouzuki_oden` (MP, flashback), `ryuma_human` (MP, leggenda di Wano), `yamato`
    (MP, TPP), samurai del Fodero: `kinemon`, `denjiro`, `kikunojo`, `kawamatsu`, `ashura_doji`
  - Incontro da cui fuggire: `kaidou` (MP) a Kuri (prima sconfitta di Rufy)
- **Quest**
  1. *Il paese dei samurai*: sconfiggi 40 Gifters.
  2. *Le Superstar*: sconfiggi `page_one` e `ulti`.
  3. *Udon, la prigione*: allenamento Ryuo (sbloccalo).
  4. *Il Fodero Rosso*: duello con almeno 3 samurai del Fodero.
  5. *La prima sconfitta*: affronta `kaidou` (si completa anche perdendo).
  6. *Boss finale: Who's Who e Jack* (gruppo).
  7. *Il diario di Oden*: duello con `kouzuki_oden` (facoltativo).

### Arco 15 — Wano, Onigashima (saga dei Quattro Imperatori)

- **Manga**: capitoli ~980–1057. **Livello minimo**: 84. **Taglia a fine arco**: 3B.
- **Abilità consigliate**: Armamento 10, Osservazione 10, Ryuo e **Infusione di Haoshoku**: Kaido e Big Mom hanno
  l'Haki del Re e vanno colpiti con l'Infusione (sezione 2.3).
- **Nemici**
  - Comuni: Gifters e `pirate_notorious_captain` scalati
  - Tobi Roppo e Re/Regina: `queen`, `king` (MP), `jack`
  - CP0: `guernika_cp_0` (HMP)
  - Boss: `kaidou` (MP), `kaido` (TPP), `charlotte_linlin_wano_country` (MP)
  - Fine arco: `ryokugyu` (MP), fuga (Shanks lo ferma)
  - Duelli opzionali: `luffy_wano_country`, `zoro_onigashima`, `sanji_onigashima`,
    `trafalgar_d_water_law_wano_country` (MP), `yamato`
- **Quest**
  1. *Il raid di Onigashima*: sconfiggi 60 comuni.
  2. *Le Calamità*: sconfiggi `queen` e poi `king` (gruppo).
  3. *Il CP0 sul tetto*: sconfiggi `guernika_cp_0`.
  4. *Infusione di Haoshoku*: sbloccala.
  5. *Boss: Big Mom* (gruppo, giorno 6).
  6. *Boss finale: Kaido delle Cento Bestie* (raid di tutto il server, giorno 7).
  7. *Il Toro Verde*: sopravvivi a `ryokugyu`. Ricompensa: taglia fino a 3B.
- **Scaling**: `kaidou` 800 → Imperatore (× 2 della tabella, poi gruppo). `kaido` del TPP ha 1.000 e Atk 15: va bene come
  base della forma drago.

### Arco 16 — Egghead e Hachinosu (Saga finale)

- **Manga**: capitoli 1058–1125. **Livello minimo**: 88. **Taglia a fine arco**: 3B (taglie extra per i boss).
- **Abilità consigliate**: tutto al massimo. Gli Astri di Saggezza si rigenerano: servono Ryuo o Infusione.
- **Nemici**
  - Comuni: `pacifista` (nuovo modello), `marine_vice_admiral`, `marine_captain`
  - Seraphim: `s_hawk`, `s_snake`, `s_bear`, `s_shark` (MP)
  - CP0: `lucci_cp_0`, `kaku_cp_0` (MP), `stussy` (MP)
  - Vice-ammiragli: `doll`, `bluegrass`, `red_king` (MP)
  - Boss: `kizaru_egghead` (VC), `jaygarcia_saturn` (HMP) / `saturn` (VC)
  - Astri di Saggezza (fine arco): `warcury`/`warcury_beast`, `ju_peter`/`ju_peter_beast`,
    `marcus_mars`/`marcus_mars_beast`, `ethanbaron_v_nusjuro` (MP) / `nusjuro_beast` (VC)
  - Hachinosu (in parallelo): `monkey_d_garp_2`, `coby_2`, `helmeppo_2` contro `kuzan`, `shiryu_2`,
    `jesus_burgess_2`, `van_augur_2` (MP)
  - Alleati: `lilith` (MP), `kuma`; duelli `luffy_egghead`, `zoro_egghead`, `sanji_egghead` (VC)
- **Quest**
  1. *L'isola del futuro*: sconfiggi 4 Seraphim.
  2. *Il CP0*: sconfiggi `lucci_cp_0` e `kaku_cp_0`; poi `stussy`.
  3. *Hachinosu*: in base alla fazione, aiuta Garp o i pirati di Barbanera (vedi 5).
  4. *La flotta*: sconfiggi `doll`, `bluegrass`, `red_king`.
  5. *Boss: Kizaru di Egghead* (gruppo).
  6. *Boss finale: gli Astri di Saggezza*: Saturn, poi le forme bestia (raid di server).
- **Scaling**: tutti i mob VC sono ND: usare la tabella. Astri di Saggezza come Imperatori (× 2) con rigenerazione.

### Arco 17 — Elbaph (Saga finale)

- **Manga**: capitoli 1126 in poi (arco in corso al momento di scrivere). **Livello minimo**: 92.
- **Abilità consigliate**: tutto al massimo; contro i Cavalieri Divini e gli incubi servono Ryuo e Infusione.
- **Nemici**
  - Giganti (duelli): `dorry`, `brogy` (MP), `gerd` (HMP, medico dei Nuovi Pirati Giganti)
  - Ciurma del Rosso (cap. 1079, sulla costa di Elbaph): `benn_beckman_2`, `lucky_roux_2`, `yasopp_2`, `building_snake`,
    `building_snake_2`, `hongo`, `hongo_2`, `bonk_punch`, `bonk_punch_2`, `lime_juice`, `lime_juice_2`, `gab`, `gab_2`,
    `rockstar` (MP)
  - Incubi: `nightmare_wolf`, `nightmare_bear`, `nightmare_draugr` (VC)
  - Cavalieri Divini: `gunko`, `sommers`, `killingham`, `killingham_armor`, `killingham_kirin` (VC, MP),
    `shamrock` (MP), `shanks_knightsof_god` (MP, identità da verificare)
  - Boss: `loki`, `loki_hybrid`, `nidhogg` (VC), `ragnir` (VC)
  - Flashback: `harald` (VC)
  - Duelli opzionali: `luffy_elbaph`, `zoro_elbaph`, `sanji_elbaph` (VC)
- **Quest**
  1. *La terra dei giganti*: duelli con `dorry` e `brogy` (i vecchi alleati di Little Garden).
  2. *Gli incubi*: sconfiggi 50 incubi.
  3. *I Cavalieri Divini*: sconfiggi `gunko` e `sommers`, poi `killingham` in tutte le forme.
  4. *Harald*: duello nel flashback.
  5. *Il martello Ragnir*: sconfiggi `ragnir`.
  6. *Boss finale: Loki, il principe maledetto* (`loki_hybrid` → `nidhogg`, raid).
  7. *La Ciurma del Rosso*: raid di gruppo contro i membri della ciurma (solo per chi vuole lo scontro).
- **Scaling**: quasi tutti ND: tabella, giganti × 1,5. Arco che seguirà il manga: da rivedere quando escono nuovi
  capitoli.

### Arco 18 — God Valley (flashback dentro l'arco di Elbaph)

- **Manga**: flashback di God Valley e dei Pirati del Rocks raccontato durante Elbaph. **Livello minimo**: 95.
- **Abilità consigliate**: tutto al massimo. I nemici sono le leggende da giovani: tutti con Haki del Re.
- **Nemici**
  - Pirati del Rocks: `rocks_xebec` (VC), `rocks` (HMP), `edward_newgate_young`, `kaido_young`, `linlin_young`,
    `shiki`, `stussy_rocks` (VC)
  - Da affiancare o affrontare: `roger_2` (HMP), `monkey_d_garp` (MP)
  - Cavalieri Divini del passato: `garling` (VC)
  - Gioventù dei Rossi: duello facoltativo con `shanks_knightsof_god`
- **Quest**
  1. *L'isola degli dèi*: sconfiggi `shiki` e `stussy_rocks`.
  2. *I futuri Imperatori*: sconfiggi `kaido_young`, `linlin_young`, `edward_newgate_young`.
  3. *Il Cavaliere Garling*: sconfiggi `garling`.
  4. *Roger e Garp*: duello con uno dei due (in base alla fazione).
  5. *Boss finale: Rocks D. Xebec* (raid di server, Imperatore × 2).

### Arco 19 — Saga finale (oltre il manga attuale)

- **Nota**: questi scontri **non sono ancora nel manga**: sono il finale proposto da Void Century e dalle altre mod.
  **Livello minimo**: 98. Fine gioco, ripetibile ogni settimana.
- **Nemici**
  - Nuovi Imperatori: `marshall_d_teach_four_emperors`, `shanks_four_emperors`, `benn_beckman` (MP)
  - Cross Guild: `crocodile_cross_guild` (MP, HMP), `mihawk_cross_guild` (MP)
  - Marina: `akainu_fleet_admira` (MP)
  - Leggende (sfide d'onore): `gol_d_roger`, `edward_newgate_heyday`, `silvers_rayleigh`, `scopper_gaban`,
    `scopper_gaban_old` (MP)
  - Il nemico finale: `imu_second_form`, `imu_third_form`, `imu_true_form`, `imu_god_form`, `gunko_imu` (VC)
  - Duello finale: `luffy_dark_nika` (VC)
- **Quest**: una quest per ciascun nemico, ripetibili ogni settimana, più la catena *Il trono vuoto* (`gunko_imu`
  → quattro forme di Imu, raid di server). Ricompense: taglia, oggetti rari, titoli.

### Archi extra — Film (non canonici, eventi del server)

Fuori dall'ordine del manga, da aprire come eventi a tempo:

- *Strong World*: `shiki`, `dr_indigo` (MP)
- *Film Z*: `zephyr` (MP)
- *Film Red*: `uta`, `note_warrior_1`, `note_warrior_2`, `luffy_film_red` (MP, HMP)

---

## 5. Fazioni

Le uccisioni cambiano la lealtà (`docs/FAZIONI.md`, sezione 13): un Marine che uccide un NPC della Marina perde 0,5,
un Rivoluzionario guadagna 0,5. Quindi ogni quest "uccidi un marine" va in due versioni:

| Fazione | Regola per le quest |
|---|---|
| Pirati, Cacciatori di taglie | La trama come scritta sopra |
| Marina | I bersagli della Marina diventano **duelli di allenamento** (vittoria quando il mob scende al 10%, senza ucciderlo) oppure vengono sostituiti dai pirati della stessa zona. Nei grandi scontri (Marineford, Hachinosu, Egghead) si sta dalla parte della Marina e si affrontano i pirati. |
| Rivoluzionari | Trama dei pirati; più quest bonus contro la Marina e i Draghi Celesti (Sabaody, Reverie, Egghead) |
| Draghi Celesti | Come la Marina, con la quest di Sabaody invertita |

FTB Quests non sa di che fazione è un giocatore: le versioni per fazione vanno messe come quest alternative
(il giocatore sceglie la sua) oppure filtrate con un task nostro "Fazione = X" (fase 2 della sezione 6.2).

---

## 6. Come metterle in gioco (FTB Quests)

FTB Quests va bene per questa questline: capitoli, catene di quest, quest ripetibili e ricompense con comando
sono già nella mod base. Va aggiunta al modpack con le sue librerie (FTB Library, FTB Teams, Architectury), non
al `build.gradle` di Crazy Piece, finché non si fa l'integrazione della fase 2.

### 6.1 Corrispondenze

| Qui | FTB Quests |
|---|---|
| Arco | Capitolo, **senza dipendenze tra capitoli** (tutti sbloccati) |
| Catena di trama dentro l'arco | Dipendenze tra le quest dello stesso capitolo |
| Quest di trama | Task *Kill* sull'id del mob (es. `minepiece:arlong`) |
| Quest "sopravvivi" / "parla" / "duello" | Task *Checkmark* (il giocatore la spunta), finché non c'è un task nostro |
| Haki o livello richiesto | Task *Advancement* dove la mod lo offre (Haki del Re di MinePiece), altrimenti Checkmark |
| Ricompensa taglia | Ricompensa *Command*: `/onepiecemod bounty add <quantità> {p}` |
| Ricompensa exp/livelli | Ricompensa *Command*: `/onepiecemod level add <quantità> {p}` (oggi non esiste un comando per dare exp) |
| Giornaliere | Quest ripetibili |

Da sapere:

- I comandi `/onepiecemod` richiedono i permessi da admin (`CommandUtils.ADMIN_PERMISSION`): nella ricompensa
  Command va attivata l'opzione che la esegue con permessi elevati, altrimenti un giocatore normale non riceve
  nulla. Nome esatto dell'opzione e segnaposto del giocatore (`{p}`) da verificare sulla versione di FTB Quests
  per 1.20.1.
- Lo stesso nome esiste in più mod (`crocodile` in MP, HMP e TPP; `kuro` in MP, TPP e MMNM). Il task Kill vuole un
  id preciso: o si sceglie la versione giusta per arco, o si crea un tag `crazypiece:<nome>` che le raccoglie tutte
  (come i tag già presenti in `data/crazypiece/tags/entity_types/`), se il task Kill della versione installata
  accetta i tag. Da verificare.
- Le giornaliere ripetibili della mod base non hanno un tempo di attesa (secondo una richiesta aperta sul GitHub di
  FTB): per un vero "una volta al giorno" serve un addon di FTB Quests o il nostro codice (fase 2).

### 6.2 Fasi

1. **Fase 1, senza codice**: capitoli e quest scritti in FTB Quests (file `.snbt` in `config/ftbquests/quests/`,
   che si possono generare da questo documento), task Kill e Checkmark, taglia come ricompensa Command.
   Funziona subito; i limiti sono i Checkmark (il giocatore dichiara da solo Haki e livello) e i doppioni di id.
2. **Fase 2, piccola integrazione in Crazy Piece**: un adapter `integration/ftbquests/` (solo se FTB Quests è
   installata, come le altre mod) con:
   - ricompensa *Taglia Crazy Piece* (senza passare dai comandi e dai permessi);
   - task *Livello Crazy Piece ≥ X*, *Taglia ≥ X*, *Haki Osservazione/Armamento ≥ X*, *Haki del Re*;
   - eventualmente task *Duello* (mob portato al 10% di vita senza ucciderlo), utile per alleati e Marina.
   Serve aggiungere FTB Quests come dipendenza di compilazione opzionale: è una modifica a `build.gradle`, da
   approvare prima.
   In alternativa senza dipendenze: Crazy Piece assegna advancement propri ("Livello 50", "Taglia 500M", ecc.) e
   FTB Quests li legge con il task Advancement. Più semplice, ma meno flessibile.

### 6.3 Taglia come ricompensa

Totale che le quest danno in ogni arco, e taglia raggiunta da chi fa tutti gli archi in ordine. C'è un margine
sopra le soglie degli Haki per coprire la perdita del 15% alla morte.

| Arco | Taglia dalle quest | Totale | Soglia sbloccata |
|---|---|---|---|
| 1 Romance Dawn | 3M | 3M | |
| 2 East Blue | 27M | 30M | |
| 3 Verso la Rotta Maggiore | 20M | 50M | |
| 4 Alabasta | 50M | 100M | |
| 5 Jaya e Skypiea | 30M | 130M | |
| 6 Water 7 ed Enies Lobby | 170M | 300M | |
| 7 Thriller Bark | 20M | 320M | |
| 8 Sabaody | 30M | 350M | |
| 9 Amazon Lily e Impel Down | 20M | 370M | |
| 10 Marineford | 30M | 400M | |
| 11 Uomini-pesce e Punk Hazard | 40M | 440M | |
| 12 Dressrosa | 120M | 560M | Visione del futuro (500M, con Osservazione 10) |
| 13 Zou e Whole Cake | 1B | 1,56B | Ryuo e Infusione di Haoshoku (1,5B) |
| 14 Wano, atti 1–2 | 500M | 2,06B | |
| 15 Onigashima | 1B | 3,06B | |
| 16 Egghead e Hachinosu | 500M | 3,56B | |
| 17 Elbaph | 500M | 4,06B | |
| 18 God Valley | 500M | 4,56B | |
| 19 Saga finale | 1B (+ ripetibili) | 5,56B | |

Divisione dentro l'arco: **boss finale 40%**, **mini-boss 30%** (divisi tra loro), **altre quest di trama 20%**,
**giornaliere 10%** (sul totale di una settimana, cioè circa 1,5% per ogni giornaliera completata).
Esempio, arco 2 (27M): Arlong 10,8M; Kuro, Krieg e i mini-boss 8,1M in tutto; trama 5,4M; giornaliere circa 0,4M
ciascuna.

Con gli archi sbloccati, chi salta avanti prende comunque la taglia delle quest che completa: le soglie degli Haki
avanzati restano legate a quanta strada ha fatto.

### 6.4 Dati che mancano prima di trascrivere

- Statistiche ND o "Da verificare" di tutti i mob VC, quasi tutti i TPP e MMNM.
- Come compaiono i boss (spawn naturale, strutture, uova): per le quest serve un modo sicuro di farli apparire,
  per esempio con l'arena (`arena/RaidType` oggi ha solo raid di mob vanilla).
- Se gli Haki dei mob nel catalogo cambiano davvero danni e difese nelle loro mod.
- Identità di `shanks_knightsof_god` e `luffy_1`.

---

## 7. Mob del catalogo non usati come nemici

- Civili e mercanti: `civillian`, `chef` (TPP), `marine_trader`, `pirate_trader` (MMNM).
- Animali generici: `wolf` (TPP).
- `monkey_d_luffy`, `roronoa_zoro`, `vinsmoke_sanji`, `portgas_d_ace`, `chopper`, `nami` (TPP): usati solo come
  duelli opzionali, non sono nemici della trama.
