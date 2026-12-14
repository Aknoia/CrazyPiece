# Note per mod integrata

Una pagina per ogni mod esterna: come ci si aggancia, da quali classi, limiti noti.
Regole generali: vedi `CLAUDE.md` ("Regole per l'integrazione con mod esterne") e `docs/decisions.md`.

| Mod | Mod ID | Pagina | Package CrazyPiece |
|-----|--------|--------|--------------------|
| Mine Mine no Mi (+ addon) | `mineminenomi` | [mineminenomi.md](mineminenomi.md) | `integration/mmnm/` |
| True Prime Piece | `trueprimepiecetwo` | [trueprimepiece.md](trueprimepiece.md) | `integration/tpp/`, `mixin/tpp/` |
| MinePiece | `minepiece` | [minepiece.md](minepiece.md) | `integration/minepiece/`, `mixin/minepiece/` |
| HakMinePiece | `hakminepiece` | [hakminepiece.md](hakminepiece.md) | (solo NBT, in `stats/haki/`, `fruit/`) |
| Mine Piece Void Century (disattivata in `build.gradle`) | `voidcentury` | [voidcentury.md](voidcentury.md) (analisi sorgenti 6.5-fix) | `integration/voidcentury/`, `mixin/vanilla/RedLineBlockerMixin` |
| Altre (Valkyrien Skies, PlayerAnimator, Photon) | vedi `integration/Mods` | [other.md](other.md) | `integration/valkyrienskies/`, `integration/photon/`, `mixin/...` |

Per aggiungere una mod nuova:
1. costante in `integration/Mods`;
2. package `integration/<mod>/` con le classi che la toccano (chiamate solo dopo `Mods.isLoaded`);
3. se servono mixin: sotto-package `mixin/<mod>/` + riga in `REQUIRED_MOD` di `IntegrationMixinPlugin` + voce in `crazypiece.mixins.json`;
4. pagina in questa cartella e riga nella tabella del `CLAUDE.md`.
