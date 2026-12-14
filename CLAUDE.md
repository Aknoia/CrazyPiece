# CLAUDE.md

> Convenzione: ogni `TODO(fill)` va completato analizzando il codice esistente.
> Quando compili una sezione, rimuovi il marcatore. Non inventare: se non trovi
> l'informazione nel codice, lasciala come TODO e segnalalo.
>

## Panoramica

Mod di Minecraft che **unifica le meccaniche di più mod sotto un unico menù** e
permette di **assegnare le abilità di tutte le mod integrate a un'unica hotbar**.

- Nome mod / mod ID: **Crazy Piece** / `crazypiece`
- Versione: `1.0.1`
- Autore: Aknoia
- Licenza: All Rights Reserved
- Package base: `com.aknoia.crazypiece` (tutto il codice, mixin compresi)
- Cartella del progetto: `CrazyPiece/` (questo file sta nella cartella padre)
- Obiettivo di fondo: l'utente gestisce abilità e meccaniche di mod diverse da un
  solo punto, senza dover passare da menù e hotbar separati.
- Oltre all'unificazione, oggi la mod contiene anche funzionalità proprie
  (statistiche/bounty, raid, worldgen, protezione navi, fix e ottimizzazioni sulle
  altre mod): vedi "Stato attuale".

## Stack tecnico

- Minecraft **1.20.1**
- Forge **47.4.2**
- Java 17
- Build: Gradle 8.8 + ForgeGradle `[6.0,6.2)` + MixinGradle 0.7
- Mappings: **official** (Mojang) `1.20.1`
- Mixin in uso: **sì** — config `crazypiece.mixins.json`, refmap `crazypiece.refmap.json`, plugin
  `integration/IntegrationMixinPlugin` (applica i mixin di una mod solo se è installata)
- Lingue: `en_us`, `it_it`
- Versionamento: **non usare git** (l'utente tiene una copia di backup a parte).
- Su questa macchina **si può compilare** (permesso dell'utente del 2026-12-11; JDK 17 e dipendenze sono già in
  locale): dopo ogni modifica al codice eseguire la build con `--offline`. **Non si scarica nulla da internet** senza
  chiedere. Le prove in gioco le fa l'utente da Eclipse.

## Mod integrate

| Mod | Mod ID | Versione testata | Tipo dipendenza | Stato integrazione |
|-----|--------|------------------|-----------------|--------------------|
| MinePiece | `minepiece` | ver15 (CurseForge file 9146852) | compile-time (curse maven), opzionale a runtime | mixin + sync taglia/haki; tecniche in pannello e hotbar (da provare in gioco) |
| True Prime Piece | `trueprimepiecetwo` | CurseForge file 7214153 (versione non indicata) | compile-time (curse maven), opzionale a runtime | 14 mixin (fix/ottimizzazioni) + sync statistiche; abilità non in hotbar |
| Mine Piece Void Century | `voidcentury` | 5.1 (jar patchato in `libs/`) | **disattivata** in `build.gradle` (riga commentata); jar locale presente ma non dichiarato | solo id struttura in `RedLineBlockerMixin` |
| HakMinePiece | `hakminepiece` | Version 11 (CurseForge file 7308741) | compile-time (curse maven), opzionale a runtime | solo lettura/scrittura NBT (haki, frutti) |
| Mine Mine no Mi | `mineminenomi` | CurseForge file 9108443 (versione non indicata) | compile-time (curse maven), opzionale a runtime | integrata: skill tree, selezione personaggio, hotbar abilità |
| Blitz Utility Addon (addon di MMNM) | `blitzutility` | 0.0.6 (CurseForge file 9548110) | compile-time (curse maven), opzionale a runtime | solo scheda nella pagina Extra |
| Carta Addon (Cart's MMNM Addon, addon di MMNM) | TODO(fill) | 0.9.0 (CurseForge file 8385081) | compile-time (curse maven), opzionale a runtime | nessun riferimento nel codice |

Note:
- I due addon estendono Mine Mine no Mi: dipendono da lui e vanno trattati di conseguenza.
- "Tipo dipendenza" = obbligatoria / opzionale (soft) / via reflection / via API.
- Nessuna delle mod integrate è dichiarata in `mods.toml` (lì ci sono solo `forge` e
  `minecraft`), quindi a runtime sono tutte opzionali.
- MinePiece e True Prime Piece sono mod fatte con **MCreator**: non hanno un registro
  unico di abilità (vedi `CrazyPiece/NOTE_ABILITA_MINEPIECE_TPP.md`).
- Il mod ID di Cart's MMNM Addon non è stato trovato (jar non in cache locale): da
  verificare aprendo il jar.
- Dettagli per mod: `CrazyPiece/docs/integrations/`.
- Aggiungere qui qualsiasi nuova mod integrata, con la stessa tabella (procedura in `docs/integrations/README.md`).

### Altre mod presenti nel progetto (non nell'elenco "da unificare")

Dichiarate in `build.gradle`, usate per compatibilità, fix o come librerie:

| Mod / libreria | Ruolo | Note |
|----------------|-------|------|
| Mine Mine no Mi: Awaken Path (`mineminenomiawakenpath`) + AkumaLib | addon MMNM | curse maven |
| Mine Mine no Mi BlackBlades (`blackblades`) 1.6.0 | addon MMNM | curse maven |
| Better Combat | compatibilità armi | curse maven |
| Heartline | — | curse maven |
| Valkyrien Skies 2 (navi Eureka) | protezione navi | curse maven |
| Spark | profiling | curse maven |
| Kotlin for Forge 4.12.0 | libreria | jar locale in `libs/` |
| Pehkui | libreria | jar locale in `libs/` |
| BendyLib 4.0.0, GeckoLib 4.8, PlayerAnimator 1.0.2-rc1, Kleiders Custom Renderer API 7.4.1 | librerie | Modrinth / maven KosmX / curse maven |
| Photon | libreria | solo `compileOnly` |

## Architettura

Struttura dei package (sotto `com.aknoia.crazypiece`; mappa completa in `docs/CODEBASE_INDEX.md`,
motivazioni in `docs/decisions.md`):

```
CrazyPiece.java   entry point (registri, config, rete, handler condizionali)
arena/            arena boss e raid
client/           SOLO client: screens/ (+ skilltree/), hud/, input/, camera/, gui/, network/, skilltree/
command/          /onepiecemod e sottocomandi (sub/)
config/           config Forge
fruit/            regole sui Frutti del Diavolo tra mod
integration/      Mods (id + isLoaded), plugin mixin, un package per mod esterna (mmnm/, tpp/, minepiece/, ...)
item/  registry/  item e DeferredRegister
mixin/            mixin divisi per mod bersaglio: vanilla/, client/, tpp/, minepiece/, playeranimator/, valkyrienskies/
network/          SimpleChannel + packets/
skilltree/        modello dati skill tree (da datapack data/crazypiece/skills/)
stats/            statistiche giocatore (+ haki/)
util/
```

Concetti chiave:

- **Adapter per mod**: tutto ciò che tocca una mod esterna sta in `integration/<mod>/`. Le classi con import
  diretti (es. `MmnmAbilities`) si chiamano solo dopo `Mods.isLoaded(...)`; quelle chiamate senza controllo
  usano solo reflection/NBT (es. `MineMineNoMiBridge`).
- **Mixin**: il sotto-package indica la mod bersaglio; `IntegrationMixinPlugin` salta quelli delle mod assenti.
- **Ability registry**: TODO — oggi non esiste un modello comune; le abilità sono solo di Mine Mine no Mi
  (`integration/mmnm/AbilityInfo`, letta da NBT + reflection), senza namespace per mod.
- **Hotbar unificata**: 10 slot in `client/hud/AbilityHotbarOverlay` (salvati sul server in `PlayerStats` come ID con namespace), configurati in
  `AbilityHotbarScreen`; L-Alt attiva la modalità battaglia, 1-0/rotella selezionano, R usa l'abilità →
  `PacketUseAbility` → `MmnmAbilities.useAbility` sul server.
- **Menù unificato**: `client/screens/StatsScreen` (tasto C) con tab Stats, Haki, Skill Tree, Abilità, Info;
  lo skill tree combina nodi da datapack e stato live di Mine Mine no Mi.
- **Sincronizzazione**: pacchetti in `network/packets/`; server → client: statistiche, nodi skill tree, notifiche
  kill, reset selezione MMNM; client → server: upgrade statistica, avvio raid, uso abilità, slot hotbar (server → client al login). Gli handler client
  stanno in `client/network/ClientPacketHandlers` (mai `Minecraft` nelle classi dei pacchetti).

## Comandi

Da eseguire dentro `CrazyPiece/` (su Windows `gradlew.bat`). Su questa macchina la build si può eseguire, con
`--offline` per non scaricare nulla (`gradlew.bat build --offline`); client e server li avvia l'utente da Eclipse.

```
./gradlew build        # compila e produce il jar (con reobfJar)
./gradlew runClient    # avvia il client di sviluppo (working dir: run/)
./gradlew runServer    # avvia il server di sviluppo (--nogui)
./gradlew runData      # datagen (output in src/generated/resources, working dir: run-data/)
./gradlew test         # esegue i test (src/test/java esiste ma è vuoto)
```

- Dove stanno i jar delle mod integrate per i test: quasi tutte sono scaricate da
  Gradle via **CurseMaven** / Modrinth e deobfuscate con `fg.deobf` (versione fissata
  dal file ID in `build.gradle`). I jar locali (Kotlin for Forge, Pehkui, Void Century
  patchato) stanno in `CrazyPiece/libs/` (repository `flatDir`). `run/mods/` è vuota.
- Come testare con una sola mod presente / senza nessuna: TODO(fill). Oggi tutte le mod sono
  `implementation` in `build.gradle` e vengono caricate sempre in dev; per provarne l'assenza va commentata
  la riga corrispondente (modifica a un file di build: chiedere prima).

## Regole per l'integrazione con mod esterne

1. **Nessuna mod esterna è garantita presente.** Ogni integrazione deve degradare con eleganza: se una mod manca, la sua parte sparisce, il gioco non crasha.
2. Controllare la presenza con `ModList.get().isLoaded("<modid>")` prima di toccare classi della mod.
3. Le classi che importano codice di una mod esterna vanno **isolate nel relativo adapter** e caricate solo se la mod è presente.
4. **Non copiare codice** delle mod esterne e non modificarle: ci si aggancia solo tramite API pubbliche, eventi, capability o reflection.
5. Non rompere il comportamento originale delle mod: le loro hotbar, keybind e menù devono continuare a funzionare quando la nostra mod è presente.
6. Mod diverse possono avere abilità con lo stesso nome o lo stesso ID: gestire i conflitti con un namespace per mod.
7. Le versioni delle mod esterne sono fissate in `CrazyPiece/build.gradle` (blocco `dependencies`, file ID CurseMaven/Modrinth) e nei jar di `CrazyPiece/libs/`. Un aggiornamento di versione va testato su ogni adapter.

## Convenzioni di codice

- Java 17, indentazione 4 spazi, niente tab. Nomi classi in inglese; prefisso dei metodi mixin `crazypiece$`; membri aggiunti nei mixin con `@Unique`.
- Mod id: sempre `CrazyPiece.MODID` e le costanti di `integration/Mods`, mai stringhe letterali.
- Niente log di debug lasciati nel codice (`System.out`, dump a ogni chiamata); logger `LogUtils.getLogger()` per warn/error.
- Codice solo client isolato (`@OnlyIn(Dist.CLIENT)` o classi client separate): mai riferimenti a classi client nel codice comune.
- Registrazioni con `DeferredRegister`. Eventi sul bus giusto (mod bus vs Forge bus).
- Networking tramite `SimpleChannel`.
- Niente logica di gioco pesante nel render o nel tick client.
- Stringhe visibili all'utente in file di lingua (`en_us.json` e `it_it.json`, stesse chiavi), mai hardcoded.
  Chiavi `<categoria>.crazypiece.<area>.<nome>` (es. `gui.crazypiece.skill_tree.unlock`, `command.crazypiece.points.added`).
  Eccezione nota: `integration/mmnm/MmnmDisplayData`, ancora da localizzare.
- Encoding sorgenti: UTF-8.
- Lingua: codice, nomi e commenti in **inglese**; documenti `.md` in **italiano**.

## Cose da NON fare

- Non aggiungere dipendenze o librerie senza chiedere.
- Non cambiare versione di Minecraft, Forge o mappings.
- Non riorganizzare i package o rinominare classi pubbliche senza chiedere.
- Non toccare file di build (`build.gradle`, `gradle.properties`, `mods.toml`) senza dirlo esplicitamente.
- Non fare refactor non richiesti mentre si implementa altro.
- Non dare per scontato come funziona una mod esterna: verificare nel suo codice/jar o chiedere.

## Insidie e problemi noti

Già emersi (dal changelog):
- PlayerAnimator `bend` causava lag spike sul render delle armi in terza persona se
  BendyLib è installata (bloccato via mixin).
- True Prime Piece disegna un'immagine sullo schermo e cancella il rendering del cielo
  (bloccato via mixin).
- Alcuni mixin di Pehkui (`ScreenHandlerMixin`, `HorseScreenHandlerMixin`) sono stati
  rimossi per conflitti.
- Conflitti tra MinePiece, Mine Mine no Mi e True Prime Piece (es. più frutti
  contemporaneamente).
- Abilità di MinePiece/TPP difficili da attivare fuori dal loro sistema: sono MCreator,
  senza registro unico (vedi `NOTE_ABILITA_MINEPIECE_TPP.md`).

- Elenco completo dei bug noti (37, con priorità): `CrazyPiece/docs/BUGS.md`. I due di priorità A (statistiche
  doppie, permessi dei comandi dump) sono stati corretti il 2026-12-08.
- Classi caricate anche sul server dedicato (pacchetti, eventi comuni) non devono riferire classi client.
- Mixin verso mod opzionali: vanno nel sotto-package della mod, altrimenti il gioco crasha se la mod manca.

## Come lavorare su questo progetto

1. **Prima di scrivere codice**: leggi i file coinvolti e dimmi cosa hai capito. Per modifiche non banali proponi un piano breve e aspetta conferma.
2. **Task piccoli**: una modifica, un obiettivo. Se il task è grande, spezzalo.
3. **Segui i pattern esistenti**: prima di creare qualcosa di nuovo, cerca come è già stato fatto nel progetto (es. un altro adapter) e replicalo.
4. **Verifica**: dopo le modifiche esegui `./gradlew build` e riporta gli errori. Se non puoi eseguirlo, dillo.
5. **Segnala le incertezze** invece di indovinare, soprattutto sul comportamento delle mod esterne.
6. **Fine sessione**: aggiorna `docs/PROGRESS.md` (fatto / in corso / prossimi passi) e, se c'è stata una scelta architetturale, `docs/decisions.md`.

## Documenti di supporto

Tutti i percorsi sono relativi a `CrazyPiece/`.

- `docs/decisions.md`: registro delle decisioni architetturali e dei motivi.
- `docs/PROGRESS.md`: stato di avanzamento e prossimi passi.
- `docs/BUGS.md`: bug noti con priorità.
- `docs/integrations/<mod>.md`: note per singola mod integrata (API usate, limiti, stranezze).
- Già presenti:
  - `docs/analisi.md`: analisi statica precedente alla pulizia (percorsi e righe non più validi; vedi `BUGS.md`).
  - `docs/CODEBASE_INDEX.md`: indice dei file/classi e flussi principali.
  - `NOTE_ABILITA_MINEPIECE_TPP.md`: limiti dell'integrazione abilità di MinePiece e TPP.
  - `Changelog_crazypiece.txt`: changelog della mod.
  - `preview/`: mockup HTML della UI (skill tree, selezione personaggio).
  - `decompiled/mineminenomi_src/`: sorgenti decompilati di Mine Mine no Mi, solo come riferimento (non copiare codice).

## Stato attuale

Funzionalità già presenti (dal changelog, da verificare dopo la pulizia):
- Compatibilità Better Combat con le armi di MinePiece, HakMinePiece e Mine Mine no Mi.
- Pannello Skill Tree di Mine Mine no Mi rifatto.
- Navi Eureka (Valkyrien Skies) indistruttibili da fuoco/esplosioni salvo smontate o in creativa.
- Varie procedure di True Prime Piece disattivate o ottimizzate via mixin.
- Auto-targeting in terza persona.
- Sistema di bounty sincronizzato (perdita del 15% alla morte) e statistiche giocatore.
- Rigenerazione fuori combattimento.
- Worldgen modificato (~70% oceani), strutture escluse dalla RedLine di MinePiece.
- Item "Arena Key" (teletrasporto all'arena boss e avvio raid).
- Risoluzione conflitti tra MinePiece, Mine Mine no Mi e True Prime Piece.

In corso / pianificato:
- Pulizia e riorganizzazione del codice: **fatta il 2026-12-07, da compilare e provare in Eclipse** (vedi `docs/PROGRESS.md`).
- Correzione dei bug di `docs/BUGS.md`.
- Hotbar unificata con abilità di tutte le mod (modello comune con namespace, adapter MinePiece/TPP, salvataggio slot): vedi "Prossimi passi" in `docs/PROGRESS.md`.
