# Mine Piece Void Century (`voidcentury`)

Analisi statica dei sorgenti decompilati in `../decompiled/voidcentury_src/` (cartella accanto a `CrazyPiece/`),
fatta il 2026-12-09. Riferimento, non codice da copiare.

## Stato in CrazyPiece

- **Disattivata** in `build.gradle`: riga commentata `curse.maven:mine-piece-void-century-1667984:9942016`.
  In `libs/` c'è `mine-piece-void-century-patched-5.1.jar` (mods.toml: `version="5.1"`), non dichiarato.
- Codice che la riguarda (solo NBT, advancement vanilla e costanti: nessuna classe di Void Century viene caricata,
  quindi non serve come dipendenza di compilazione):
  - `integration/voidcentury/VoidCenturyFactionSync`: legge/scrive `voidcentury_organization` in
    `ForgeData.PlayerPersisted` (0 Pirata, 1 Marina, 2 Rivoluzionario, 3 Drago Celeste). La fazione unica
    (`faction/FactionSync`) la tiene allineata e adotta i cambi fatti con l'Organization Changer; c'è la fazione
    `CELESTIAL_DRAGON` (solo con Void Century; in MMNM è `world_government`, in HakMinePiece 3 come fa Void Century).
  - Ranghi: dal 2026-12-11 non si leggono più gli advancement `voidcentury:rank/*`. Il tab Fazione mostra i ranghi
    calcolati da Crazy Piece (`faction/FactionRanks`) con i nomi e l'ordine delle catene di Void Century (Pirati
    con le sue soglie di taglia). Vedi `docs/FAZIONI.md`, sezione 14.
  - La taglia di Crazy Piece comanda: `MinePieceStatsSync.enforce` la riscrive in `PlayerBounty` ogni secondo
    (`StatsSyncHandler`), annullando le modifiche di Void Century. Vedi `docs/decisions.md` (2026-12-09).
  - Razze: `integration/voidcentury/VoidCenturyRaceSync` legge `voidcentury_race` in `ForgeData.PlayerPersisted` (chiave
    e compound verificati nei salvataggi del 2026-12-11) e cambia razza con `/voidcentury race <player> <razza>` eseguito
    dal server. Il pacchetto del loro menu non si usa: fuori dalla creativa assegna una razza a caso. Col comando non
    c'è lo spostamento sull'isola della razza, e un Gigante non può nascere Ancient Giant.
  - `mixin/vanilla/RedLineBlockerMixin` lascia generare solo la struttura `voidcentury:mariejois` nella fascia X
    della Red Line (-3000..-950).
  - `client/hud/VoidCenturyHudHider` nasconde i pannelli della battle mode. Void Century li disegna in un solo overlay insieme a
    Belly ed energia Haki, e li mostra se `PlayerBattleMode` di MinePiece è attivo sul client: il flag risulta spento solo
    mentre si disegnano gli overlay con namespace `voidcentury`, poi torna com'era (nulla va al server). Nella 6.5-fix nessun altro
    codice client di Void Century legge quel flag. Opzione client `hideVoidCenturyBattleHud`. Vale per la modalità HUD
    VOID; con BASE si vede l'HUD di MinePiece, che non viene toccato.
- Da verificare in gioco: il nome del compound (`PlayerPersisted`) che contiene `voidcentury_organization` viene da
  un'analisi precedente e da una costante in chiaro, perché nel jar 6.5 le stringhe sono cifrate.
- **Attenzione alla versione:** i sorgenti decompilati sono della **6.5-fix** (`MinePieceVoidCentury-ver6.5-fix-forge-1.20.1.jar`),
  non della 5.1 presente in `libs/`. Il changelog non ha una voce 5.1: tutto ciò che è dopo la 5.0 sta nella 6.5.
  Quanto scritto qui vale per la 6.5-fix; con la 5.1 alcune cose mancano o sono diverse.

## Come è fatto il jar

- Mod MCreator (`net.mcreator.voidcentury`), autore jvsfi, licenza All Rights Reserved. ~1100 classi Java.
- Quasi tutto il codice è **offuscato** nel package `net.mcreator.voidcentury.o` (828 classi con nomi tipo `krh`, `boq`).
  Leggibili: `VoidCenturyMod`, `client/`, `feature/`, `compat/`, `mixins/` (247 classi).
- Le **stringhe sono cifrate**: chiamate tipo `wjwx.exr(123)` leggono una tabella cifrata AES (`data/voidcentury/onepiece/t.bin`).
  Anche isole e strutture (`*.vcbp`, `onepiece/islands.json`, header `VCSF`) sono cifrate. Non sono state decifrate:
  chiavi NBT, id e nomi dei comandi vanno ricavati da altre fonti (file di lingua, guida, changelog, NBT in gioco).
- **Controllo di integrità:** il costruttore di `VoidCenturyMod` calcola un hash del proprio jar e, se non corrisponde,
  blocca il caricamento con "Void Century's jar was modified or is damaged". Un jar modificato della 6.5 non parte.
- Jar-in-jar: `com.onverse:kleidersfix` 1.0.0 (mod `kleidersfix`, solo client). Ottimizzazione per Kleiders Custom
  Renderer: tramite un launch plugin di ModLauncher (reflection + `sun.misc.Unsafe`) riscrive in **tutte** le classi
  caricate le `new Kleiders*PlayerRenderer(...)` verso una cache LRU; con CPM salta i modelli delle classi `net.mcreator.*`.
  Config `config/kleidersfix-early.properties`. Va tenuto presente se si vedono problemi di render dei giocatori.
- Fonte più affidabile per capire le funzioni: la guida dentro il jar, in chiaro:
  `assets/voidcentury/guide/features/en_us.md` (funzionalità), `guide/knowledge/en_us.json` (61 voci),
  `guide/changelog/en_us.md` (dalla 4.9.2-fix alla 6.5-fix).

## Dipendenze (mods.toml 6.5-fix)

| Mod | Tipo |
|-----|------|
| `minepiece` | **obbligatoria** (inietta nelle sue procedure) |
| `geckolib` | obbligatoria |
| `bendylib` 4.0+ | obbligatoria, solo client |
| Kleiders Custom Renderer API, playerAnimator | obbligatorie secondo la guida (non dichiarate nel toml) |
| `hakminepiece` | opzionale (ranghi organizzazione; caricata **dopo**) |
| `cosmetics_and_attachments_mod`, `aaa_particles` | opzionali |
| Pehkui, Mob Battle Music, Simple Voice Chat, Farmer's Delight | opzionali (dal changelog/guida) |

Non c'è **nessun riferimento** a Mine Mine no Mi, True Prime Piece, Better Combat né nel codice né nel changelog.

## Mixin

12 configurazioni, tutte nel package `net.mcreator.voidcentury.mixins`. Le opzionali hanno un plugin
(`OptionalModPlugin`: applica i mixin solo se la mod è nella `LoadingModList`), stessa idea del nostro
`IntegrationMixinPlugin`.

| Config | Obbligatoria | Mod controllata | Contenuto |
|--------|--------------|-----------------|-----------|
| `mixins.voidcentury.json` | **sì**, `defaultRequire: 1` | — | ~150 mixin su procedure MinePiece e vanilla |
| `.hak` | no | `hakminepiece` | 26 mixin (armament, Gear 5, volo, render) |
| `.allblue` | no | `minepiece_all_blue` | 13 |
| `.youpiece` | no | `youpieceskillz` | 21 (+ handler errori `compat/YouPieceMixinErrors`) |
| `.eureka` | no | `vs_eureka` | 4 (navi Valkyrien Skies) |
| `.demonic` / `.nodemonic` | no | `demoniclegends` (presente / **assente**) | mob doppi; corpo a più parti |
| `.kleiders` | no | `kleiders_custom_renderer` | 6, client |
| `.sodiumextras`, `.chloride`, `.dh`, `.timestop` | no | omonime | culling, Distant Horizons + Chunky, TimeStop |

`Gear2SkinMixin` esiste ma non è in nessuna config (non viene applicato). Diversi mixin hanno perso il corpo dei
metodi nella decompilazione (es. `BaseRaidContextMixin`, `BasicAttackDamageMixin`, `RacePassive*`, `DeepSeaFluidMixin`):
per quelli si sa solo il bersaglio.

### Rischio crash all'aggiornamento di MinePiece

La config principale è obbligatoria con `defaultRequire: 1`: se MinePiece rinomina o cambia la firma di queste
procedure, il gioco **crasha all'avvio**. Da controllare a ogni cambio di versione di MinePiece:
`KeyHaoshokuHakiOnKeyPressedProcedure`, `KeyTransformOnKeyPressedProcedure`, `KeyStartTechniqueOnKeyPressedProcedure`,
`KeyChangeTechniqueDevilFruitProcedure`, `KeyChangeTechniqueOnKeyPressedProcedure`, `SelectedProcedure`,
`GomuGomunoPistolProcedure`, `AttackWeakProcedure`, `StartCursedTechniqueProcedure`,
`CursedTechniqueOnPotionActiveTickProcedure`, `SkillGomuGomu/OpeOpe/Roger/Garp/Mihawk/ShanksProcedure`,
`EntityHaoshokuHaki2OnEntityTickUpdateProcedure` (`require = 1`) e, lato client, il campo
`PlayerVariables.form_haoshoku` in `KleidersRenderEventCharacterProcedure`.

### Cosa cambia di MinePiece (in breve)

- **Taglia** (`WhenEntityDieProcedure`, `UpdateBountyProcedure`, comandi `/minepiece bounty`):
  - `CrewBountyMixin`: con la gamerule `voidcenturyCrewBounty` la ciurma prende tutta la taglia del capitano a qualsiasi distanza.
  - `RaidKillBountyMixin`: salva la taglia all'inizio di `WhenEntityDieProcedure` e la **ripristina alla fine** (le kill in raid non cambiano la taglia).
  - `DeathPaidOnceMixin`: ignora una seconda "morte" della stessa entità entro 40 tick.
  - `UpdateBountyMixin`: ritmo di crescita della taglia (limiti della History Mode).
  - `MinePieceBountyInfluence/SetMixin`: per i Draghi Celesti, `/minepiece bounty add/set` diventa Influenza.
  - La taglia può superare i 5B di MinePiece (`/voidcenturybounty set limit`).
- **Raid di MinePiece** (`BaseRaid*`): lo stato globale dei raid (`MapVariables.raid_*`) diventa **per ciurma**;
  la sync globale di `MapVariables.syncData` viene annullata e i messaggi vanno solo alla ciurma. Dressrosa aggiunge
  un Doflamingo proprio.
- **Tasti e tecniche**: ciclo delle tecniche del frutto rifatto, pagine Haki, Gear 5, Haoshoku (cooldown, "Wi-Fi" di Shanks).
- **HUD**: `BaseHud*Mixin` può annullare le overlay `OverlayDefaultOverlay`, `OverlayBackGroundOverlay`,
  `Overlay1Overlay`, `OverlayKeyOverlay` di MinePiece e disegnare il proprio HUD al loro posto.
- **Mari**: `East/West/North/SouthBlue`, `GrandLine`, `NewWorldProcedure` ridefiniti con `SeaAreas`
  (rettangoli da config o da comando).

## Mondo e worldgen

È la parte che più tocca CrazyPiece.

- **Tipo di mondo "OnePiece"** (`worldgen/world_preset/onepiece.json`, aggiunto a `#minecraft:normal`):
  generatore `minecraft:noise` con `noise_settings` `voidcentury:onepiece` (min_y -128, height 448) e una density
  function propria (`voidcentury:onepiece_continents`) che legge la mappa `onepiece/map.bin` (64 blocchi per pixel):
  Red Line, Reverse Mountain, Calm Belt, quattro Blue, Grand Line, New World, isole a dimensione mappa.
  Niente ChunkGenerator o BiomeSource personalizzati.
- Solo nel tipo OnePiece (controllo `tyi.exr()`): biomi forzati a oceano (`OceanBiomeMixin`, `OnePieceBiomeFillMixin`),
  niente caverne (`OnePieceNoCarversMixin`), strutture marine di qualsiasi mod soppresse (`ShipGenerationMixin`),
  spawn sull'isola di partenza, mondo che "si avvolge" in X.
- **Anche nei mondi normali:**
  - `data/minecraft/dimension_type/overworld.json` **sostituisce** il tipo dimensione dell'overworld: `min_y -128`,
    `height 736`. Vale per tutti i mondi, e vince chi viene caricato per ultimo tra le mod che lo sovrascrivono.
  - `RedLineMixin` **spegne sempre** la Red Line di MinePiece (`FeatureRedLineFeature` restituisce `false`) e
    `RedLineGenerationMixin` disegna la Red Line di Void Century chunk per chunk (`ChunkGenerator.applyBiomeDecoration`).
    Fuori dal tipo OnePiece è una fascia X i cui limiti vengono dalla config (`redLineWidth`, `redLineTop`).
  - Biome modifier `sites.json` / `marineford.json` con `forge:any`: 15 feature (isole e luoghi) aggiunte a
    **tutti i biomi**, anche di altre mod; la posizione è decisa dal codice.
  - `ChunkFluidSpreadMixin`, `StaleTicksMixin`: ottimizzazioni sui tick dei fluidi nei chunk nuovi.
- Strutture (8, tipi e placement propri): dressrosa, egghead, elbaph, impeldown, mariejois, marineford, wholecake,
  onigashima. Isole: 71 blueprint cifrati in `data/voidcentury/islands/` (36 con nome, es. alabasta, sabaody, water_seven).
- Dimensioni proprie (tutte `minecraft:flat`): `fishman_island`, `impeldown`, `mirror_world`, `raids`, `skypiea`,
  `wano`, `zou`.

## Sistemi di gioco

Dalla guida e dalla struttura del codice (dettagli sulle fazioni in `../analisi_fazioni.md`, sezione 2.4).

- **Razze** (scelte al primo accesso): Umano, Uomo-pesce, Gigante, Lunarian, Drago Celeste, Mink, Skypiean
  (+ Tontatta, Buccaneer nella 6.5).
- **Haki**: ruota Haki (H), Armatura/Osservazione, Hardening, Auto-Dodge, Future Sight, Ryuo, Haoshoku fino al
  livello 100, scontri tra Haoshoku, gamerule "Haki Energy".
- **Frutti**: tecniche nuove per Gomu (Gear 5), Ope, Hie, Gura, zoan in forma completa, risvegli; frutti unici per
  mondo (gamerule).
- **Personaggi**: Skill Book con personaggi propri (Rocks, Mihawk, JoyBoy, Roger, Garp...), seconda pagina tecniche.
- **Organizzazioni e ranghi**: 4 catene (Marina, Pirati, Rivoluzionari, Governo mondiale) con 30 advancement
  `rank/*` assegnati da codice; Flotta dei Sette, Ammiraglio della flotta, Buster Call, Influenza per i Draghi Celesti.
  Con HakMinePiece legge/scrive `HakminepieceModVariables.organization`.
- **Raid propri** da datapack (`data/voidcentury/raids/*.json`, 11 archi, ricaricabili con `/reload`), con arene
  costruite al momento; **Storia** (`data/voidcentury/story/*.json`, 12 saghe da East Blue a Elbaph) e History Mode.
- **Economia**: valuta Belly (`/voidcenturybelly`), mercanti su ogni isola, domini (claim di chunk), taglie tra giocatori,
  poster ricercati.
- **Navi**: capsule delle 12 navi MinePiece, Log Pose, cannoni; con Eureka: Calm Belt senza vento, navi rivestite che
  si immergono, acqua tolta dallo scafo all'assemblaggio.
- **Config**: `voidcentury-common.toml`, config client, `voidcentury-compatibility.toml` (solo se ci sono YouPiece,
  All Blue o HakMinePiece: sceglie quale mod "possiede" le funzioni sovrapposte). **51 gamerule** `voidcentury*`
  (elenco in `assets/voidcentury/lang/en_us.json`, chiavi `gamerule.*`).

### Dati del giocatore

- Nessuna capability propria. NBT persistente (`getPersistentData`) con circa 300 chiavi `voidcentury_*`
  (es. `voidcentury_race`, `voidcentury_style`, `voidcentury_belly`, `voidcentury_organization`, `voidcentury_influence`).
  Il nome del compound che le contiene è cifrato: verificare con `/data get entity @s` in gioco.
- 34 `SavedData` sull'overworld (titoli, taglie, mercato, raid per ciurma, navi rivestite, aree dei mari...).
- Campi di MinePiece letti/scritti (`MinepieceModVariables.PlayerVariables`): `PlayerBounty`, `PlayerBountyOld`,
  `PlayerLevel`, `PlayerEnergy`, `PlayerEnergyMAX`, `PlayerSkill1`, `PlayerDevilFruit`, `PlayerSelectName`,
  `PlayerSelectNumber`, `UseDevilAbilities`, `team_captain`, `team_captain_name`, `pirates_crew_name`, `player_form`, ...
  e i `MapVariables.raid_*`.

### Tasti predefiniti

| Tasto | Funzione |
|-------|----------|
| H (tenere) | ruota Haki (Shift: ruota trasformazioni) |
| **Alt sinistro (tenere)** | ruota delle tecniche |
| J | abilità passiva |
| K | menù dell'addon |
| B | forma bestia completa |
| I | abilità speciale (Covenant, comando Marina) |
| U | seconda pagina/personaggio |
| frecce su/giù | nave: emergi/immergiti |

### Rete

Un solo `SimpleChannel` (protocollo `"1"`), circa 175 handler registrati da ~97 classi in `FMLCommonSetupEvent`.

## Punti di contatto e conflitti con CrazyPiece

Da verificare in gioco se Void Century viene riattivata.

1. **Alt sinistro**: è il tasto della nostra modalità battaglia (`client/input/KeyBindings`) e della ruota tecniche di
   Void Century. Conflitto di tasti, da riassegnare.
2. **Worldgen**:
   - noi sovrascriviamo `minecraft:overworld` in `noise_settings` e `density_function/overworld/continents` (~70% oceani);
     loro sovrascrivono `minecraft:overworld` in `dimension_type` (min_y -128, height 736). I file sono diversi e
     il nostro `noise_settings` (-64, 384) sta dentro il loro range, quindi in teoria convivono; il fondale resta il nostro.
   - **Red Line**: con Void Century la Red Line di MinePiece non c'è più e quella di Void Century ha limiti da config.
     La fascia fissa -3000..-950 di `RedLineBlockerMixin` potrebbe non coincidere: da controllare con
     `redLineWidth`/`redLineTop` o dal codice di `o/nbmu`.
   - Nel tipo di mondo OnePiece la nostra modifica agli oceani non serve: la forma del mondo viene dalla mappa.
3. **Taglia di MinePiece**: risolto scegliendo Crazy Piece come unica fonte (riscritta ogni secondo). Restano senza
   effetto le funzioni di Void Century che congelano o limitano la taglia (Flotta dei Sette, limite 5B). Se MinePiece
   limita `PlayerBounty` al suo tetto e la nostra taglia è più alta, i due valori si rincorrono ogni secondo:
   da controllare in gioco sopra i 5B.
4. **Fazioni**: integrata (vedi sopra). Il cambio dal nostro pannello scrive solo il valore NBT: non passa dalla logica
   di Void Century, quindi non revoca titoli come Ammiraglio della flotta o Flotta dei Sette.
5. **Raid**: loro rendono i raid di MinePiece per ciurma e hanno raid/arene propri (dimensione `voidcentury:raids`);
   noi abbiamo arena e raid propri (`arena/`). Nessun conflitto di codice diretto, ma doppioni per il giocatore.
6. **HUD**: possono sostituire le overlay di MinePiece: la nostra hotbar abilità può sovrapporsi al loro HUD.
7. **Abilità per la hotbar unificata**: le tecniche di Void Century passano dalle procedure di MinePiece (pagine
   tecniche, `KeyStartTechniqueOnKeyPressedProcedure`) e da codice offuscato con id cifrati: non c'è un registro
   di abilità usabile. Stesso limite di MinePiece/TPP (vedi `NOTE_ABILITA_MINEPIECE_TPP.md`).
8. **Classi offuscate**: niente import diretti dalle classi `o.*` (i nomi cambiano a ogni build). Agganci possibili
   solo tramite NBT, tag (`data/voidcentury/tags/entity_types/*`: `marine_forces`, `yonko`, `admirals`...) e
   procedure di MinePiece.

## Jar 6.52 per server e client (2026-12-13)

`libs/voidcentury-6.52.jar` è la build modificata usata per compilare. Due classi ricompilate (`mixins/MouseHandlerAccessor`,`mixins/EntityCounterAccessor`) hanno i nomi mojmap dei campi (`xpos`, `ypos`, `ENTITY_COUNTER`) con `remap=false`: in sviluppo vanno, in produzione il client crasha. Per server e client si usa `eclipse_workplace/voidcentury-6.52-server.jar`: identico, salvo quelle due classi prese dalla 6.5-fix (`f_91507_`, `f_91508_`, `f_19843_`).
Nella 6.52 `EntityCounterAccessor` non è elencato in `mixins.voidcentury.json` ma `PlayerBodyMixin` (config `nodemonic`) lo chiama: IllegalClassLoadError quando entra un giocatore. Nel jar per il server è stato rimesso in testa alla lista `mixins` (come nella 6.5-fix). In Eclipse la 6.52 di `libs` ha lo stesso difetto.
