# Nome del frutto

Copia questo file in `docs/frutti/<id>.md`, compilalo e poi lancia `gradlew nuovoFrutto -Pscheda=<id>`. Lo script legge le
tabelle **Dati**, **Mosse** e **Testi**: non cambiare i titoli né le colonne. Il resto serve a chi scrive il codice.

Una scheda è pronta quando ogni riga ha una fonte o un `?`. Il `?` nel capitolo diventa "da verificare" anche nel gioco.

## Dati

| Campo | Valore |
| --- | --- |
| id | una parola minuscola, per esempio hie |
| nome | Hie Hie no Mi |
| oggetto | hie_hie_no_mi |
| classe | Rogia, Paramisha o Zoo Zoo |
| danno | nome del tipo di danno, per esempio hie_ice |
| colori | #tre #colori #esadecimali, dal principale al più scuro |

## Stile

Una frase su come si gioca. Poi da quali frutti già fatti rischia di somigliare, e che cosa lo distingue.

## Mosse

Tipo: `tocco` parte subito, `carica` parte al rilascio, `tenuta` dura finché si preme. `Tempo` è la carica piena o la durata
massima, in secondi; per un tocco scrivi `-`.

| id | Nome | Tipo | Tempo | Ricarica | Portata | Chi | Capitolo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| nome_mossa | Nome Mossa | tocco | - | 5 | 12 | Kuzan | 320 |

## Come si vedono

Per ogni mossa: gesto, forma, misura, che cosa ha distrutto o fermato, che cosa resta dopo.

| id | Gesto e forma | Che cosa fa nella mod | Effetto |
| --- | --- | --- | --- |
| nome_mossa | | | |

## Testi

Una riga per ogni chiave e una per ogni mossa. `%1$s` è la vittima, `%2$s` chi colpisce.

| Chiave | Italiano | Inglese |
| --- | --- | --- |
| power | | |
| style | | |
| limits | | |
| death | %1$s | %1$s |
| death.player | %1$s %2$s | %1$s %2$s |
| nome_mossa | | |

## Corpo e limiti

Che cosa lo attraversa, che cosa lo ferisce, che cosa lo spegne. Differenze volute dal manga.

## Prove da scrivere

Le prove comuni (mosse note, corpo da Rogia, mare, morte, salvataggio, foto) ci sono già in `FruitChecks`. Qui solo quelle sue.

## Restano fuori

Mosse scartate e perché.

## Fonti

Un collegamento per riga, con che cosa conferma.
