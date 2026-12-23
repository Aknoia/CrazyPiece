# Suna Suna no Mi

Rogia della sabbia, di Crocodile. I capitoli vengono da pagine di wiki, non dalle tavole. Danni, distanze e ricariche sono proposte
della mod. Le meccaniche comuni stanno in `progetti/ONDATA_3.md`.

## Dati

| Campo | Valore |
| --- | --- |
| id | suna |
| nome | Suna Suna no Mi |
| oggetto | suna_suna_no_mi |
| classe | Rogia |
| danno | suna_sand |
| colori | #D9B36C #F3E0B0 #7A5526 |

## Stile

Prosciugatore: ogni colpo toglie acqua al nemico, e su un campo già arido lui è più forte.

- **Hie** aggiunge blocchi al campo. Suna gli toglie la vita: secca il suolo, e lì può aprire le sabbie mobili.
- **Doku** ferisce chi resta nel veleno. Suna ferisce di più chi è già secco, e basta bere per annullare il lavoro.
- È il Rogia che si batte senza Haki: un secchio d'acqua lo rende di carne.

## Come si usa

Asciuga nemici e terreno. Le sabbie mobili vogliono sabbia o terra già seccata. Bagnato è di carne.

## Mosse

| id | Nome | Tipo | Tempo | Ricarica | Portata | Chi | Capitolo |
| --- | --- | --- | --- | --- | --- | --- | --- |
| desert_spada | Desert Spada | tocco | - | 4 | 18 | Crocodile | 178, 200 |
| barchan | Barchan | tocco | - | 7 | 5 | Crocodile | 178, 541 |
| dry_hand | Mano destra | tenuta | 3 | 14 | 2.5 | Crocodile | 201 |
| sables | Sables | carica | 1.5 | 18 | 24 | Crocodile | 155, 200 |
| ground_death | Ground Death | carica | 2 | 30 | 10 | Crocodile | 201, 541 |
| desert_girasole | Desert Girasole | carica | 1 | 25 | 16 | Crocodile | 178 |
| desert_la_spada | Desert la Spada | tocco | - | 12 | 10 | Crocodile | 209 |
| sables_pesado | Sables: Pesado | carica | 1.5 | 35 | 6 | Crocodile | 209 |

## Come si vedono

Materia: grani fini che scorrono, mai nubi gonfie. Ciò che è secco diventa chiaro e crepato.

| id | Gesto e forma | Che cosa fa nella mod | Effetto |
| --- | --- | --- | --- |
| desert_spada | la mano destra diventa un getto sottile che taglia il suolo | lama che corre sul terreno, colpisce chi è a terra | solco lungo e stretto, sabbia sollevata ai lati |
| barchan | il braccio destro diventa una falce a mezzaluna | arco davanti, secca di colpo chi tocca | mezzaluna di sabbia, pelle grigia per un attimo |
| dry_hand | afferra con la mano destra e beve l'acqua | trattiene e secca. Funziona su mob, piante e giocatori, con durata breve | filo d'acqua dal bersaglio al palmo |
| sables | tempesta che parte dalla mano e distrugge l'oasi di Yuba | vortice che avanza da solo e solleva chi incontra. Dopo il lancio non si guida più | colonna di sabbia, granelli in orbita |
| ground_death | mano destra a terra: prima il suolo si crepa, poi diventa sabbia | carica breve: Ground Secco, crepe che rallentano. Carica piena: terreno arido | crepe che corrono, erba che sparisce |
| desert_girasole | sabbie mobili a imbuto in cui tutto affonda | solo su sabbia o su terreno arido: tira al centro e trattiene i piedi | imbuto che gira lento |
| desert_la_spada | il braccio destro diventa quattro lame | quattro tagli paralleli in avanti | quattro solchi insieme |
| sables_pesado | piccola tempesta compressa nella mano, poi onda d'urto | corta e fortissima, scaraventa via | palla che gira nel palmo, anello di polvere |

Ground Secco, che nel manga ha un nome suo (201), è il primo gradino di Ground Death: Crocodile usa le due mosse una dopo l'altra.

## Testi

| Chiave | Italiano | Inglese |
| --- | --- | --- |
| power | Il tuo corpo è sabbia e la tua mano destra beve l'acqua da ciò che tocca. | Your body is sand and your right hand drinks the water from whatever it touches. |
| style | Secca il campo, secca il nemico, poi chiudi con le sabbie mobili. | Dry the field, dry the enemy, then finish with quicksand. |
| limits | Chi ti bagna ti rende di carne, e bagnato non puoi seccare. L'acqua alta spegne il potere. Ambizione e agalmatolite ti toccano. | Whoever wets you turns you to flesh, and while wet you cannot dry anything. Deep water puts the power out. Haki and seastone touch you. |
| death | %1$s si è seccato fino all'ultima goccia | %1$s was dried to the last drop |
| death.player | %1$s è stato prosciugato da %2$s | %1$s was drained dry by %2$s |
| desert_spada | Una lama di sabbia corre sul terreno e taglia chi incontra. | A blade of sand runs along the ground and cuts whoever it meets. |
| barchan | Una falce di sabbia che secca di colpo chi tocca. | A sickle of sand that dries whoever it touches at once. |
| dry_hand | Tieni premuto: afferri un nemico e gli bevi l'acqua. | Hold: you grab an enemy and drink their water. |
| sables | Una tempesta di sabbia avanza da sola e solleva tutti. Dopo il lancio non la comandi più. | A sandstorm moves on its own and lifts everyone. Once released you no longer control it. |
| ground_death | Secchi il terreno. A carica piena diventa sabbia e resta arido per un po'. | You dry the ground. At full charge it turns to sand and stays barren for a while. |
| desert_girasole | Sabbie mobili che tirano al centro. Serve sabbia o terreno arido. | Quicksand that pulls to its center. Needs sand or barren ground. |
| desert_la_spada | Quattro lame di sabbia insieme. | Four blades of sand at once. |
| sables_pesado | Una tempesta compressa nel palmo che esplode in un'onda d'urto. | A storm compressed in your palm that bursts into a shockwave. |

## Corpo e limiti

- **Bagnato è di carne**: acqua (178, 179, 199, 200) e sangue (204) gli tolgono il corpo da Rogia. Nella mod bastano pioggia, secchio,
  pozione d'acqua o essere usciti dall'acqua da poco. Il sangue va deciso, vedi `progetti/ONDATA_3.md`.
- **Bagnato non secca.** È una proposta della mod: le fonti dicono solo che i colpi lo raggiungono.
- **Secco** è uno stato della vittima, a gradini: rallenta e abbassa la fame. Si toglie bevendo o bagnandosi. Non uccide da solo.
- Il terreno arido è temporaneo, e non tocca costruzioni né casse.
- **Volare sulla sabbia**: lo dice una sola fonte, senza capitolo. Fuori, finché non è verificato.
- Il metallo non si secca (una fonte sola).

## Prove da scrivere

- Un colpo normale passa, lo stesso colpo dopo un secchio d'acqua ferisce. Sotto la pioggia resta di carne.
- Dry Hand non parte da bagnati, si interrompe se ci si bagna e non trattiene un giocatore oltre il limite.
- Bere toglie "secco".
- Desert Girasole su pietra non parte, su terreno arido sì.
- Il terreno torna com'era, anche dopo aver chiuso e riaperto il mondo. Una cassa sopra non perde niente.

## Restano fuori

- **Uncino d'oro e veleno di scorpione** (178, 208): sono un'arma, non il frutto. Possibili nello skill tree.
- **Risveglio**: non mostrato.

## Fonti

- [Attacchi di Crocodile, OPwiki](https://opwiki.org/index.php?title=Crocodiles_Attacken&useskin=wptouch): capitoli e gesti delle mosse.
- [Crocodile, OPwiki](https://opwiki.org/index.php?title=Crocodile&useskin=wptouch): acqua, sangue, i tre scontri con Luffy. Mette la falce al
  177, la pagina degli attacchi al 178: ho seguito la seconda.
- [Suna Suna no Mi, Daddy Jim](https://daddyjim.com/one-piece/ability/Suna-Suna-no-Mi): aspetto del frutto, un cactus a botte color sabbia con
  due braccia e un gambo verde a T (rivista *One Piece Magazine* 12).
