# Questline in FTB Quests: log di avanzamento

> Fase 1 (senza codice) della questline di `docs/questline.md`. Ultimo aggiornamento: 2026-12-12.
> Da leggere per riprendere il lavoro.

## Stato

| Arco | File | Quest | Stato |
|---|---|---|---|
| 1 Romance Dawn e Orange Town | `cp_01_romance_dawn.snbt` | 16 | generato, da provare in gioco |
| 2 Syrup, Baratie e Arlong Park | `cp_02_east_blue.snbt` | 24 | generato, da provare in gioco |
| 3 Verso la Rotta Maggiore | `cp_03_rotta_maggiore.snbt` | 13 | generato |
| 4 Alabasta | `cp_04_alabasta.snbt` | 10 | generato |
| 5 Jaya e Skypiea | `cp_05_skypiea.snbt` | 10 | generato |
| 6 Water 7 ed Enies Lobby | `cp_06_water_seven.snbt` | 15 | generato |
| 7 Thriller Bark | `cp_07_thriller_bark.snbt` | 8 | generato |
| 8 Sabaody | `cp_08_sabaody.snbt` | 12 | generato |
| 9 Amazon Lily e Impel Down | `cp_09_impel_down.snbt` | 12 | generato |
| 10 Marineford | `cp_10_marineford.snbt` | 18 | generato |
| 11 Uomini-pesce e Punk Hazard | `cp_11_isola_uomini_pesce.snbt` | 12 | generato |
| 12 Dressrosa | `cp_12_dressrosa.snbt` | 14 | generato |
| 13 Zou e Whole Cake | `cp_13_whole_cake.snbt` | 13 | generato |
| 14 Wano, atti 1-2 | `cp_14_wano.snbt` | 14 | generato |
| 15 Onigashima | `cp_15_onigashima.snbt` | 15 | generato |
| 16 Egghead e Hachinosu | `cp_16_egghead.snbt` | 17 | generato |
| 17 Elbaph | `cp_17_elbaph.snbt` | 16 | generato |
| 18 God Valley | `cp_18_god_valley.snbt` | 7 | generato |
| 19 Saga finale | `cp_19_saga_finale.snbt` | 10 | generato |
| Eventi Film | `cp_20_film.snbt` | 5 | generato |

Totale: 20 capitoli, 261 quest. Nessuna provata in gioco.

## Aggiornamento 2026-12-12 sera

- **Personaggi in più mod**: per ucciderne una versione qualsiasi, il task diventa un advancement nascosto
  `crazypiece:quest/kill_<nome>`, che si ottiene uccidendo qualsiasi mob del tag `#crazypiece:quest/<nome>`.
  I tag e gli advancement (37 personaggi) li genera `gen_quests.py` in `src/main/resources/data/crazypiece/`. La
  classe `quest/QuestKillAdvancements` revoca l'advancement 2 secondi dopo: così la quest successiva con lo stesso
  personaggio richiede una nuova uccisione. **Serve il jar nuovo.** Vale solo per le uccisioni singole (non per
  "uccidi 10 pirati") e non per le giornaliere. Il generatore rifiuta due quest in fila con lo stesso personaggio.
  Gruppi automatici (stesso nome in più mod) più quelli in `ALIASES` di `arcs.py` (es. `mr_0` = Crocodile,
  `kaidou` = `kaido`, `edward_newgate` = `whitebeard`).
- Tolte le quest ormai doppie: "Seconda sfida a Crocodile" (unita a Mr. 0) e i duelli con le versioni TPP/HMP
  di Lucci, Katakuri, Kaido, Saturn e Rocks. Ora 255 quest.
- **Id corretti**: gli id avevano a volte il bit più alto acceso, mentre FTB usa solo id positivi (tutti quelli
  della config di federico lo sono). Gli id sono cambiati: chi aveva già copiato i vecchi file deve sostituirli tutti.
- **Shop**: `shop.snbt` (capitolo di federico) ora ha tutte le quest ripetibili e tutti i task Item con
  `consume_items: true`. Fatto con `tools/questgen/shop_repeatable.py`, uscita in `ftbquests_crazypiece/quests/chapters/shop.snbt`.
  In "Spade Mine Piece" l'oggetto mostrato indicava 768 smeraldi: il prezzo è 64 (confermato da federico), corretto
  a mano nel file di uscita.

Comando aggiornato per rigenerare (da `CrazyPiece/tools/questgen/`):

```
python gen_quests.py entity_ids.txt structure_ids.txt ..\..\..\ftbquests_crazypiece ..\..\src\main\resources ..\..\..\ftbquests\quests\chapter_groups.snbt
```

Dopo aver rigenerato, se cambiano i personaggi usati, va ricompilata la mod.

## Cartella finale (2026-12-12, 18:50)

- La config originale di federico ora è `eclipse_workplace/ftbquests_old/`; `eclipse_workplace/ftbquests/` è la
  **cartella completa da copiare** (prima si chiamava `ftbquests_crazypiece`).
- Dentro: `data.snbt` e `reward_tables/` vecchi, i capitoli vecchi scelti da federico (basic, basic_2, basic_3,
  blackblades, frutti_del_diavolo, frutti_del_diavolo_2, frutti_del_diavolo_tpp, introduction, pirates_life,
  point_of_interests, raids, storages, your_own_ship), `shop.snbt` modificato e i nostri `cp_*`.
- Tolti: east_blue, grand_line, grand_line__new_world, the_all_blue, temp.
- Controllati: nessun id doppio (1.939 id), nessuna dipendenza verso quest che non esistono. Le 2 quest di `basic` e
  le 4 di `basic_2` che dipendevano dai duelli con Rufy/Zoro/Sanji di East Blue del vecchio `east_blue` ora
  dipendono da `a01/duel_luffy`, `a02/duel_zoro`, `a02/duel_sanji` (stessi mob). Se si rigenera con chiavi
  diverse per quei duelli, queste dipendenze vanno rifatte.
- Per rigenerare i `cp_*`: stesso comando, con uscita `..\..\..\ftbquests` e gruppi da
  `..\..\..\ftbquests_old\quests\chapter_groups.snbt` (il generatore cancella e riscrive solo i file `cp_*.snbt` e
  `chapter_groups.snbt`).

## Dove sono i file

- **Uscita da copiare**: `eclipse_workplace/ftbquests_crazypiece/quests/` (cartella `chapters/` con i 20 file
  `cp_*.snbt` + `chapter_groups.snbt`, che contiene i gruppi esistenti più "Saga di One Piece").
- **Generatore**: `CrazyPiece/tools/questgen/`
  - `arcs.py`: i dati delle quest, un blocco per arco. **Le modifiche si fanno qui**, non negli `.snbt`.
  - `gen_quests.py`: scrive gli `.snbt` e controlla che ogni mob e struttura esista.
  - `entity_ids.txt`, `structure_ids.txt`: id validi estratti dai jar (MinePiece ver15, TPP, HakMinePiece ver11,
    MMNM 9108443, Void Century 6.52) con `extract_entity_ids.py` e `extract_structure_ids.py`; a mano sono stati aggiunti
    `minecraft:zombie`, `minecraft:skeleton`, `umpremake:sabaody_city`, `umpremake:sabaody_island`.
- Base usata: la config di federico in `eclipse_workplace/ftbquests/` (FTB Quests 2001.4.13, file `version: 13`).

Per rigenerare (da `CrazyPiece/tools/questgen/`):

```
python gen_quests.py entity_ids.txt structure_ids.txt ..\..\..\ftbquests_crazypiece ..\..\..\ftbquests\quests\chapter_groups.snbt
```

Gli id delle quest nascono da un hash di "arco + chiave della quest": rigenerando restano uguali, quindi i
progressi dei giocatori non si perdono finché non si cambiano le chiavi (`k`) in `arcs.py`.

## Scelte fatte

- Archi tutti sbloccati: nessuna dipendenza tra capitoli. Dentro l'arco la trama è in catena.
- Taglia: ricompensa Command `/onepiecemod bounty add <n> {p}` con `elevate_perms: true` e `silent: true`
  (campi letti dalla classe `CommandReward` del jar 2001.4.13). Divisione per arco: boss 40%, mini-boss 30%,
  trama e Haki 20%, giornaliere 10% (una settimana). Totali vicini a quelli della sezione 6.3 di `questline.md`
  (scarto massimo circa +20% su Water 7, Whole Cake e Onigashima per le quest Haki).
- Smeraldi come ricompensa secondaria, come nei capitoli esistenti: boss 16, mini-boss e duelli 8, trama 4, giornaliere 2.
- Haki e taglia controllati con advancement veri dove esistono: `minepiece:skill_observation_haki`,
  `skill_armament_haki`, `skill_haoshoku_haki`, `*_max`, `minepiece:grade_30_m` … `grade_3000_m`,
  `voidcentury:future_sight`, `voidcentury:ryuo`, `voidcentury:haoshoku_infusion`.
- "Sopravvivi a…" e "parla con…": task Checkmark (il giocatore la spunta da solo).
- Giornaliere: `can_repeat: true`. FTB Quests 2001 non ha un'attesa tra una ripetizione e l'altra.
- Duelli con alleati della trama ed eventi: quest `optional`, senza taglia.
- Per i doppioni tra mod si usa la versione MinePiece; le versioni TPP/HMP sono duelli facoltativi.
- `magellan` (Void Century) non è usato: federico l'ha tolto dal catalogo.

## Da verificare in gioco

1. Che la ricompensa Command dia davvero la taglia a un giocatore senza permessi da admin (`elevate_perms`).
2. Che gli advancement `minepiece:grade_*` si sblocchino con la taglia di Crazy Piece (la mod riscrive quella di
   MinePiece ogni secondo, quindi dovrebbe funzionare).
3. Che le strutture di Void Century (`voidcentury:impeldown`, `marineford`, `dressrosa`, `wholecake`, `onigashima`,
   `egghead`, `elbaph`) siano trovabili con il task Structure.
4. Che i mob di Void Century compaiano davvero nel mondo (servono per gli archi 12 e 16-19).
5. Disposizione delle quest nello schermo (colonne: trama al centro, giornaliere a sinistra, duelli a destra).

## Prossimi passi

- Prova in gioco dei primi due archi e correzione di `arcs.py`.
- Decidere se togliere o tenere i capitoli esistenti `east_blue` e `grand_line` (gruppo "Adventures"), che usano gli
  stessi boss.
- Fase 2 (solo con l'ok di federico, tocca `build.gradle`): task e ricompense di Crazy Piece per FTB Quests.

- 2026-12-12 18:56: tolta la quest facoltativa "Il Signore della Costa" (arco 1) su richiesta di federico. Rigenerato: 254 quest. Cambia solo `cp_01_romance_dawn.snbt`; gli altri id restano uguali.

- 2026-12-12 19:00: unite in una quest Mohji, Richie e Cabaji (arco 1) e Sham, Buchi e Jango (arco 2). Nuovo parametro `weight` in `Q()`: la quest unita prende la somma di taglia e smeraldi delle quest che sostituisce. Totale: 251 quest. Cambiano solo `cp_01` e `cp_02`.

- 2026-12-12 19:02: tolta la quest facoltativa "L'Occhio di Falco" (arco 2). Totale: 250 quest. Cambia solo `cp_02`.

- 2026-12-12 19:03: unite Gin e Pearl (arco 2) in "Gin il Demone e Pearl" (weight 2). Totale: 249 quest. Cambia solo `cp_02`.

- 2026-12-12 19:06: unite Hatchan, Kuroobi e Chu (arco 2) in una quest (weight 3). Totale: 247 quest. Cambia solo `cp_02`.

- 2026-12-12 19:08: tolta la quest "Il regno di Drum" (arco 3); Wapol ora dipende da Mr. 3. Totale: 246 quest. Cambia solo `cp_03`.

- 2026-12-12 19:10: tolta la quest facoltativa "Prima sfida a Crocodile" (arco 4). Totale: 245 quest. Cambia solo `cp_04`.

- 2026-12-12 19:20: nuovo item `crazypiece:skypiea_pass` (`item/SkypieaPassItem`): porta nella dimensione `minepiece:skypiea_dimension` (arrivo al centro 0,0 sull'isola principale, piattaforma di neve a y 80 se non c'è terreno, 10 s di caduta lenta), non si consuma, usato a Skypiea riporta al punto di partenza (o allo spawn). Ricetta: piuma al centro, 4 lingotti d'oro sui lati, 4 diamanti negli angoli. Ricompensa di "La iena di Mock Town" (nuovo parametro `items` in `Q()`). Unite anche Jabra, Kaku e Nero (arco 6, weight 3). Totale: 243 quest. Cambiano `cp_05` e `cp_06`.

- 2026-12-12 19:25: arco 7: tolte "La nave fantasma" (zombie vanilla, i mob normali non spawnano) e "Niente è successo"; unite Perona, Kumacy e Ryuma (weight 2). L'arco perde la quota trama (4M). La daily dell'arco 7 usa ancora zombie e scheletri vanilla. Totale: 240 quest. Cambia solo `cp_07`.

- 2026-12-12 19:26: arco 7: Moria dà 12M (8M boss + 4M della quest zombie tolta); la daily ora chiede 30 `minepiece:pirate` ("Pirati del Triangolo Florian"). Cambia solo `cp_07`.

- 2026-12-12 19:30: arco 8: tolta la quest di Sabaody (`umpremake`, Ultimate MinePiece Remake, non è installata); le Supernove e i Pirati Heart non hanno più dipendenze, il duello con Law dipende dai Pirati Heart. La quota trama passa ai Pacifista (6M), totale arco invariato (30M). `umpremake` tolta da `structure_ids.txt`. I capitoli vecchi (basic_2, frutti_del_diavolo, frutti_del_diavolo_2, point_of_interests) usano ancora `umpremake`. Totale: 239 quest.

- 2026-12-12 19:36: arco 14: "Il paese dei samurai" ora usa un task Dimensione `voidcentury:wano` invece della struttura `minepiece:village_heian` (nuovo helper `D()` in `arcs.py`). Cambia solo `cp_14`.

- 2026-12-13 00:56: arco 5: "Le isole nel cielo" ora usa un task Bioma `minepiece:skypiea_biome` invece della struttura MMNM (nuovo helper `B()`). Cambia solo `cp_05`.

- 2026-12-13 00:56: arco 5: "Le isole nel cielo" ora usa un task Bioma `minepiece:skypiea_biome` invece della struttura MMNM (nuovo helper `BIO()`). Cambia solo `cp_05`.

- 2026-12-13 01:05: arco 5: "Le isole nel cielo" e "La città d'oro" unite in una quest che chiede di entrare nella dimensione `voidcentury:skypiea`; Kalgara e il Mantra dipendono da questa. Il Mantra resta a 2M (bounty fisso), totale arco invariato. Totale: 238 quest. Nota: lo Skypiea Pass porta ancora nella dimensione di MinePiece, non in quella di Void Century.

- 2026-12-13 01:12: lo Skypiea Pass ora porta in `voidcentury:skypiea` (cerca il terreno fino a 8 chunk dal centro, posizione in cache per server; altrimenti piattaforma di neve a 0,80,0). Tolta "La campana d'oro"; la sua quota trama passa a "Le isole nel cielo" (6M). Totale: 237 quest. Cambiano il jar e `cp_05`.

- 2026-12-13 01:40: Dressrosa, Whole Cake ed Elbaph di Void Century ora si generano anche nel mondo normale (mixin + config `voidCenturyIslands`), in mare aperto nel Nuovo Mondo, da ovest a est: Dressrosa ~X 5500, Whole Cake ~X 8500, Elbaph ~X 11500, tutte ~Z 2000. Coordinate aggiunte alle descrizioni di `dress`, `wci`, `elbaph`. Cambiano il jar e `cp_12`, `cp_13`, `cp_17`.
- 2026-12-13 01:42: sul server di federico `VoidCenturyIslandPlacement` non trovava `net.mcreator.voidcentury.o.tcld` (NoClassDefFoundError) pur con lo stesso jar 6.52. Ora le classi di Void Century si raggiungono per reflection dal class loader di Void Century; se mancano, il log dice quale loader e se `tcld.class` c'è. Da riprovare.
- 2026-12-13 01:55: il server di federico usa Void Century **6.5-fix** (`libs/MinePieceVoidCentury-ver6.5-fix-forge-1.20.1 server.jar`, nomi `uhju`/`cqli`/`nzfu`/`hos`/`qkhg`/`urpg`), non la 6.52 con cui si compila. `VoidCenturyIslandPlacement` ora prova i nomi di entrambe le build (tabella `NAMES`) e il mixin punta a `uhju.exr` e `tcld.xkdi`. Build 01:55, da riprovare sul server.
- 2026-12-13 02:45: tolte le isole nel mondo normale (mixin, `WorldgenConfig`). Dressrosa, Whole Cake ed Elbaph ora sono in tre dimensioni di Crazy Piece (`crazypiece:dressrosa`, `whole_cake`, `elbaph`) con tre pass (ricompense di Vergo, Jack di Zou, Astri di Saggezza; ricette spago/torta/arbusto + 4 oro + 4 diamanti). Quest `dress`, `wci`, `elbaph` con task Dimensione. Cambiano jar e `cp_11`, `cp_12`, `cp_13`, `cp_16`, `cp_17`.
- 2026-12-13 03:45: federico ha modificato a mano le quest in gioco e messo la sua versione in `eclipse_workplace/ftbquests/` (ora è direttamente la cartella `quests` di FTB Quests: `chapters/`, `chapter_groups.snbt`); la generazione precedente è in `ftbquests_old/quests/`. Modifiche: posizioni (x, y) di molte quest e dipendenze nuove che legano i capitoli (la prima quest di ogni capitolo dipende dal boss finale del precedente, la daily dalla prima quest, Seraphim da "Haki al massimo", tre quest del cap. 19 da Imu). Salvate in `tools/questgen/manual_edits.json` con il nuovo `extract_manual_edits.py`; `gen_quests.py` le rimette a ogni generazione e ora scrive direttamente in `<cartella quests>/chapters`. Verifica: rigenerato in una cartella di prova, identico alle sue quest (unica differenza: l'icona di Marineford scritta da FTB in forma estesa). I suoi file non sono stati toccati.
- Comando da qui in poi (da `tools/questgen`): prima `python extract_manual_edits.py entity_ids.txt structure_ids.txt ..\..\..\ftbquests`, poi `python gen_quests.py entity_ids.txt structure_ids.txt ..\..\..\ftbquests ..\..\src\main\resources ..\..\..\ftbquests\chapter_groups.snbt`.
- 2026-12-13 04:30: secondo giro di modifiche a mano di federico (vecchia versione in `ftbquests_old/`). Nei capitoli generati: due quest aggiunte da lui (Water Seven "Ship Merchant", Isola degli uomini pesce "Start of The New World" con il drago dell'End, da cui ora dipendono tre quest) e una posizione. `extract_manual_edits.py` ora tiene anche le quest aggiunte a mano (copiate così come sono in `manual_edits.json` sotto `_extra`). Rigenerato in una cartella di prova: identico ai suoi file. Gli altri capitoli (basic_3, temp, shop, point_of_interests, raids, pirates_life, nuovi frutti_mp, mine_mine_no_mi_challenges, mmnm_temp) non sono gestiti dal generatore e restano solo suoi.
