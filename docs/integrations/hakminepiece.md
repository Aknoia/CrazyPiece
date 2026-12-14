# HakMinePiece (`hakminepiece`)

Nessun import diretto e nessun mixin: solo lettura/scrittura NBT di `ForgeCaps."hakminepiece:player_variables"`.

- `stats/haki/HakiHelper`: flag `logic_armament_haki2`. La chiave esiste in `hakminepiece:player_variables`
  (controllato in un salvataggio di prova, 2026-12-08, accanto a `logic_armament_haki`, `armament_haki_num`,
  `DevilFruitNum`); resta da confermare che `true` significhi "ha l'Haki dell'armatura".
- `fruit/VoidFruitHandler`: azzera `DevilFruitNum`, `logic_PlayerDevilFruit`, `PlayerDevilFruit1/2`.

- `integration/hakminepiece/HakMinePieceFactionSync`: legge/scrive `organization` (double, 0 Pirata, 1 Marina,
  2 Rivoluzionario; chiave e tipo controllati in un salvataggio di prova). Il client di HakMinePiece non viene
  risincronizzato.

Da verificare: le chiavi NBT corrette per osservazione e conquistatore.
