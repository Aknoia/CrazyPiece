# MinePiece (`minepiece`)

Mod MCreator. Abilità gestite da `SkillSelectorItem`, variabili `MinepieceModVariables.PlayerVariables`
e pacchetti di keybind (vedi `NOTE_ABILITA_MINEPIECE_TPP.md`).

## Come ci si aggancia
- **Mixin** (`mixin/minepiece/`): `KnockbackProcedure` (knockback dimezzato), `PlayAnimationEntity2Procedure`
  (niente animazione di morte quando si subisce danno).
- **`MinePieceStatsSync`** (reflection): scrive `PlayerBounty` (in migliaia).
- **`MinePieceFactionSync`** (NBT + reflection): tag di fazione in `ForgeData` (`Pirate` double = id ciurma,
  `Marine`/`Revolutionary` boolean; controllati in un salvataggio di prova) e `PlayerSkill1` (personaggio scelto).
  MinePiece li azzera al respawn: `faction/FactionSync` li riscrive entro un secondo.
- Attributi `minepiece:armament_haki_level`, `minepiece:observation_haki_level` letti da `stats/haki/HakiHelper`.
- Effetto `minepiece:devil_fruit_user` (chi ha un frutto); item `minepiece:item_devil_fruit` = frutto del vuoto
  (`fruit/VoidFruitHandler` rimuove i poteri delle altre mod).

## Uso delle tecniche
- In MinePiece: `KeyChangeTechniqueOnKeyPressedProcedure` seleziona la prossima tecnica utilizzabile (`PlayerSelectNumber`,
  0-30) in base a personaggio (`PlayerSkill1`), frutto, arma e avanzamenti; `KeyStartTechniqueOnKeyPressedProcedure`
  la avvia; `PRESS_Z` (dati persistenti) dice se il tasto è premuto.
- **`MinePieceAbilities`** (import diretti) usa le stesse procedure: con `noChangeTechnique = true` la selezione parte dal
  numero scritto in `PlayerSelectNumber`. Per la lista prova i numeri in ordine e poi rimette la selezione di prima.
- Gli sblocchi sono noti solo al server: `PacketRequestTechniques` → `PacketSyncTechniques` → `MinePieceAbilityProvider`.
- ID: `minepiece:style_<personaggio>/<numero>` oppure `minepiece:<item del frutto>/<numero>`.
- MinePiece esegue il suo tasto anche sul client: lo fa `PacketTechniqueKey`, inviato dopo la selezione e prima dell'avvio.
- Cooldown: effetti `cooldown_time_combat` (tecniche fisiche) e `cooldown_time` (le altre), non per singola tecnica.

## Limiti
- Dopo l'uso la tecnica resta selezionata anche in MinePiece.
- Energia: `MinePieceAbilities.getEnergy` legge `PlayerEnergy` / `PlayerEnergyMAX` sul client (MinePiece le sincronizza
  ogni 10 tick). In creativa MinePiece non la scala.
- Modalità battaglia di MinePiece: se è spenta, `MinePieceAbilities.lendBattleMode` la accende all'uso di una tecnica e
  la spegne quando la tecnica è finita (almeno 40 tick). Accenderla solo all'avvio non bastava (prova dell'utente):
  Void Century (6.5) può rimandare l'avvio di alcuni tick (mixin su `StartCursedTechniqueProcedure`). Causa probabile,
  non confermata. Nel frattempo si vede l'overlay di MinePiece.
- Nessuna icona: nella hotbar ci sono due lettere del nome.
- Ogni lista fa inviare a MinePiece una ventina di pacchetti di sincronizzazione: richieste limitate a una ogni 10 tick.
- I nomi sono nella lingua del server.
