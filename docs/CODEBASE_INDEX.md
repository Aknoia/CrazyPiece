# CrazyPiece — Indice del codice

> Mappa rapida per trovare dove sta cosa. Package base: `com.aknoia.crazypiece`
> (percorsi sotto `src/main/java/com/aknoia/crazypiece/`). Aggiornato al 2026-12-07, dopo la riorganizzazione.
> Perché la struttura è così: `docs/decisions.md`. Bug noti: `docs/BUGS.md`.

## Dove cercare cosa

| Area | File | Note |
|------|------|------|
| Entry point | `CrazyPiece.java` | registri, config, rete, handler condizionali (Valkyrien Skies) |
| Mod esterne: id e presenza | `integration/Mods.java` | usare sempre `Mods.isLoaded(Mods.X)` |
| Mixin condizionali | `integration/IntegrationMixinPlugin.java` + `resources/crazypiece.mixins.json` | sotto-package di `mixin/` = mod bersaglio |
| Mine Mine no Mi | `integration/mmnm/` | `MineMineNoMiBridge` (reflection), `MmnmAbilities` (API diretta), modello abilità hotbar (`AbilityInfo`, `AbilityEntry`, `AbilityStats`, `MMNMUtils`) |
| True Prime Piece | `integration/tpp/`, `mixin/tpp/` | tick giocatore sostituito, procedure disattivate, sync statistiche |
| MinePiece | `integration/minepiece/`, `mixin/minepiece/` | sync taglia (riscritta ogni secondo da `StatsSyncHandler`), knockback, animazione morte |
| Valkyrien Skies / Photon / PlayerAnimator | `integration/valkyrienskies/`, `integration/photon/`, `mixin/valkyrienskies/`, `mixin/playeranimator/` | |
| Statistiche giocatore | `stats/PlayerStats.java`, `stats/PlayerStatsConfigs.java` (bilanciamento), `stats/PlayerStatsProvider.java` (capability) | |
| Applicazione statistiche | `stats/StatsSyncHandler.java` (`applyStats`, `updateAndSync`), `StatAttributes`, `CombatStatsEvents`, `PassiveBuffLimiter`, `OutOfCombatRegen`, `KillRewardHandler` | VIT/STR come attributi (`StatAttributes`), AGI/DEF in combattimento (`CombatStatsEvents`) |
| Haki | `stats/haki/HakiHelper.java`, `HakiType.java` | |
| Skill tree (dati) | `skilltree/` | nodi da `data/crazypiece/skills/<albero>/*.json`, caricati da `SkillNodeReloadListener`, inviati ai client da `SkillTreeDataEvents` |
| Skill tree (client) | `client/skilltree/ClientSkillCache.java`, `client/screens/SkillTreeScreen.java` + `client/screens/skilltree/` | schermata = coordinatore; pagine e componenti separati |
| Hotbar unificata | `client/hud/AbilityHotbarOverlay.java` (stato + render), `client/input/AbilityBarInput.java` (tasti/rotella), `client/screens/AbilityHotbarScreen.java` (configurazione) | uso abilità → `PacketUseAbility` → `MmnmAbilities.useAbility` o `TppAbilities.useAbility` |
| Menù principale | `client/screens/StatsScreen.java` (tasto C) | tab: Stats, Haki, Skill Tree, Abilità, Info |
| Tasti | `client/input/KeyBindings.java`, `AbilityKeyContext.java` | |
| Mira in terza persona | `client/camera/ThirdPersonTargeting.java`, `mixin/client/CrosshairMixin`, `MinecraftAttackMixin` | |
| Helper grafici | `client/gui/` (`GuiDraw`, `HitBox`, `FlatButton`, `ScrollPanel`, `UiColors`, `UiSounds`) | |
| Rete | `network/ModNetwork.java`, `network/packets/` | handler client in `client/network/ClientPacketHandlers` |
| Comandi `/onepiecemod` | `command/ModCommands.java`, `command/CommandUtils.java`, `command/sub/` | |
| Arena boss / raid | `arena/` (`ArenaLayout` = coordinate e dimensione, `ArenaManager`, `ArenaBuilder`, `ArenaProtection`, `ArenaRepair`, `RaidType`), `item/ArenaKeyItem.java` | |
| Frutti del Diavolo tra mod | `fruit/FruitExclusivityHandler.java` (un solo frutto), `fruit/VoidFruitHandler.java` | |
| Moltiplicatori dei guadagni (haki exp, taglia, XP, TP) | `stats/ProgressionMultipliers`, `command/sub/MultiplierCommand`, `integration/mmnm/MmnmHakiExpMultiplier`, `mixin/minepiece/GainHakiExpProcedureMixin` | `/onepiecemod multiplier` |
| Fazione unica tra mod | `faction/UnifiedFaction.java`, `faction/FactionSync.java`, adapter `integration/minepiece/MinePieceFactionSync`, `integration/hakminepiece/HakMinePieceFactionSync`, `integration/voidcentury/VoidCenturyFactionSync`, `MineMineNoMiBridge.setFaction`; pannello: tab Fazione di `client/screens/StatsScreen`, `PacketSetFaction` | funzionamento in `docs/FAZIONI.md`, analisi in `docs/analisi_fazioni.md` |
| Lealtà e ranghi di fazione | `faction/FactionLoyalty` (regole), `faction/FactionTargets` (NPC pirata/Marina/rivoluzionario, tag `data/crazypiece/tags/entity_types/`), `faction/FactionRanks` (catene con i nomi di Void Century), `integration/mmnm/MmnmLoyaltyBlocker`, comando `command/sub/LoyaltyCommand`; mostrati nel tab Fazione | `docs/FAZIONI.md`, sezioni 13–14 |
| Quest FTB Quests "uccidi una versione qualsiasi" | `quest/QuestKillAdvancements` (revoca gli advancement nascosti `crazypiece:quest/kill_*`), tag e advancement generati in `data/crazypiece/tags/entity_types/quest/` e `data/crazypiece/advancements/quest/` da `tools/questgen/` | `docs/questline_progress.md` |
| Dressrosa, Whole Cake ed Elbaph di Void Century in dimensioni proprie, con i loro pass | `integration/voidcentury/VoidCenturyIslands.java`, `integration/voidcentury/VoidCenturyIslandFeature.java`, `registry/ModFeatures.java`, `item/DimensionPassItem.java`, dati in `data/crazypiece/dimension*/` e `worldgen/` | `docs/PROGRESS.md` (2026-12-13) |
| Skypiea Pass (viaggio nella dimensione Skypiea di Void Century e ritorno) | `item/SkypieaPassItem.java`, ricetta `data/crazypiece/recipes/skypiea_pass.json` | `docs/questline_progress.md` |
| Registri | `registry/ModItems.java`, `registry/ModCreativeTabs.java` | |
| Config | `config/CrazyConfig.java` | config CLIENT |
| Testi | `resources/assets/crazypiece/lang/en_us.json`, `it_it.json` | chiavi `gui.*`, `message.*`, `command.*`, `stat.*`, `haki.*`, `raid.*` |

## Struttura

```text
com.aknoia.crazypiece/
├── CrazyPiece.java
├── arena/            arena boss e raid
├── client/
│   ├── camera/       mira in terza persona
│   ├── gui/          helper grafici condivisi
│   ├── hud/          overlay hotbar abilità
│   ├── input/        keybinding e input hotbar
│   ├── network/      handler client dei pacchetti
│   ├── screens/      schermate (+ skilltree/ = pezzi della SkillTreeScreen)
│   └── skilltree/    cache client dei nodi
├── command/          /onepiecemod (+ sub/)
├── config/
├── faction/          fazione unica sincronizzata tra MMNM, HakMinePiece, MinePiece, Void Century
├── fruit/
├── integration/      Mods, plugin mixin, un package per mod esterna
├── item/
├── mixin/            client/ minepiece/ playeranimator/ tpp/ valkyrienskies/ vanilla/
├── network/          canale + packets/
├── registry/
├── skilltree/        modello dati skill tree (datapack)
├── stats/            statistiche (+ haki/)
└── util/            CrazyUtils, CapabilityNbt (NBT delle capability senza salvare tutto il giocatore)
```

## Flussi principali

- **Uso di un'abilità dalla hotbar**: tasto R (`AbilityBarInput`) → controllo cooldown client
  (`MmnmAbilities.isOnCooldown`) → `PacketUseAbility(id)` → server: `MmnmAbilities.useAbility` (solo abilità sbloccate;
  se non è equipaggiata in MMNM viene equipaggiata in uno slot riservato 70-79). Gli ID `tpp:` vanno invece a
  `TppAbilities.useAbility`, che controlla maestria, mossa in corso e cooldown solo sul server.
- **Cooldown nella hotbar**: `AbilityHotbarOverlay.render` → `MmnmAbilities.getCooldownTicks` (legge il
  `CooldownComponent` dell'istanza equipaggiata sul client, sincronizzata da MMNM) → secondi restanti sullo slot. Per TPP: `PacketSyncCooldown` →
  `client/hud/ClientCooldowns`. Per MinePiece: `MinePieceAbilities.getCooldownTicks` (effetti sul client).
- **Tecniche MinePiece**: apertura della schermata hotbar → `PacketRequestTechniques` → `MinePieceAbilities.sendTechniques` →
  `PacketSyncTechniques` → `MinePieceAbilityProvider`. Uso: R → `PacketUseAbility` (ID `minepiece:`) →
  `MinePieceAbilities.useAbility` → `PacketTechniqueKey`; rilascio di R → `PacketReleaseAbility`.
- **Scudo della guardia**: `client/hud/GuardIndicator` (overlay sopra il crosshair, solo nella nostra battle mode) ->
  `MinePieceAbilities.getGuard` (effetti di MinePiece sul client). La guardia la avvia MinePiece quando ci si accovaccia;
  per chi non ha personaggio o frutto MinePiece: `AbilityHotbarOverlay.toggle` -> `PacketBattleMode` -> `MinePieceAbilities.guardWithoutCharacter`.
- **Stile condiviso**: `SetPlayerDetailsEvent` di MMNM -> `MmnmStyleLink` -> `TppStyle`, `MinePieceStyle`, `VoidCenturyStyle` (corrispondenze in `SharedStyle`).
- **Tab Haki**: `HakiScreen` -> `PacketRequestHaki` (ogni secondo) -> `MinePieceHakiProgress` (`MmnmHakiProgress` solo senza MinePiece) -> `PacketSyncHaki`.
- **Haki unico**: `integration/mmnm/MmnmHakiLink` (sblocchi, haki exp e haki attivo di MMNM dal livello MinePiece), usato da
  `mixin/mmnm/AbilityCoreMixin` e `mixin/mmnm/HakiHelperMixin`; haki avanzati in `integration/voidcentury/VoidCenturyHaki`.
- **Salvataggio della hotbar**: `AbilityHotbarScreen` → `AbilityHotbarOverlay.setSlot/clearSlot` →
  `PacketSetHotbarSlot` → server: `PlayerStats.setHotbarSlot` (NBT `AbilityHotbar`). Al login
  `StatsSyncHandler` → `PacketSyncHotbar` → `AbilityHotbarOverlay.loadSaved`; gli slot si ricostruiscono dalle abilità
  sbloccate (riprova ogni secondo per 30 s, oppure all'apertura della schermata hotbar). All'uscita dal server si svuotano.
- **Statistiche**: login/respawn/comandi/pacchetto upgrade → `StatsSyncHandler.applyStats` (attributi + sync verso
  MinePiece/TPP/MMNM) → `PacketSyncStats` → `ClientPacketHandlers.handleSyncStats`.
- **Skill tree**: `/reload` o ingresso → `SkillTreeDataEvents.onDatapackSync` → `PacketSyncSkillNodes` →
  `ClientSkillCache.updateFromSync` → `SkillTreeScreen.buildSkillTrees()`; lo stato sblocco arriva live da MMNM.
