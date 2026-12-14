# Analisi Comparativa dei Sistemi di Fazione

Questo documento analizza nel dettaglio come le quattro mod presenti nella cartella (`mineminenomi_src`, `minepiece_src`, `hakminepiece_src`, `minepiecevoidcentury`) implementano il sistema delle fazioni: struttura dati, fazioni disponibili, meccaniche di gioco, bonus, progressione e strategie per unificare o sincronizzare il sistema in un pannello unico.

---

## 1. Panoramica Architetturale

| Aspetto | Mine Mine no Mi (`mineminenomi_src`) | MinePiece Base (`minepiece_src`) | HakminePiece (`hakminepiece_src`) | MinePiece Void Century (`minepiecevoidcentury`) |
| :--- | :--- | :--- | :--- | :--- |
| **Framework / Tipo** | Forge mod standalone (`xyz.pixelatedw.mineminenomi`) | Mod base MCreator (`net.mcreator.minepiece`) | Addon MCreator per `minepiece` (`net.mcreator.hakminepiece`) | Addon MCreator per `minepiece` (`net.mcreator.voidcentury`, parzialmente offuscato in `o.*`) |
| **Maturità del sistema fazioni** | **Completa e nativa**: registry dedicato, capability, world data, AI, ability system, config | **Motore di base**: fazioni via NBT (`Pirate`/`Marine`/`Revolutionary`), ciurme via Scoreboard `PlayerTeam`, logica combattimento e scaling da taglia | **Minimale**: solo selettore a 3 vie per sbloccare Marine/Revo su `minepiece` | **Molto estesa**: 4 fazioni, titoli globali di mondo, ranghi, prigione, bonus statistici e skill |
| **Dipendenze incrociate** | Nessuna (completamente indipendente) | Nessuna (è la base su cui si appoggiano HakminePiece e Void Century) | Legge/scrive `MinepieceModVariables.PlayerBounty` e NBT persistente di `minepiece` | Legge/scrive `MinepieceModVariables.PlayerBounty`, `PlayerEnergyMAX` e sincronizza `HakminepieceModVariables.organization` se presente |

---

## 2. Analisi Dettagliata per Mod

### 2.1 Mine Mine no Mi (`mineminenomi_src`)

#### Modello Dati e Salvataggio
* **Player/Entity Capability** (`data/entity/stats/IEntityStats.java`, `EntityStatsBase.java`, `EntityStatsCapability.java`):
  * `faction`: `Optional<Faction>` serializzato in NBT come stringa (`ResourceLocation`, es. `"mineminenomi:pirate"`).
  * `loyalty`: `double` (default `0.0`), limitato tra `-5.0` e `100.0` (`ModValues.MIN_LOYALTY` / `MAX_LOYALTY`).
  * `bounty`: `long` (default `0`), limitato fino a `100_000_000_000L` (`ModValues.MAX_BOUNTY`).
  * `isRogue`: `boolean` (default `false`), rende l'entità ostile a tutti.
  * `rank`: non salvato in NBT; calcolato dinamicamente da `EntityStatsBase.getRank()` in base a `faction.getRanks()` e `loyalty`.
  * **Mantenimento alla morte** (`StatsRestoreHandler.java`, `GeneralConfig.java`): mantiene la fazione (`FACTION_KEEP = true`), il `77%` della taglia (`BOUNTY_KEEP_PERCENTAGE`) e il `50%` della lealtà (`LOYALTY_KEEP_PERCENTAGE`).
* **World SavedData** (`data/world/FactionsWorldData.java`, ID `"mineminenomi-factions"`):
  * `pirateCrews`: mappa delle ciurme (`Crew` con nome, capitano, membri, Jolly Roger).
  * `issuedBounties`: mappa `UUID -> Long` delle taglie ufficialmente emesse (manifesti).

#### Fazioni Disponibili (`init/ModFactions.java`)
1. **`civilian`** (`Civilian`): Non selezionabile dal libro, nessuna taglia, nessuna lealtà, nessun rango.
2. **`pirate`** (`Pirate`): Nel libro (`PIRATE_ORDER = 1`), può ricevere taglia, niente lealtà, nessun rango.
3. **`marine`** (`Marine`): Nel libro (`MARINE_ORDER = 2`), niente taglia, usa lealtà, ranghi `MarineRank`.
4. **`bounty_hunter`** (`Bounty Hunter`): Nel libro (`BOUNTY_HUNTER_ORDER = 3`), niente taglia, usa lealtà, nessun rango.
5. **`revolutionary_army`** (`Revolutionary Army`): Nel libro (`REVOLUTIONARY_ORDER = 4`), può ricevere taglia e lealtà, ranghi `RevolutionaryRank`.
6. **`bandit`** (`Bandit`): Non nel libro, può ricevere taglia, niente lealtà, nessun rango.
7. **`world_government`** (`World Government`): Non nel libro, niente taglia, niente lealtà, nessun rango.

#### Selezione e Cambio
* **Character Creator** (`CharacterCreatorScreen.java`, `CharacterCreatorItem.java`, `CFinishCCPacket.java`): consente di scegliere tra le 4 fazioni nel libro (`pirate`, `marine`, `bounty_hunter`, `revolutionary_army`) o casuale. Consuma l'oggetto alla conferma e sblocca alberi abilità/avanzamenti.
* **Comandi**: `/change_character faction <target> <value>`, `/loyalty <amount>`, `/bounty <amount>`, `/gorogue [target]`.
* **Cambio in gioco**:
  * **Tradimento**: se `loyalty <= -5.0`, la fazione viene forzata automaticamente a `PIRATE` (`EntityStatsBase.alterLoyalty`).
  * **Ciurma / Sake Cup**: usare `SakeBottleItem` su un bersaglio con `SakeCupItem` (o bere una `SakeCup` collegata) imposta la fazione su `PIRATE` e aggiunge il giocatore alla ciurma.

#### Cosa Fanno (Meccaniche di Gioco)
* **Friendly Fire e Ostilità** (`FactionHelper.isEnemyFactions`, `FactionHandler.tryBlockingFriendlyFire`, `ModEntityPredicates`):
  * Se `FactionsConfig.DISABLE_FRIENDLY_FIRE` è attivo (default `true`), i colpi tra alleati vengono annullati:
    * **Marine / Bounty Hunter / World Government**: non possono ferirsi tra loro né ferire civili (`Villager`, `IronGolem`, `civilian`).
    * **Pirate**: non possono ferire membri della **stessa ciurma**; pirati di ciurme diverse o senza ciurma possono combattersi.
    * **Revolutionary Army**: non possono ferire altri Rivoluzionari né civili.
    * **Bandit**: non possono ferire altri Banditi.
    * **Rogue (`isRogue = true`)**: ostile a tutti.
  * Gli `IronGolem` attaccano automaticamente mob `bandit` e `pirate` (`GoalsHandler.addNewIronGolemGoals`).
* **Taglie, Manifesti e Riscossione**:
  * Solo `PIRATE`, `REVOLUTIONARY_ARMY` e `BANDIT` accumulano taglia.
  * I pacchi di manifesti (`WantedPosterPackageEntity`) cadono dal cielo periodicamente (default ogni `15` min) per chi si sposta oltre `100` blocchi.
  * **Riscossione** (`BountyHandler.redeemBounty`): solo i `Bounty Hunter` possono riscattare la taglia uccidendo il bersaglio con il relativo Wanted Poster in inventario, convertendo la taglia in Belly.
  * **`/issuebounty`**: utilizzabile da Marine con rango `CAPTAIN`+ (o permessi) pagando la differenza in Belly.
* **Ciurme** (`CCreateCrewPacket.java`): solo i `PIRATE` possono creare ciurme (massimo `50` membri, `ModValues.MAX_CREW`) e accedere al pannello Ciurma.
* **Imboscate e Mercanti**:
  * `AmbushSpawner`: spawna imboscate di Marine (`MARINE_GRUNT` e `MARINE_CAPTAIN`) contro `PIRATE`, `BANDIT`, `REVOLUTIONARY_ARMY` con taglia sufficiente.
  * `MarineTraderEntity` commercia solo con `Marine` e `Bounty Hunter`; `PirateTraderEntity` solo con `Pirate`, `Revolutionary` e `Bandit`.

#### Bonus e Abilità Sbloccate
* **Nessun modificatore diretto di statistiche** (HP, danno, velocità, armatura) legato a fazione o rango.
* **Abilità e oggetti esclusivi**: `SmallMusterAbility` (Marine `LIEUTENANT`, 15 lealtà), `MusterAbility` (Marine `CAPTAIN`, 25 lealtà), `CommandAbility` (Marine `CAPTAIN` / Revolutionary `COMMANDER`), `GoldDenDenMushiItem` (Buster Call, Marine `ADMIRAL`, 70 lealtà).

#### Progressione
* **Ranghi Marine (`MarineRank.java`)**: `CHORE_BOY` (`0`), `SEAMAN` (`5`), `PETTY_OFFICER` (`10`), `LIEUTENANT` (`15`), `COMMANDER` (`20`), `CAPTAIN` (`25`), `COMMODORE` (`40`), `VICE_ADMIRAL` (`50`), `ADMIRAL` (`70`), `FLEET_ADMIRAL` (`100`).
* **Ranghi Rivoluzionari (`RevolutionaryRank.java`)**: `MEMBER` (`0`), `OFFICER` (`30`), `COMMANDER` (`50`), `CHIEF_OF_STAFF` (`80`), `SUPREME_COMMANDER` (`100`).
* **Guadagno/Perdita Loyalty**: passivo (`+1 * mult` ogni `24000` ticks se `loyalty < 100` e `doriki >= 4000` o `loyalty <= 15`), uccisione `INotoriousTarget` (`+0.5`), uccisione alleato (`-0.5`), liberazione schiavi (`+0.5` Revo), colpire Drago Celeste (`-100.0`), furto nelle casse di fazione (`-0.25`).
* **Guadagno Taglia**: metà della taglia persa dal player ucciso, oppure `(targetDoriki / 20) * multiplier` per i mob (`250 * multiplier` per Villager).

---

### 2.2 MinePiece Base (`minepiece_src`)

#### Modello Dati e Salvataggio
* **Player Capability (`network/MinepieceModVariables.java`, `minepiece:player_variables`)**:
  * `PlayerBounty` (`double`, default `0.0`): salvata **in migliaia di Berry** (es. `30000.0` = `30.000.000` Berry; moltiplicata per `1000.0` in visualizzazione).
  * `PlayerBountyLimit` (`double`, default `10000.0`, ovvero 10M Berry): cap dinamico per giocatore che cresce uccidendo nemici forti.
  * `PlayerLevel` (`double`, default `1.0`): livello calcolato da `PlayerBounty` in `UpdateBountyProcedure`.
  * `PlayerEnergyMAX` (`double`, default `200.0`), `PlayerEnergyFormer` (`200.0`), `PlayerEnergy`.
  * `PlayerSkill1` (`double`, default `0.0`): ID del personaggio/stile/razza scelto (es. `0` = nessuno, `1` = Zoro, `4` = Rokushiki/CP9/CP0, `7` = Uomo Pesce, `10` = Gigante, `12` = Drago Celeste, `18` = Sanji).
  * **Campi Ciurma/Team**: `pirates_crew_name` (`String`), `team_captain` (`boolean`), `team_captain_name` (`String`, nome del team Scoreboard), `PlayerTeamBehaviorMode` (`1.0` Aggressivo, `0.0` Neutrale, `-1.0` Amichevole), `friend_num_keep` (`double`).
* **Entity Persistent NBT (`entity.getPersistentData()`)**:
  * `"Pirate"` (`double`): `0.0` = non pirata; valore > 0 = ID della ciurma/fazione pirata (es. `10.0` = Cappello di Paglia & Heart Pirates).
  * `"Marine"` (`boolean`): `true` = Marina / Governo Mondiale.
  * `"Revolutionary"` (`boolean`): `true` = Armata Rivoluzionaria.
  * `"Raider"` (`boolean`): nemico raid che ignora la pace di fazione.
  * `"friend_num"` (`double`): valori uguali non nulli impediscono danni/targeting tra entità.
* **Scoreboard Vanilla**: le ciurme dei giocatori usano `PlayerTeam` (`allowFriendlyFire = false`).
* **GameRules**: `minepiecePVP` (`true`), `minepieceBountyMultiplier` (`5`), `minepieceCrewBountyLimit` (`30` * 100k = 3B), `minepiecePlayerBountyLimit` (`50` * 100k = 5B Berry cap).

#### Fazioni, Gruppi e Tag
* **Per i Giocatori (`PlayerSetProfessionProcedure.java`)**: `minepiece` base **non ha un selettore di fazione**; al respawn/selezione skill imposta sempre `"Marine" = false`, `"Revolutionary" = false` e `"Pirate" = 10.0` se `PlayerSkill1 != 0.0` (altrimenti `0.0` = civile).
* **Per gli NPC**:
  * `SetTagPirateProcedure.java`: assegna ID numerici per distinguere le ciurme (`1.0` generici, `2.0` Alvida/Buggy, `6.0` Arlong/Hody, `10.0` Cappello di Paglia/Heart, `84.0` Barbabianca, `88.0` Big Mom, `96.0` Barbanera, `110.0` Kaido, `359.0` Cross Guild/Warlords, `489.0` Shanks, `648.0` Roger, `948.0` Kuja, ecc.). Alcuni Flotta dei 7 (`Moria`, `Mihawk`, `Crocodile`, `Boa Hancock`) ricevono anche `"Marine" = true`.
  * `SetTagMarineProcedure.java`: imposta `"Marine" = true` (Marine, Ammiragli, Garp, Sengoku, Cavalieri degli Dei, Flotta dei 7).
  * `SetTagRevolutionaryProcedure.java`: imposta `"Revolutionary" = true` (`Kuma` riceve sia `Revolutionary` che `Marine`).
* **Entity Type Tags (`data/minepiece/tags/entity_types/*.json`)**: `minepiece:group_1` (85 entità protagoniste/alleate), `group_2..8` (sottogruppi rivali/alleati), `minepiece:celestial_dragons` (`charlos`), `minepiece:chivalry` (varianti di Sanji).

#### Selezione e Gestione Ciurma
* **Skill/Personaggio**: `SKILL_SELECTOR` (`SelectTechniqueScreen`) sceglie `PlayerSkill1` (incluso `12.0` per Drago Celeste) e chiama `PlayerSetProfessionProcedure`.
* **Ciurma Pirata (Tasto `P` -> `KeyPOnKeyPressedProcedure`)**:
  * Se il giocatore non ha un team Scoreboard, apre `GUIPiratesSettingScreen` per fondare una ciurma (`PirateFlagDecisionProcedure` crea il `PlayerTeam` e consegna `minepiece:pirate_flag`).
  * Se ha già una ciurma, apre `GUIPiratesSetting2Screen` per cambiare modalità comportamento (`Aggressive`/`Neutral`/`Friendly`), impartire ordini (`Convene`, `Standby`, `Attack`), reclutare altri giocatori/NPC (`GUIPirateRecruitScreen`) o ispezionare i membri (`GUIPiratesMemberSettingScreen`).
* **Comandi**: `/minepiece0 setTeamname <nome>`, `/minepiece0 get flag`, `/minepiece bounty set|add|limit|query <target> [<amount>]` (converte `amount / 1000.0`).

#### Cosa Fanno (Logica di Combattimento e Friendly Fire)
* **Motore centrale (`LogicAttackProcedure.java`, `LogicAttackTargetStartProcedure.java`)**:
  * Risolve `OWNER_UUID` fino a 100 livelli per proiettili/evocazioni.
  * Blocca danni/targeting se `friend_num` coincide o se appartengono allo stesso `PlayerTeam` Scoreboard.
  * **`minepiece:group_1`**: i mob in questo tag **non vengono mai targettati dai giocatori e non attaccano mai i giocatori** (motivo per cui `hakminepiece` e `voidcentury` hanno dovuto aggiungere procedure tick apposite per farli attaccare ai Marine!).
  * **Regole di fazione NPC**:
    * `Marine`: non attacca `Marine`, `Animal`, `Villager`, né giocatori con `PlayerSkill1 == 0.0`; attacca `Pirate != 0` e `Revolutionary`.
    * `Revolutionary`: non attacca `Revolutionary`, `Animal`, `Villager`; attacca `Marine` e `Pirate != 0`.
    * `Pirate != 0`: non attacca chi ha lo stesso ID `Pirate` (quindi un giocatore con `Pirate = 10.0` è alleato di Cappello di Paglia e Heart Pirates!); attacca altri ID `Pirate`, `Marine` e `Revolutionary`.
  * **Draghi Celesti (`PlayerSkill1 == 12.0` o `minepiece:celestial_dragons`)**: i mob non li targettano; colpire Charlos evoca fino a 32 Marine + 1 Ammiraglio (`CallAdmiralProcedure`).

#### Bonus e Progressione (`PlayerPhysicalAbilityProcedure.java`, `WhenRespawnProcedure.java`, `WhenEntityDieProcedure.java`)
* **Bonus passivi da `PlayerLevel` (derivato da `PlayerBounty`, se `PlayerSkill1 != 0`)**:
  * **Max Energy**: `min(4000, PlayerEnergyFormer * round((2 + PlayerLevel) / 1.1))` (Goro Goro forza almeno `20000`).
  * **Energy Regen**: `1 + round(((2 + min(PlayerLevel, 19)) / 1.1) * 0.2)` per tick.
  * **Buff automatici**: Speed (in sprint, fino a lv 15, raddoppiata in Zoan), Jump Boost (fino a lv 6), Strength (fino a lv 34, +20% per Fishman), Resistance (fino a lv 3), Health Boost (fino a lv 9, +5 per Kaido), Armor (fino a 30), Toughness (fino a 30), Knockback Resistance (`level2 * 0.1`).
* **Formula Guadagno Taglia (`WhenEntityDieProcedure.java`)**: calcolata su Forza, Resistenza, Danno d'Attacco, MaxHP, Armatura, Toughness, Haki Armamento/Osservazione dell'entità uccisa × `5 * minepieceBountyMultiplier`, divisa per `0.5` se membro di ciurma non capitano (o per quota danno in PvP). Aumenta dinamicamente `PlayerBountyLimit` e viene cappata da `minepiecePlayerBountyLimit * 100_000` (5B di default).
* **Soglie Avanzamenti (`UpdateBountyProcedure.java`)**: `30M`, `100M`, `300M`, `400M`, `500M`, `1.5B`, `3B` Berry (sbloccano skill specifiche e varianti outfit di Zoro/Rokushiki).

---

### 2.3 HakminePiece (`hakminepiece_src`)

#### Modello Dati e Salvataggio
* **Player Capability (`HakminepieceModVariables.java`, `hakminepiece:player_variables`)**:
  * `public double organization = 0.0d;` (unico campo legato alle fazioni, persistente alla morte tramite `clonePlayer`).
* **Entity Persistent NBT**: scrive `"Pirate"` (`double`), `"Marine"` (`boolean`), `"Revolutionary"` (`boolean`) per `minepiece`.
* **Taglia**: legge/scrive `PlayerBounty` dalla capability di `minepiece`.

#### Fazioni Disponibili e Selezione
1. **Pirate** (`0.0`): `Pirate = 10.0`, `Marine = false`, `Revolutionary = false`.
2. **Marine** (`1.0`): `Pirate = 0.0`, `Marine = true`, `Revolutionary = false` (*bug noto*: `SelectMarineProcedure.java` imposta erroneamente `Revolutionary = true`, corretto poi da `OrganizationSetProcedure` al respawn).
3. **Revolutionary Army** (`2.0`): `Pirate = 0.0`, `Marine = false`, `Revolutionary = true`.
* **Selezione**: `OrganizationChangerItem` apre `GUIOrganizationSelectScreen` (3 pulsanti). `PlayerRespawnProcedure` riapplica `OrganizationSetProcedure` dopo 1 tick (sovrascrivendo il reset di `minepiece`!).

#### Cosa Fanno, Bonus e Progressione
* **Ostilità AI (`AISelectMarineProcedure.java`)**: se un giocatore è `Marine` (`1.0`) in Survival/Adventure, tutti i mob in `minepiece:group_1` entro `15` blocchi senza bersaglio lo attaccano.
* **Bonus e Progressione di fazione**: **Nessuno**. Le soglie di `PlayerBounty` in `hakminepiece` servono solo per outfit di personaggi (`Teach`, `Sanji`, `Shanks`) e Gear 5 (`>= 3B` / `3000000.0`).

---

### 2.4 MinePiece Void Century (`minepiecevoidcentury`)

#### Modello Dati e Salvataggio
* **NBT Persisted (`PlayerPersisted`)**: `voidcentury_organization` (`-1.0`..`3.0`), `voidcentury_influence`, `voidcentury_liberation`, `voidcentury_covenant` (`0`–`3`), `voidcentury_prefix_choice`, `voidcentury_prison`.
* **Sync con `minepiece` e `hakminepiece`**: aggiorna `Pirate`/`Marine`/`Revolutionary` su `minepiece` (`mpu.ukeq()`) e sincronizza `HakminepieceModVariables.organization` (`owvx.java`). Usa `PlayerBounty * 1000.0` (`bae.lie()`).
* **World SavedData (`voidcentury_titles`)**: salva `fleet_admiral`, fino a `7` `warlords` (con taglia congelata) e `abolished`.

#### Fazioni Disponibili (`o/ihiu.java`, `o/iln.java`)
1. **Pirates** (`0.0`)
2. **Marines** (`1.0`)
3. **Revolutionary Army** (`2.0`)
4. **Celestial Dragons** (`3.0`)

#### Selezione e Cambio
* `voidcentury:organization_changer` apre la GUI `fso` a 4 schede. Abbandonare `MARINE` revoca `Fleet Admiral`; abbandonare `PIRATE` revoca `Shichibukai`; i Draghi Celesti deposti passano a `Pirate`.

#### Cosa Fanno (Meccaniche di Gioco)
* **Marines**: attaccati dai mob `minepiece:group_1` entro `15` blocchi; esclusi dallo spawn cacciatori di taglie; possono arrestare i ricercati a **Impel Down** (Livello 4 `< 200M`, Livello 5 `>= 200M` con esecuzione a Marineford, guadagnando il `10%` della taglia); possono diventare **Grand'Ammiraglio** sfidando Akainu o il detentore in duello PvP (oggetto `Fleet Admiral Orders` per evocazioni, Buster Call, abolizione Flotta dei 7).
* **Pirates**: possono diventare **Shichibukai** (taglia congelata, non possono attaccare `voidcentury:marine_forces`).
* **Celestial Dragons (`3.0`)**: immuni ad attacchi/targeting di mob Pirati e Marine (eccetto `voidcentury:yonko` e raid); possono requisire squadre di Marine/CP9/Ammiragli/Cavalieri degli Dei mirando a Pirati/Rivoluzionari entro `64` blocchi; i comandi `/minepiece bounty add/set` vengono convertiti in Influenza.
* **Cacciatori di Taglie NPC (`ofw.java`)**: da `30M` Berry in su attaccano i ricercati con squadre scalate fino agli Ammiragli.

#### Bonus e Progressione
* **Max Energy dai ranghi**: `+5.000` (`joyboy`, `admiral`, `new_regime_mastermind`, `gorosei`), `+10.000` (`davy_jones`, `fleet_admiral`, `new_regime_king`, `imu`).
* **Scaling Statistiche e Danno da Taglia (`o/pfc.java`)**: ogni `10B` Berry aggiunge Forza (`amplifier = i*3`), `HEALTH_BOOST`, `+5.0 * i` Max Health, `+2.0 * i` Armor Toughness; tra `5B` e `30B` scala fino a **+30% danno inflitto** e **-50% danno subito**.
* **Equipaggiamenti e Skill**: i ranghi Celesti sbloccano set armatura + Frutto del Diavolo/skill casuale; i ranghi Rivoluzionari sbloccano skill (`koala`, `hack`, `mera`, `sabo`).
* **Ranghi**:
  * **Pirate** (Taglia + Raid): `worst_generation` (`100M`), `warlord_of_the_sea` (`1B`), `yonko` (`3B` + `onigashima_1`), `pirate_king` (`5B` + `special_3`), `joyboy` (`20B`), `davy_jones` (`30B`).
  * **Marine** (Taglia + Raid): da `seaman_recruit` (`0`) a `admiral` (`3B`) e `fleet_admiral` (`5B` + `minepiece:battle_raid_new_world_20`).
  * **Revolutionary** (Taglia **o** Liberazione + Raid): `officer` (`100M` o `100` Lib), `deputy_commander` (`500M` o `400`), `army_commander` (`1B` o `1000`), `chief_of_staff` (`3B`), `supreme_commander` (`5B` + raid), `new_regime_mastermind` (`20B`), `new_regime_king` (`30B`).
  * **Celestial Dragon** (Influenza + udienza Mary Geoise): `cp9` (`100`), `cp0` (`400`), `commander_in_chief` (`1000`), `gods_knights` (`2500`), `gorosei` (`6000`), `imu` (`15000`).
  * **Cap Taglia 5B+**: sbloccare un rango 5B porta `minepiecePlayerBountyLimit` a `500` (`50B` Berry).

---

## 3. Tabella Comparativa delle Differenze

| Caratteristica | Mine Mine no Mi | MinePiece Base | HakminePiece | MinePiece Void Century |
| :--- | :--- | :--- | :--- | :--- |
| **Fazioni giocabili** | 4 in UI (`Pirate`, `Marine`, `Bounty Hunter`, `Revolutionary`) + 3 via comando | Solo `Pirate` (`10.0`) o nessuna (`0.0`), più `PlayerSkill1 == 12` (Celeste) | 3 (`Pirate`, `Marine`, `Revolutionary`) | 4 (`Pirates`, `Marines`, `Revolutionary`, `Celestial Dragons`) |
| **Storage principale** | `IEntityStats` (`ResourceLocation`) | `MinepieceModVariables` + NBT (`Pirate`/`Marine`/`Revolutionary`) | `HakminepieceModVariables.organization` + NBT `minepiece` | `PlayerPersisted` (`voidcentury_organization`) + `voidcentury_titles` |
| **Friendly Fire** | Nativo completo (`FactionHelper`) | Nativo (`LogicAttackProcedure`: `friend_num`, `PlayerTeam`, `Pirate` ID, `Marine`, `Revo`, `group_1..8`) | Nessuno (usa `minepiece`) | Parziale (Shichibukai vs Marine; mob vs Celesti) + `minepiece` |
| **Sistema Ranghi** | `MarineRank` (10) e `RevolutionaryRank` (5) | Nessuno (solo `PlayerLevel` e `grade_30_m..3000_m` da taglia) | Assente | Completo per tutte e 4 le fazioni |
| **Metrica di avanzamento** | `Loyalty` (`-5..100`) e `Bounty` | `PlayerBounty` (formula su stats/Haki del mob ucciso) -> `PlayerLevel` | Nessuna per fazione | `Bounty`, `Liberation`, `Influence` + Raid |
| **Bonus statistici diretti** | Nessuno (solo abilità/comandi di fazione) | **Sì (massicci)**: Max Energy, Regen, Speed, Jump, Strength, Resistance, HP, Armor, Toughness da `PlayerLevel` | Nessuno | **Sì**: `+5k/+10k` Max Energy dai ranghi; +Forza/HP/Toughness e `+30% dmg / -50% dmg taken` da Taglia |
| **Ciurme** | `Crew` in `FactionsWorldData` (max 50, Jolly Roger, Sake Cup) | Scoreboard `PlayerTeam` (`PirateFlagItem`, comportamenti, ordini agli NPC) | Assente | Usa/estende `minepiece` |
| **Unità di misura Taglia** | `1:1` in Belly (`long`) | Migliaia di Berry (`PlayerBounty = 30000` = `30M`) | Migliaia di Berry (`minepiece`) | Migliaia di Berry (`PlayerBounty * 1000.0`) |

---

## 4. Strategia per l'Integrazione in un Pannello Unico

### Cosa abbiamo scoperto analizzando `minepiece_src`
1. **Conflitto al Respawn**: `minepiece` esegue `PlayerSetProfessionProcedure` al respawn, che **azzera `Marine` e `Revolutionary` a `false`** e rimette `Pirate = 10.0`. `hakminepiece` e `voidcentury` lo aggirano riapplicando i propri tag dopo il respawn, ma un bridge unificato deve gestire l'ordine di esecuzione in modo pulito.
2. **ID Pirata condiviso (`10.0`)**: in `minepiece`, tutti i giocatori con `PlayerSkill1 != 0` ricevono `Pirate = 10.0`, diventando automaticamente alleati di Cappello di Paglia e Heart Pirates (`LogicAttackProcedure`), mentre `PlayerTeam` (Scoreboard) gestisce il friendly fire tra giocatori della stessa ciurma.
3. **Doppia progressione parallela**:
   * L'ecosistema **MinePiece** (`minepiece` + `voidcentury`) lega quasi tutti i **bonus statistici** (forza, vita, energia, resistenza) a `PlayerBounty` / `PlayerLevel` e ai ranghi di `voidcentury`.
   * **Mine Mine no Mi** separa nettamente `Loyalty` (ranghi Marine/Revo e relative abilità/ordini) dalla `Bounty` (solo per Pirati/Revo/Banditi, riscattabile dai Bounty Hunter).

### Come Sincronizzarli in un Pannello Unico

1. **Mappatura Unificata delle Fazioni (Tabella di Verità)**:
   * `Pirate`: `mineminenomi:pirate` <-> `organization = 0.0` <-> NBT `Pirate = 10.0, Marine = false, Revolutionary = false`.
   * `Marine`: `mineminenomi:marine` <-> `organization = 1.0` <-> NBT `Pirate = 0.0, Marine = true, Revolutionary = false`.
   * `Revolutionary`: `mineminenomi:revolutionary_army` <-> `organization = 2.0` <-> NBT `Pirate = 0.0, Marine = false, Revolutionary = true`.
   * `Celestial Dragon` (`voidcentury = 3.0`): mappare in `mineminenomi` su `world_government` (per evitare friendly fire con Marine/BH) e in `minepiece` impostare `PlayerSkill1 = 12.0` (se compatibile) o mantenere la protezione mob di `voidcentury`.
   * `Bounty Hunter` (`mineminenomi:bounty_hunter`): fazione esclusiva di `mineminenomi` (in `minepiece` lasciare `Pirate = 0.0, Marine = false, Revolutionary = false` così i Marine non lo attaccano se `PlayerSkill1 == 0.0` o gestire l'eccezione).

2. **Sincronizzazione della Taglia (Conversione 1:1000)**:
   * `mineminenomi` usa Belly `1:1` (`long`).
   * `minepiece` / `hakminepiece` / `voidcentury` usano `PlayerBounty` in **migliaia** (`1000` unità = `1.000.000` Berry).
   * **Regola di sync**: `minepiece.PlayerBounty = mineminenomi.bounty / 1000.0` (e viceversa `mineminenomi.bounty = (long)(minepiece.PlayerBounty * 1000.0)`), usando un flag anti-loop durante la sincronizzazione e facendo attenzione al cap `minepiecePlayerBountyLimit` (5B base, 50B con sblocco 5B di Void Century, 100B in Mine Mine no Mi).

3. **Unificazione della GUI / Pannello**:
   * Sostituire `GUIOrganizationSelectScreen` (`hakminepiece`), `fso` (`voidcentury`) e la scelta fazione di `CharacterCreatorScreen` (`mineminenomi`) con un **unico Pannello Fazioni** che mostri:
     * **Fazione attiva** e selettore sincronizzato su tutte e 4 le mod.
     * **Barre di Avanzamento**: `Loyalty` (`mineminenomi`), `Bounty` / `PlayerLevel` (`minepiece` + `mineminenomi`), `Liberation` / `Influence` (`voidcentury`).
     * **Ranghi & Titoli**: Rango `mineminenomi` + Rango `voidcentury` + Titoli globali (`Fleet Admiral`, `Shichibukai`, `Impel Down`).
     * **Gestione Ciurma**: collegamento diretto sia alla `Crew` di `mineminenomi` (Jolly Roger) che al `PlayerTeam` di `minepiece` (ordini NPC `Convene`/`Standby`/`Attack`).
