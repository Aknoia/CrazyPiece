"""Quest data of the Crazy Piece questline, one entry per arc, in manga order (see docs/questline.md).

Roles (they decide bounty share, emeralds and shape):
  trama  story quest          mini  mini-boss            boss  final boss (group)
  haki   Haki / skill goal    daily repeatable quest     duel  optional duel with an ally (no bounty)
  event  optional encounter (survive, talk) with no bounty share

Tasks:
  K(entity, n)        kill n mobs                   S(structure, title)  find a structure
  A(advancement, t)   advancement                   C(title)             checkmark ticked by the player

Bounty of each arc (in Berry) = what its quests give in total (docs/questline.md, section 6.3).
"""

GROUP_TITLE = "Saga di One Piece"

# Same character with a different id in different mods. Ids with the same path in several mods (e.g.
# minepiece:buggy, trueprimepiecetwo:buggy, mineminenomi:buggy) are grouped automatically. A kill task of 1 on
# a grouped id becomes "kill any version" (tag + hidden advancement, see QuestKillAdvancements in the mod).
ALIASES = {
    "crocodile": ["minepiece:crocodile", "trueprimepiecetwo:crocodile", "hakminepiece:crocodile", "mineminenomi:mr_0"],
    "morgan": ["minepiece:morgan", "mineminenomi:morgan", "trueprimepiecetwo:axe_hand_morgan"],
    "kaido": ["minepiece:kaidou", "trueprimepiecetwo:kaido"],
    "whitebeard": ["minepiece:edward_newgate", "trueprimepiecetwo:whitebeard"],
    "lucci": ["minepiece:lucci_cp_9", "trueprimepiecetwo:rob_lucci"],
    "katakuri": ["minepiece:charlotte_katakuri", "trueprimepiecetwo:katakuri"],
    "krieg": ["minepiece:krieg", "mineminenomi:don_krieg"],
    "chu": ["minepiece:chu", "mineminenomi:chew"],
    "alvida_2": ["minepiece:alvida_2", "mineminenomi:alvida2"],
    "ms_valentine": ["minepiece:ms_valentine", "mineminenomi:miss_valentine"],
    "kungfu_jugon": ["minepiece:kungfu_jugon", "mineminenomi:kung_fu_dugong"],
    "saturn": ["voidcentury:saturn", "hakminepiece:jaygarcia_saturn"],
    "rocks": ["voidcentury:rocks_xebec", "hakminepiece:rocks"],
    "ace": ["minepiece:ace_1", "trueprimepiecetwo:portgas_d_ace"],
}

M = 1_000_000
B = 1_000_000_000


def K(entity, n=1):
    return ("kill", entity, n)


def S(structure, title=None):
    return ("structure", structure, title) if title else ("structure", structure)


def A(advancement, title=None):
    return ("adv", advancement, title) if title else ("adv", advancement)


def C(title):
    return ("check", title)


def D(dimension, title=None):
    return ("dim", dimension, title) if title else ("dim", dimension)


def BIO(biome, title=None):
    return ("biome", biome, title) if title else ("biome", biome)


def Q(k, t, role, tasks, d=None, deps=None, col=0, note=None, row=None, sub=None, bounty=None, weight=1,
      items=None):
    # weight: a quest that merges several quests of the same role counts as that many (bounty share and emeralds)
    # items: extra item rewards, as (item id, count) pairs
    q = {"k": k, "t": t, "role": role, "tasks": tasks, "d": d or [], "deps": deps or [], "col": col,
         "weight": weight, "items": items or []}
    if note:
        q["note"] = note
    if row is not None:
        q["row"] = row
    if sub:
        q["sub"] = sub
    if bounty is not None:
        q["bounty"] = bounty
    return q


MARINE_NOTE = "Giocatori della Marina: uccidere NPC della Marina toglie lealtà. Potete saltarla o affrontarla come duello."

ARCS = []

# ------------------------------------------------------------------ 1
ARCS.append({
    "key": "a01", "file": "cp_01_romance_dawn", "title": "1. Romance Dawn e Orange Town",
    "sub": "Livello consigliato 1+ · Capitoli 1-21", "icon": "minepiece:clothes_luffy_helmet", "bounty": 3 * M,
    "quests": [
        Q("start", "Il cappello di paglia", "trama", [C("Ho scelto fazione, razza e stile")],
          ["Apri il menù di Crazy Piece (tasto C), scegli la fazione, la razza e lo stile di combattimento.",
           "Livello consigliato: 1. Nessun Haki necessario."]),
        Q("foosha", "Il villaggio Foosha", "trama", [S("minepiece:village_foosha", "Villaggio Foosha")],
          ["Trova il villaggio Foosha, dove tutto è cominciato."], ["start"]),
        Q("bandits", "I banditi della montagna", "trama", [K("minepiece:bandit", 10)],
          ["I banditi di Higuma tormentano il villaggio. Scacciane 10."], ["foosha"]),
        Q("higuma", "Higuma il bandito", "mini", [K("minepiece:higuma")],
          ["Sconfiggi il capo dei banditi della montagna."], ["bandits"]),
        Q("alvida_ship", "La nave di Alvida", "trama", [S("minepiece:ship_alvida", "Nave di Alvida")],
          ["Trova la nave della pirata Alvida."], ["higuma"]),
        Q("alvida", "Alvida la Mazza di Ferro", "mini", [K("minepiece:alvida")],
          ["Sconfiggi Alvida e libera il mozzo Koby."], ["alvida_ship"]),
        Q("shells", "Shells Town", "trama", [S("trueprimepiecetwo:shellstown", "Shells Town"), K("minepiece:marine", 15)],
          ["Nella base della Marina di Shells Town comanda il tiranno Morgan.",
           "Trova la città e affronta 15 marine corrotti."], ["alvida"], note=MARINE_NOTE),
        Q("helmeppo", "Il figlio viziato", "mini", [K("minepiece:helmeppo")],
          ["Sconfiggi Helmeppo, il figlio di Morgan."], ["shells"]),
        Q("morgan", "Morgan Mano d'Ascia", "mini", [K("minepiece:morgan")],
          ["Sconfiggi il capitano Morgan."], ["helmeppo"], note=MARINE_NOTE),
        Q("orange", "Orange Town", "trama", [S("trueprimepiecetwo:orangetown", "Orange Town")],
          ["La ciurma di Buggy ha occupato Orange Town."], ["morgan"]),
        Q("mohji", "Mohji, Richie e Cabaji", "mini",
          [K("trueprimepiecetwo:mohji"), K("minepiece:richie"), K("minepiece:cabaji")],
          ["Sconfiggi gli ufficiali di Buggy: il domatore Mohji, il suo leone Richie",
           "e il vice-capitano Cabaji l'acrobata."], ["orange"], weight=2),
        Q("buggy", "Boss: Buggy il Clown", "boss", [K("minepiece:buggy")],
          ["Il capitano Buggy, utilizzatore del Frutto Puzzle Puzzle.",
           "Boss di gruppo: consigliati 2 giocatori."], ["mohji"]),
        Q("daily", "Taglie di East Blue", "daily", [K("minepiece:bandit", 10), K("minepiece:pirate", 10)],
          ["Quest ripetibile: 10 banditi e 10 pirati."], ["start"], col=-2),
        Q("duel_luffy", "Duello: Rufy di East Blue", "duel", [K("minepiece:luffy_east_blue")],
          ["Duello facoltativo con il futuro Re dei Pirati. Nel manga è un alleato."], ["buggy"], col=2),
    ],
})

# ------------------------------------------------------------------ 2
ARCS.append({
    "key": "a02", "file": "cp_02_east_blue", "title": "2. Syrup, Baratie e Arlong Park",
    "sub": "Livello consigliato 8+ · Capitoli 22-95", "icon": "minepiece:kiribachi", "bounty": 27 * M,
    "quests": [
        Q("kuroship", "I Pirati del Gatto Nero", "trama", [S("trueprimepiecetwo:kuroship", "Nave dei Pirati Kuro")],
          ["Al villaggio Syrup sbarca la ciurma di Capitan Kuro.", "Livello consigliato: 8."]),
        Q("crew", "La ciurma del Gatto Nero", "trama", [K("trueprimepiecetwo:kuros_pirate", 15)],
          ["Respingi 15 pirati di Kuro sul pendio."], ["kuroship"]),
        Q("jango", "Sham, Buchi e Jango", "mini",
          [K("minepiece:sham"), K("minepiece:buchi"), K("minepiece:jango")],
          ["Sconfiggi i fratelli Nyaban, Sham e Buchi, e Jango l'ipnotista.", "Uno, due... Jango!"],
          ["crew"], weight=3),
        Q("kuro", "Boss: Capitan Kuro dei cento piani", "boss", [K("minepiece:kuro")],
          ["Kuro è velocissimo: un po' di AGI aiuta a schivare."], ["jango"]),
        Q("baratie", "Il Baratie", "trama", [S("minepiece:ship_baratie", "Baratie")],
          ["Il ristorante galleggiante di Zeff."], ["kuro"]),
        Q("fullbody", "Fullbody il Pugno di Ferro", "mini", [K("minepiece:fullbody")],
          ["Il tenente della Marina che fa il prepotente al ristorante."], ["baratie"], note=MARINE_NOTE),
        Q("gin", "Gin il Demone e Pearl", "mini", [K("minepiece:gin"), K("mineminenomi:pearl")],
          ["Sconfiggi Gin, il braccio destro di Don Krieg, e Pearl, l'uomo dallo scudo di ferro."],
          ["fullbody"], weight=2),
        Q("krieg", "Boss: Don Krieg", "boss", [K("minepiece:krieg")],
          ["L'ammiraglio dei pirati e la sua armatura piena di trucchi."], ["gin"]),
        Q("arlong_park", "Arlong Park", "trama", [S("trueprimepiecetwo:arlong_park", "Arlong Park")],
          ["Il villaggio di Nami è oppresso dagli uomini-pesce."], ["krieg"]),
        Q("fishmen", "I pirati di Arlong", "trama", [K("trueprimepiecetwo:fishman", 15)],
          ["Sconfiggi 15 uomini-pesce."], ["arlong_park"]),
        Q("momoo", "Momoo", "mini", [K("trueprimepiecetwo:momoo")], ["Il mostro marino di Arlong."], ["arlong_park"], col=1),
        Q("kuroobi", "Hatchan, Kuroobi e Chu", "mini",
          [K("minepiece:hatchan"), K("minepiece:kuroobi"), K("minepiece:chu")],
          ["Sconfiggi gli ufficiali di Arlong: Hatchan, il polpo spadaccino a sei braccia,",
           "Kuroobi, il maestro del karate, e Chu, dai proiettili d'acqua."], ["fishmen"], weight=3),
        Q("arlong", "Boss: Arlong", "boss", [K("minepiece:arlong")],
          ["Abbatti Arlong e il suo dominio.", "Ricompensa: la prima taglia importante, come Rufy (30M)."],
          ["kuroobi"]),
        Q("grade30", "Una taglia da 30 milioni", "haki", [A("minepiece:grade_30_m", "Taglia di 30M")],
          ["Raggiungi una taglia di 30 milioni di Berry."], ["arlong"]),
        Q("daily", "Pirati di East Blue", "daily", [K("minepiece:pirate", 15), K("trueprimepiecetwo:fishman", 5)],
          ["Quest ripetibile."], [], col=-2),
        Q("duel_zoro", "Duello: Zoro di East Blue", "duel", [K("minepiece:zoro_east_blue")],
          ["Duello facoltativo."], ["kuro"], col=3),
        Q("duel_sanji", "Duello: Sanji di East Blue", "duel", [K("minepiece:sanji_east_blue")],
          ["Duello facoltativo."], ["krieg"], col=3),
        Q("duel_yosaku", "Duello: Johnny e Yosaku", "duel", [K("minepiece:jonny"), K("minepiece:yosaku")],
          ["I due cacciatori di taglie amici di Zoro."], ["arlong_park"], col=3),
    ],
})

# ------------------------------------------------------------------ 3
ARCS.append({
    "key": "a03", "file": "cp_03_rotta_maggiore", "title": "3. Verso la Rotta Maggiore",
    "sub": "Livello consigliato 16+ · Capitoli 96-154", "icon": "minecraft:compass", "bounty": 20 * M,
    "quests": [
        Q("logue", "Loguetown", "trama", [K("minepiece:alvida_2"), K("minepiece:buggy")],
          ["La città dell'inizio e della fine. Buggy e Alvida cercano vendetta.", "Livello consigliato: 16."]),
        Q("tashigi", "Tashigi", "mini", [K("minepiece:tashigi")], ["La spadaccina della Marina."], ["logue"],
          note=MARINE_NOTE),
        Q("smoker", "Il Cacciatore Bianco", "event", [C("Sono sfuggito a Smoker")],
          ["Smoker è un Rogia del fumo: senza acqua o Haki non lo si può battere. Scappa!"], ["tashigi"], col=2),
        Q("laboon", "La balena di Reverse Mountain", "event", [C("Ho calmato Laboon")],
          ["Laboon aspetta da 50 anni. Non va ucciso: resisti ai suoi attacchi per 2 minuti e poi spunta la quest."],
          ["logue"], col=1),
        Q("mr9", "Whisky Peak: Mr. 9", "mini", [K("minepiece:mr_9")], ["Il benvenuto di Baroque Works."], ["tashigi"]),
        Q("mr13", "Gli Unluckies", "mini", [K("minepiece:mr_13")], ["La lontra Mr. 13, messaggero di Baroque Works."],
          ["mr9"], col=1),
        Q("mr5", "Mr. 5 e Miss Valentine", "mini", [K("minepiece:mr_5"), K("minepiece:ms_valentine")],
          ["La coppia esplosiva di Baroque Works."], ["mr9"]),
        Q("goldenweek", "Little Garden: Miss Goldenweek", "mini", [K("minepiece:ms_goldenweek")],
          ["I colori di Miss Goldenweek. Dorry e Brogy qui sono solo spettatori."], ["mr5"]),
        Q("mr3", "Boss: Mr. 3", "boss", [K("mineminenomi:mr_3")], ["Il maestro della cera."], ["goldenweek"]),
        Q("wapol", "Boss: Wapol", "boss", [K("minepiece:waporu")],
          ["Il re che mangia tutto, sull'isola invernale di Drum."], ["mr3"]),
        Q("daily", "Agenti di Baroque Works", "daily", [K("mineminenomi:pirate_grunt", 15), K("minepiece:pirate", 5)],
          ["Quest ripetibile."], [], col=-2),
        Q("duel_chopper", "Duello: Chopper", "duel", [K("trueprimepiecetwo:chopper")],
          ["Il medico renna. Nel manga diventa un alleato."], ["wapol"], col=3),
    ],
})

# ------------------------------------------------------------------ 4
ARCS.append({
    "key": "a04", "file": "cp_04_alabasta", "title": "4. Alabasta",
    "sub": "Livello consigliato 22+ · Capitoli 155-217", "icon": "minecraft:sand", "bounty": 50 * M,
    "quests": [
        Q("desert", "Il regno del deserto", "trama", [K("minepiece:kungfu_jugon", 10)],
          ["I dugonghi kung-fu ti sfidano appena sbarchi.", "Livello consigliato: 22."]),
        Q("bananawani", "I coccodrilli banana", "trama", [K("minepiece:bananawani", 5)],
          ["I bananawani di Rain Dinners."], ["desert"]),
        Q("bonclay", "Mr. 2 Bon Clay", "mini", [K("minepiece:bon_clay")], ["Il ballerino okama di Baroque Works."],
          ["desert"], col=1),
        Q("mr1", "Mr. 1", "mini", [K("minepiece:mr_1")], ["L'uomo delle lame."], ["bananawani"]),
        Q("mr0", "Boss: Mr. 0", "boss", [K("minepiece:crocodile")],
          ["Con l'acqua la sabbia si può colpire: lo scontro finale contro Crocodile sotto il palazzo.",
           "Ricompensa: taglia fino a 100M, come Rufy dopo Alabasta."], ["mr1"]),
        Q("grade100", "Una taglia da 100 milioni", "haki", [A("minepiece:grade_100_m", "Taglia di 100M")],
          ["Raggiungi una taglia di 100 milioni."], ["mr0"]),
        Q("daily", "Ribellione di Alabasta", "daily", [K("mineminenomi:marine_brute", 5), K("mineminenomi:pirate_brute", 10)],
          ["Quest ripetibile."], [], col=-2, note=MARINE_NOTE),
        Q("duel_ace", "Duello: Portuguese D. Ace", "duel", [K("minepiece:ace_1")],
          ["Il fratello di Rufy passa per Alabasta. Duello facoltativo."], ["bananawani"], col=3),
    ],
})

# ------------------------------------------------------------------ 5
ARCS.append({
    "key": "a05", "file": "cp_05_skypiea", "title": "5. Jaya e Skypiea",
    "sub": "Livello consigliato 28+ · Capitoli 218-302", "icon": "minecraft:feather", "bounty": 30 * M,
    "quests": [
        Q("bellamy", "La iena di Mock Town", "mini", [K("minepiece:bellamy_grand_line")],
          ["Bellamy deride chi crede nell'isola nel cielo.", "Livello consigliato: 28.",
           "Ricompensa: lo Skypiea Pass, che porta nella dimensione di Skypiea."],
          items=[("crazypiece:skypiea_pass", 1)]),
        Q("teach", "L'uomo che ride", "event", [C("Ho parlato con Marshall D. Teach")],
          ["Un pirata strano mangia torte di ciliegie a Jaya. Non va affrontato ora."], ["bellamy"], col=2),
        Q("burgess", "Il campione", "mini", [K("minepiece:jesus_burgess")],
          ["Facoltativa: Burgess è più forte di questo arco."], ["teach"], col=2),
        Q("sky", "Le isole nel cielo", "trama", [D("voidcentury:skypiea", "Entra a Skypiea")],
          ["Entra nella dimensione di Skypiea: ci si arriva con lo Skypiea Pass."], ["bellamy"]),
        Q("kalgara", "Kalgara e Noland", "mini", [K("minepiece:kalgara"), K("minepiece:mont_blanc_noland")],
          ["Duello nel passato: il guerriero di Shandora e l'esploratore Noland."], ["sky"], col=1),
        Q("mantra", "Il Mantra", "haki", [A("minepiece:skill_observation_haki", "Haki dell'Osservazione")],
          ["Enel legge i movimenti con il Mantra: sblocca l'Haki dell'Osservazione (consigliato livello 1-2)."],
          ["sky"], bounty=2 * M),  # unchanged when the Shandora quest was merged into this arc's first quest
        Q("enel", "Boss: il Dio Enel", "boss", [K("minepiece:enel")],
          ["Gli attacchi elettrici non gli fanno nulla: usa colpi fisici.", "Boss di gruppo."], ["mantra"]),
        Q("daily", "Pirati della Rotta Maggiore", "daily", [K("trueprimepiecetwo:piratewild", 15), K("mineminenomi:pirate_notorious_captain", 1)],
          ["Quest ripetibile."], [], col=-2),
    ],
})

# ------------------------------------------------------------------ 6
ARCS.append({
    "key": "a06", "file": "cp_06_water_seven", "title": "6. Water 7 ed Enies Lobby",
    "sub": "Livello consigliato 34+ · Capitoli 303-441", "icon": "minecraft:oak_boat", "bounty": 170 * M,
    "quests": [
        Q("foxy", "Davy Back Fight", "mini", [K("minepiece:foxy")],
          ["Foxy la Volpe d'Argento ti sfida a Long Ring Long Land.", "Livello consigliato: 34."]),
        Q("aokiji", "L'ammiraglio Aokiji", "event", [C("Sono sopravvissuto ad Aokiji")],
          ["Aokiji congela tutto. Sopravvivi 60 secondi: qui non si può vincere."], ["foxy"], col=2),
        Q("w7", "Water 7", "trama", [S("minepiece:water_seven", "Water 7")],
          ["La città dei carpentieri navali."], ["foxy"]),
        Q("franky", "La Franky Family", "mini", [K("minepiece:franky")], ["Franky, il cyborg del Franky House."], ["w7"]),
        Q("cp9_a", "Il CP9 alla Galley-La", "mini", [K("minepiece:kalifa_cp_9"), K("minepiece:blueno_cp_9")],
          ["Kalifa e Blueno si rivelano agenti del Governo."], ["franky"]),
        Q("arm1", "Il primo Armamento", "haki", [A("minepiece:skill_armament_haki", "Haki dell'Armamento")],
          ["Lucci ha già un po' di Armamento (livello 2): sblocca l'Haki dell'Armamento."], ["cp9_a"], col=1),
        Q("enies", "Assalto a Enies Lobby", "trama", [K("minepiece:marine", 30)],
          ["Sfonda le difese dell'isola giudiziaria."], ["cp9_a"], note=MARINE_NOTE),
        Q("kaku", "Jabra, Kaku e Nero", "mini",
          [K("minepiece:jabra_cp_9"), K("minepiece:kaku_cp_9"), K("minepiece:nero")],
          ["Sconfiggi gli agenti del CP9: Jabra il lupo, Kaku la giraffa spadaccina",
           "e Nero la donnola (solo nell'anime)."], ["enies"], weight=3),
        Q("lucci", "Boss: Rob Lucci", "boss", [K("minepiece:lucci_cp_9")],
          ["L'agente più forte del CP9, frutto del leopardo.", "Ricompensa: taglia fino a 300M."], ["kaku"]),
        Q("grade300", "Una taglia da 300 milioni", "haki", [A("minepiece:grade_300_m", "Taglia di 300M")],
          ["Raggiungi una taglia di 300 milioni."], ["lucci"]),
        Q("daily", "La Marina di Enies Lobby", "daily", [K("trueprimepiecetwo:marinewild", 15), K("mineminenomi:marine_captain", 1)],
          ["Quest ripetibile."], [], col=-2, note=MARINE_NOTE),
        Q("duel_crew", "Duello: Rufy, Zoro e Sanji", "duel", [K("minepiece:luffy_1"), K("minepiece:zoro_1"), K("minepiece:sanji_1")],
          ["I tre combattenti della ciurma a Enies Lobby."], ["enies"], col=3),
    ],
})

# ------------------------------------------------------------------ 7
ARCS.append({
    "key": "a07", "file": "cp_07_thriller_bark", "title": "7. Thriller Bark",
    "sub": "Livello consigliato 40+ · Capitoli 442-489", "icon": "minecraft:zombie_head", "bounty": 20 * M,
    "quests": [
        Q("perona", "Perona, Kumacy e Ryuma", "mini",
          [K("minepiece:perona"), K("minepiece:kumacy"), K("minepiece:ryuma")],
          ["Sconfiggi la principessa fantasma Perona, il suo orsacchiotto Kumacy",
           "e Ryuma, il samurai zombie con l'ombra di Brook.", "Livello consigliato: 40."], [], weight=2),
        Q("oars", "Oars il gigante", "mini", [K("minepiece:oars")], ["Lo zombie gigante. Consigliato un gruppo."],
          ["perona"]),
        Q("moria", "Boss: Gecko Moria", "boss", [K("minepiece:gecko_moria")],
          ["Il membro della Flotta dei Sette che ruba le ombre."], ["oars"],
          bounty=12 * M),  # boss share (8M) + the story share of the removed zombie quest (4M)
        Q("daily", "Pirati del Triangolo Florian", "daily", [K("minepiece:pirate", 30)],
          ["Quest ripetibile."], [], col=-2),
        Q("duel_brook", "Duello: Brook", "duel", [K("minepiece:brook")], ["Il musicista scheletro."], ["moria"], col=3),
    ],
})

# ------------------------------------------------------------------ 8
ARCS.append({
    "key": "a08", "file": "cp_08_sabaody", "title": "8. Arcipelago Sabaody",
    "sub": "Livello consigliato 45+ · Capitoli 490-513", "icon": "minecraft:slime_ball", "bounty": 30 * M,
    "quests": [
        Q("nova1", "Le Supernove: Urouge e Killer", "mini", [K("minepiece:urouge_san"), K("minepiece:killer")],
          ["Le Supernove si radunano a Sabaody prima del Nuovo Mondo.",
           "Il monaco pazzo e il braccio destro di Kid.",
           "Livello consigliato: 45. Da qui serve l'Armamento contro i Rogia."]),
        Q("nova2", "Le Supernove: Apoo e Drake", "mini", [K("minepiece:scratchmen_apoo"), K("minepiece:x_drake")],
          ["Il musicista e l'ex ammiraglio di retroguardia."], [], col=1),
        Q("heart", "I Pirati Heart", "mini", [K("minepiece:bepo"), K("minepiece:penguin"), K("minepiece:killer_whale")],
          ["La ciurma di Law."], [], col=2),
        Q("arm3", "Armamento contro i Rogia", "haki", [A("minepiece:skill_armament_haki", "Haki dell'Armamento")],
          ["Consigliato livello 3 di Armamento e Osservazione."], ["nova1"],
          bounty=3 * M),  # same as before the Sabaody quest was removed (haki takes the per-quest story share)
        Q("charlos", "Il Drago Celeste", "event", [K("minepiece:charlos")],
          ["Colpire un Drago Celeste fa arrivare un ammiraglio. Scelta tua."], ["nova1"], col=3,
          note="Giocatori della Marina e dei Draghi Celesti: questa quest va contro la vostra fazione."),
        Q("pacifista", "I Pacifista", "trama", [K("minepiece:pacifista", 3)], ["Le armi umane di Vegapunk."], ["arm3"]),
        Q("kizaru", "L'ammiraglio Kizaru", "event", [C("Sono sfuggito a Kizaru")],
          ["Kizaru è troppo veloce per ora: scappa."], ["pacifista"], col=3),
        Q("sentomaru", "Boss: Sentomaru", "boss", [K("minepiece:sentomaru"), K("minepiece:pacifista", 2)],
          ["La difesa più forte del mondo e due Pacifista. Boss di gruppo."], ["pacifista"]),
        Q("daily", "Taglie a Sabaody", "daily", [K("mineminenomi:pirate_captain", 3), K("minepiece:marine", 10)],
          ["Quest ripetibile."], [], col=-2),
        Q("duel_law", "Duello: Trafalgar Law", "duel", [K("minepiece:trafalgar_d_water_law_grand_line")],
          ["Il chirurgo della morte."], ["heart"], col=4),
        Q("duel_rayleigh", "Duello: Silvers Rayleigh", "duel", [K("minepiece:silvers_rayleigh_old")],
          ["Il Re Oscuro, vice-capitano di Roger. Molto forte: è una prova."], ["sentomaru"], col=4),
    ],
})

# ------------------------------------------------------------------ 9
ARCS.append({
    "key": "a09", "file": "cp_09_impel_down", "title": "9. Amazon Lily e Impel Down",
    "sub": "Livello consigliato 50+ · Capitoli 514-549", "icon": "minecraft:iron_bars", "bounty": 20 * M,
    "quests": [
        Q("hancock", "L'Imperatrice Pirata", "mini", [K("minepiece:boa_hancock")],
          ["Duello nell'arena di Amazon Lily. Boa Hancock è molto forte (Haki 8/8).", "Livello consigliato: 50."]),
        Q("conqueror", "Il Re si sveglia", "haki", [A("minepiece:skill_haoshoku_haki", "Haki del Re")],
          ["Ad Amazon Lily Rufy risveglia l'Haki del Re. Sbloccalo."], ["hancock"]),
        Q("impel", "Impel Down", "trama", [S("voidcentury:impeldown", "Impel Down")],
          ["La prigione sottomarina del Governo Mondiale."], ["conqueror"]),
        Q("guards", "I livelli della prigione", "trama", [K("mineminenomi:marine_brute", 20), K("mineminenomi:marine_sniper", 10)],
          ["Fatti strada tra le guardie."], ["impel"], note=MARINE_NOTE),
        Q("old", "Vecchi nemici", "mini", [K("minepiece:buggy"), K("mineminenomi:mr_3")],
          ["Buggy e Mr. 3 sono prigionieri anche loro."], ["guards"]),
        Q("mr1", "Mr. 1 evade", "mini", [K("minepiece:mr_1")], ["Daz Bones si unisce all'evasione."], ["guards"], col=1),
        Q("croc", "Crocodile con l'Armamento", "mini", [K("trueprimepiecetwo:crocodile")],
          ["Ora la sabbia si colpisce con l'Haki."], ["old"]),
        Q("shiryu", "Boss: Shiryu della Pioggia", "boss", [K("minepiece:shiryu")],
          ["Il capo delle guardie di Impel Down. Boss di gruppo."], ["croc", "mr1"]),
        Q("daily", "Evasione", "daily", [K("mineminenomi:marine_grunt", 20)], ["Quest ripetibile."], [], col=-2,
          note=MARINE_NOTE),
        Q("duel_gloriosa", "Duello: Gloriosa", "duel", [K("voidcentury:gloriosa")],
          ["L'ex imperatrice di Amazon Lily."], ["hancock"], col=3),
        Q("duel_bonclay", "Duello: Bon Clay", "duel", [K("minepiece:bon_clay")], ["L'amico okama."], ["impel"], col=3),
        Q("duel_jinbe", "Duello: Jinbe", "duel", [K("minepiece:jinbe")], ["Il cavaliere del mare, in cella."], ["guards"], col=3),
    ],
})

# ------------------------------------------------------------------ 10
ARCS.append({
    "key": "a10", "file": "cp_10_marineford", "title": "10. Marineford",
    "sub": "Livello consigliato 55+ · Capitoli 550-597", "icon": "minecraft:shield", "bounty": 30 * M,
    "quests": [
        Q("mf", "La guerra al vertice", "trama", [S("voidcentury:marineford", "Marineford")],
          ["Il quartier generale della Marina. Arco di gruppo.",
           "Livello consigliato: 55. Armamento e Osservazione 4-5, Haki del Re."]),
        Q("army", "Lo schieramento", "trama", [K("minepiece:marine", 40), K("mineminenomi:marine_vice_admiral", 1)],
          ["Sfonda la prima linea."], ["mf"], note=MARINE_NOTE),
        Q("vice", "I vice-ammiragli", "mini", [K("minepiece:momonga"), K("minepiece:doberman"), K("minepiece:yamakaji")],
          ["Momonga, Doberman e Yamakaji."], ["army"], note=MARINE_NOTE),
        Q("vice2", "Altri vice-ammiragli", "mini", [K("minepiece:stainless"), K("hakminepiece:strawberry")],
          ["Stainless e Strawberry."], ["army"], col=1, note=MARINE_NOTE),
        Q("warlords", "La Flotta dei Sette", "mini", [K("minepiece:gecko_moria"), K("minepiece:kuma")],
          ["Moria e Kuma combattono per la Marina."], ["vice"]),
        Q("blackbeard", "I Pirati di Barbanera", "mini", [K("minepiece:marshall_d_teach"), K("minepiece:van_augur")],
          ["Barbanera arriva a Marineford."], ["vice"], col=1),
        Q("ace", "Proteggi Ace", "event", [C("Ho difeso Ace per 5 minuti")],
          ["Tieni in vita Ace finché non viene liberato."], ["warlords"], col=2),
        Q("admiral", "Un Ammiraglio", "boss", [K("minepiece:akainu")],
          ["Akainu, il pugno di magma. Conta come Imperatore: serve tutto il server."], ["warlords"],
          note=MARINE_NOTE),
        Q("garp", "Sengoku e Garp", "boss", [K("minepiece:sengoku"), K("minepiece:monkey_d_garp")],
          ["Il Grand'Ammiraglio e l'eroe della Marina."], ["warlords"], col=1, note=MARINE_NOTE),
        Q("shanks", "La fine della guerra", "trama", [C("Shanks il Rosso ha fermato la guerra")],
          ["Shanks e la sua ciurma arrivano a fermare tutto. Ricompensa: taglia fino a 400M."], ["admiral"]),
        Q("grade400", "Una taglia da 400 milioni", "haki", [A("minepiece:grade_400_m", "Taglia di 400M")],
          ["Raggiungi una taglia di 400 milioni."], ["shanks"]),
        Q("daily", "Fronte di Marineford", "daily", [K("minepiece:marine", 25), K("minepiece:pacifista", 2)],
          ["Quest ripetibile."], [], col=-2, note=MARINE_NOTE),
        Q("wb", "Sfida: Barbabianca", "duel", [K("minepiece:edward_newgate")],
          ["Per i giocatori della Marina è il boss finale; per i pirati è una sfida facoltativa."], ["mf"], col=3),
        Q("wb_cmd", "I comandanti di Barbabianca", "duel",
          [K("minepiece:marco"), K("minepiece:jozu"), K("minepiece:vista")],
          ["Marco, Jozu e Vista. Facoltativa (per la Marina sono nemici)."], ["mf"], col=3),
        Q("wb_cmd2", "Le altre divisioni", "duel",
          [K("minepiece:izo"), K("minepiece:haruta"), K("minepiece:atmos"), K("minepiece:blenheim"),
           K("minepiece:curiel"), K("minepiece:namur"), K("minepiece:kingdew"), K("minepiece:fossa"),
           K("minepiece:speed_jil"), K("minepiece:rakuyo"), K("minepiece:bramenko")],
          ["I comandanti delle 16 divisioni. Facoltativa."], ["wb_cmd"], col=3),
        Q("thatch", "Il ricordo di Thatch", "duel", [K("minepiece:thatch")],
          ["Thatch era già morto prima della guerra, ucciso da Barbanera: un duello in suo ricordo."], ["wb_cmd"],
          col=4),
        Q("duel_coby", "Duello: Koby", "duel", [K("minepiece:coby"), K("minepiece:helmeppo")],
          ["Koby risveglia l'Osservazione proprio qui."], ["army"], col=4),
        Q("duel_mihawk", "Duello: Mihawk", "duel", [K("minepiece:mihawk")],
          ["Lo spadaccino più forte del mondo. Prova durissima."], ["warlords"], col=4),
    ],
})

# ------------------------------------------------------------------ 11
ARCS.append({
    "key": "a11", "file": "cp_11_isola_uomini_pesce", "title": "11. Isola degli Uomini-pesce e Punk Hazard",
    "sub": "Livello consigliato 62+ · Capitoli 598-699", "icon": "minecraft:prismarine_shard", "bounty": 40 * M,
    "quests": [
        Q("twoyears", "Due anni dopo", "haki", [A("minepiece:skill_armament_haki", "Haki dell'Armamento"),
                                                 A("minepiece:skill_observation_haki", "Haki dell'Osservazione")],
          ["Dopo l'allenamento di due anni: consigliati Armamento e Osservazione 5-6.", "Livello consigliato: 62."]),
        Q("pacifista", "I Pacifista di Sabaody", "trama", [K("minepiece:pacifista", 5)],
          ["La Marina vi aspetta al ritorno."], ["twoyears"]),
        Q("fishmen", "I Nuovi Pirati Uomini-pesce", "trama", [K("voidcentury:fishman_pirate", 20), K("trueprimepiecetwo:fishman", 10)],
          ["Hody Jones vuole conquistare l'isola."], ["pacifista"]),
        Q("hody", "Boss: Hody Jones", "boss", [K("minepiece:hody_jones")],
          ["Lo squalo che odia gli umani. Boss di gruppo."], ["fishmen"]),
        Q("ph", "Punk Hazard", "trama", [C("Sono arrivato a Punk Hazard")],
          ["L'isola metà fuoco e metà ghiaccio."], ["hody"]),
        Q("g5", "La G-5", "mini", [K("minepiece:smoker_2_years"), K("minepiece:tashigi_2_years")],
          ["Smoker e Tashigi due anni dopo."], ["ph"], note=MARINE_NOTE),
        Q("vergo", "Boss: Vergo", "boss", [K("minepiece:vergo")],
          ["Il vice-ammiraglio infiltrato di Doflamingo, tutto Armamento.",
           "Ricompensa: il Pass per Dressrosa."], ["g5"], items=[("crazypiece:dressrosa_pass", 1)]),
        Q("daily", "Pirati del Nuovo Mondo", "daily", [K("voidcentury:fishman_pirate", 15), K("mineminenomi:pirate_notorious_captain", 1)],
          ["Quest ripetibile."], [], col=-2),
        Q("duel_crew", "Duello: la ciurma dopo due anni", "duel",
          [K("minepiece:luffy_2_years_later"), K("minepiece:zoro_2_years_later"), K("minepiece:sanji_2_years_later"),
           K("minepiece:franky_2_years_later")],
          ["Rufy, Zoro, Sanji e Franky dopo l'allenamento."], ["twoyears"], col=3),
        Q("duel_nami", "Duello: Nami", "duel", [K("trueprimepiecetwo:nami")], ["La navigatrice del Clima Tact."], ["twoyears"], col=3),
        Q("duel_law", "Duello: Law della Flotta dei Sette", "duel",
          [K("minepiece:trafalgar_d_water_law_seven_warlordsofthe_sea")], ["L'alleanza con Law nasce qui."], ["ph"], col=3),
        Q("duel_kinemon", "Duello: Kin'emon", "duel", [K("minepiece:kinemon")], ["Il samurai di Wano diviso in tre."], ["ph"], col=4),
    ],
})

# ------------------------------------------------------------------ 12
ARCS.append({
    "key": "a12", "file": "cp_12_dressrosa", "title": "12. Dressrosa",
    "sub": "Livello consigliato 67+ · Capitoli 700-801", "icon": "minecraft:string", "bounty": 120 * M,
    "quests": [
        Q("dress", "Il regno dell'amore e dei giocattoli", "trama", [D("crazypiece:dressrosa", "Arriva a Dressrosa")],
          ["Il regno di Doflamingo.", "Ci si arriva con il Pass per Dressrosa (ricompensa di Vergo, o si crafta: spago, 4 oro, 4 diamanti).", "Livello consigliato: 67. Consigliati Armamento 7 e Osservazione 6-7."]),
        Q("colosseum1", "Corrida Colosseum: blocco A", "mini", [K("minepiece:bellamy_new_world"), K("minepiece:elizabello_ii")],
          ["Bellamy ed Elizabello II."], ["dress"]),
        Q("colosseum2", "Corrida Colosseum: blocco C", "mini", [K("minepiece:chinjao"), K("minepiece:hack")],
          ["Chinjao e l'uomo-pesce Hack."], ["dress"], col=1),
        Q("burgess", "Il premio del torneo", "mini", [K("minepiece:jesus_burgess")],
          ["Burgess vuole il frutto Foco-Foco per Barbanera."], ["colosseum1", "colosseum2"]),
        Q("fujitora", "L'ammiraglio cieco", "event", [K("minepiece:fujitora")],
          ["Fujitora, la gravità. Fortissimo: serve un gruppo grande. Facoltativa."], ["burgess"], col=2,
          note=MARINE_NOTE),
        Q("cage", "La gabbia", "trama", [K("mineminenomi:pirate_brute", 20), K("mineminenomi:pirate_notorious_captain", 3)],
          ["La gabbia di fili si stringe sulla città: sconfiggi i pirati della famiglia Donquijote."], ["burgess"]),
        Q("doffy1", "Doflamingo", "mini", [K("voidcentury:doflamingo")], ["Il primo scontro con Joker."], ["cage"]),
        Q("doffy", "Boss: Donquijote Doflamingo", "boss", [K("voidcentury:donquixote_doflamingo")],
          ["Il Demone Celeste. Boss di gruppo.", "Ricompensa: taglia fino a 500M."], ["doffy1"]),
        Q("grade500", "Una taglia da 500 milioni", "haki", [A("minepiece:grade_500_m", "Taglia di 500M")],
          ["Raggiungi 500 milioni: servirà per la Visione del futuro."], ["doffy"]),
        Q("daily", "Gladiatori", "daily", [K("mineminenomi:pirate_brute", 15), K("minepiece:pirate", 10)],
          ["Quest ripetibile."], [], col=-2),
        Q("duel_kyros", "Duello: Kyros", "duel", [K("minepiece:kyros")], ["Il soldato giocattolo, leggenda del Colosseo."], ["dress"], col=3),
        Q("duel_sabo", "Duello: Sabo", "duel", [K("minepiece:sabo"), K("minepiece:koala")],
          ["Il capo di stato maggiore dell'Armata Rivoluzionaria e Koala."], ["burgess"], col=3),
        Q("duel_sabo2", "Duello: Sabo, Imperatore delle Fiamme", "duel", [K("minepiece:sabo_flame_emperor")],
          ["Sabo con il frutto Foco-Foco."], ["duel_sabo"], col=3),
        Q("duel_gear4", "Duello: Rufy Gear 4", "duel", [K("trueprimepiecetwo:monkey_d_luffy_gear_4")],
          ["Il Gear 4 nasce contro Doflamingo."], ["doffy1"], col=4),
    ],
})

# ------------------------------------------------------------------ 13
ARCS.append({
    "key": "a13", "file": "cp_13_whole_cake", "title": "13. Zou e Whole Cake Island",
    "sub": "Livello consigliato 73+ · Capitoli 802-908", "icon": "minecraft:cake", "bounty": 1 * B,
    "quests": [
        Q("jack", "Zou: Jack la Siccità", "mini", [K("minepiece:jack")],
          ["Jack attacca l'elefante che cammina.", "Livello consigliato: 73.", "Ricompensa: il Pass per Whole Cake Island."],
          items=[("crazypiece:whole_cake_pass", 1)]),
        Q("wci", "Il regno dei dolci", "trama", [D("crazypiece:whole_cake", "Arriva a Whole Cake Island")],
          ["Il territorio di Big Mom.", "Ci si arriva con il Pass per Whole Cake Island (ricompensa di Jack, o si crafta: torta, 4 oro, 4 diamanti)."], ["jack"]),
        Q("biscuits", "I soldati di biscotto", "trama", [K("minepiece:biscuit_warrrior", 30)],
          ["L'esercito di Cracker."], ["wci"]),
        Q("cracker", "Charlotte Cracker", "mini", [K("minepiece:charlotte_cracker")], ["Il generale dolce dalle braccia infinite."], ["biscuits"]),
        Q("future", "Visione del futuro", "haki", [A("voidcentury:future_sight", "Visione del futuro")],
          ["Serve Osservazione 10 e una taglia di 500M. Senza, Katakuri è quasi imbattibile."], ["cracker"]),
        Q("katakuri", "Boss: Charlotte Katakuri", "boss", [K("minepiece:charlotte_katakuri")],
          ["Lo scontro nel mondo degli specchi. Boss di gruppo."], ["future"]),
        Q("perospero", "Fuga da Totland", "mini", [K("minepiece:charlotte_perospero")],
          ["Il fratello maggiore delle caramelle."], ["katakuri"]),
        Q("bigmom", "Big Mom", "event", [C("Sono sfuggito a Big Mom")],
          ["Charlotte Linlin vi insegue: scappate. Si affronta a Wano."], ["perospero"], col=2),
        Q("grade1500", "Una taglia da 1,5 miliardi", "haki", [A("minepiece:grade_1500_m", "Taglia di 1,5B")],
          ["Raggiungi 1,5 miliardi: sblocca Ryuo e l'Infusione di Haoshoku."], ["perospero"]),
        Q("daily", "Pasticceria di guerra", "daily", [K("minepiece:biscuit_warrrior", 20)], ["Quest ripetibile."], [], col=-2),
        Q("snack", "Sfida bonus: Charlotte Snack", "duel", [K("minepiece:charlotte_snack")],
          ["Nel manga lo sconfigge Urouge, fuori scena."], ["wci"], col=3),
        Q("duel_mink", "Duello: i due Re di Zou", "duel", [K("minepiece:nekomamushi"), K("minepiece:inuarashi")],
          ["Nekomamushi e Inuarashi."], ["jack"], col=3),
    ],
})

# ------------------------------------------------------------------ 14
ARCS.append({
    "key": "a14", "file": "cp_14_wano", "title": "14. Wano, atti 1-2",
    "sub": "Livello consigliato 79+ · Capitoli 909-~980", "icon": "minecraft:cherry_sapling", "bounty": 500 * M,
    "quests": [
        Q("wano", "Il paese dei samurai", "trama", [D("voidcentury:wano", "Entra a Wano")],
          ["Wano è chiusa al mondo: entra nella dimensione di Wano.", "Livello consigliato: 79. Osservazione 10, Armamento 8-9."]),
        Q("gifters", "I Gifters", "trama", [K("mineminenomi:pirate_brute", 25), K("mineminenomi:pirate_notorious_captain", 3)],
          ["I soldati di Kaido con i frutti artificiali."], ["wano"]),
        Q("stars", "Le Superstar", "mini", [K("minepiece:page_one"), K("minepiece:ulti")],
          ["I due fratelli dinosauro."], ["gifters"]),
        Q("ryuo", "Ryuo", "haki", [A("voidcentury:ryuo", "Ryuo")],
          ["Nella prigione di Udon Rufy impara a colpire dall'interno. Serve 1,5B di taglia."], ["stars"]),
        Q("kaido1", "La prima sconfitta", "event", [C("Ho affrontato Kaido a Kuri")],
          ["Kaido ti abbatte con un colpo. La quest si completa anche perdendo."], ["gifters"], col=2),
        Q("nova", "Le Supernove di Kaido", "mini", [K("minepiece:x_drake"), K("minepiece:scratchmen_apoo")],
          ["Drake e Apoo lavorano per i Pirati delle Cento Bestie."], ["ryuo"], col=1),
        Q("whoswho", "Who's Who", "mini", [K("minepiece:whos_who")], ["L'ex agente del CP9, tigre dai denti a sciabola."], ["ryuo"]),
        Q("jack", "Boss: Jack la Siccità", "boss", [K("minepiece:jack")], ["Il ritorno di Jack, in forma di mammut."], ["whoswho"]),
        Q("daily", "Pattuglie delle Cento Bestie", "daily", [K("mineminenomi:pirate_brute", 20)], ["Quest ripetibile."], [], col=-2),
        Q("scabbards", "I Foderi Rossi", "duel",
          [K("minepiece:kinemon"), K("minepiece:denjiro"), K("minepiece:kikunojo"), K("minepiece:kawamatsu"),
           K("minepiece:ashura_doji")],
          ["I samurai di Oden. Nel manga sono alleati."], ["wano"], col=3),
        Q("oden", "Il diario di Oden", "duel", [K("minepiece:kouzuki_oden")], ["Flashback: Kozuki Oden."], ["scabbards"], col=3),
        Q("ryuma", "La leggenda di Ryuma", "duel", [K("minepiece:ryuma_human")], ["Il samurai leggendario di Wano."], ["wano"], col=4),
        Q("yamato", "Duello: Yamato", "duel", [K("minepiece:yamato")], ["Il figlio di Kaido che vuole essere Oden."], ["ryuo"], col=4),
        Q("killer", "Duello: Killer", "duel", [K("minepiece:killer")], ["Killer, ridotto a ridere da un frutto SMILE."], ["gifters"], col=4),
    ],
})

# ------------------------------------------------------------------ 15
ARCS.append({
    "key": "a15", "file": "cp_15_onigashima", "title": "15. Onigashima",
    "sub": "Livello consigliato 84+ · Capitoli ~980-1057", "icon": "minecraft:dragon_head", "bounty": 1 * B,
    "quests": [
        Q("oni", "Il raid di Onigashima", "trama", [S("voidcentury:onigashima", "Onigashima")],
          ["L'isola fortezza di Kaido.", "Livello consigliato: 84. Armamento e Osservazione 10, Ryuo e Infusione."]),
        Q("army", "La festa del fuoco", "trama", [K("mineminenomi:pirate_brute", 30), K("mineminenomi:pirate_notorious_captain", 5)],
          ["Sfonda l'esercito delle Cento Bestie."], ["oni"]),
        Q("queen", "Queen la Peste", "mini", [K("minepiece:queen")], ["Una delle Tre Calamità."], ["army"]),
        Q("king", "King l'Incendio", "mini", [K("minepiece:king")], ["Il braccio destro di Kaido."], ["queen"]),
        Q("cp0", "Il CP0 sul tetto", "mini", [K("hakminepiece:guernika_cp_0")], ["Guernika del CP0 osserva lo scontro."], ["army"], col=1),
        Q("infusion", "Infusione di Haoshoku", "haki", [A("voidcentury:haoshoku_infusion", "Infusione di Haoshoku")],
          ["Kaido e Big Mom vanno colpiti con l'Haki del Re. Serve 1,5B di taglia."], ["king"]),
        Q("bigmom", "Boss: Big Mom", "boss", [K("minepiece:charlotte_linlin_wano_country")],
          ["Charlotte Linlin a Onigashima. Imperatrice: serve un gruppo grande."], ["infusion"]),
        Q("kaido", "Boss: Kaido delle Cento Bestie", "boss", [K("minepiece:kaidou")],
          ["La creatura più forte del mondo. Raid di tutto il server.", "Ricompensa: taglia fino a 3B."], ["bigmom"]),
        Q("ryokugyu", "Il Toro Verde", "event", [C("Sono sopravvissuto a Ryokugyu")],
          ["Ryokugyu arriva a Wano: sopravvivi finché Shanks non lo ferma."], ["kaido"], col=2),
        Q("grade3000", "Una taglia da 3 miliardi", "haki", [A("minepiece:grade_3000_m", "Taglia di 3B")],
          ["Raggiungi 3 miliardi, come un Imperatore."], ["kaido"]),
        Q("daily", "Resti delle Cento Bestie", "daily", [K("mineminenomi:pirate_notorious_captain", 3), K("mineminenomi:pirate_brute", 10)],
          ["Quest ripetibile."], [], col=-2),
        Q("duel_crew", "Duello: la ciurma a Onigashima", "duel",
          [K("minepiece:luffy_wano_country"), K("minepiece:zoro_onigashima"), K("minepiece:sanji_onigashima")],
          ["Rufy, Zoro e Sanji di Wano."], ["oni"], col=3),
        Q("duel_law", "Duello: Law di Wano", "duel", [K("minepiece:trafalgar_d_water_law_wano_country")], ["Il chirurgo che sconfigge Big Mom."], ["oni"], col=3),
        Q("duel_ryokugyu", "Sfida: Ryokugyu", "duel", [K("minepiece:ryokugyu")], ["Per chi vuole davvero batterlo."], ["ryokugyu"], col=4),
    ],
})

# ------------------------------------------------------------------ 16
ARCS.append({
    "key": "a16", "file": "cp_16_egghead", "title": "16. Egghead e Hachinosu",
    "sub": "Livello consigliato 88+ · Capitoli 1058-1125", "icon": "minecraft:egg", "bounty": 500 * M,
    "quests": [
        Q("egg", "L'isola del futuro", "trama", [S("voidcentury:egghead", "Egghead")],
          ["Il laboratorio di Vegapunk.", "Livello consigliato: 88. Tutti gli Haki al massimo."]),
        Q("haki_max", "Haki al massimo", "haki", [A("minepiece:skill_armament_haki_max", "Armamento al massimo"),
                                                   A("minepiece:skill_observation_haki_max", "Osservazione al massimo")],
          ["Gli Astri di Saggezza si rigenerano: servono Haki al massimo, Ryuo e Infusione."], ["egg"], col=1),
        Q("seraphim", "I Seraphim", "mini", [K("minepiece:s_hawk"), K("minepiece:s_snake"), K("minepiece:s_bear"), K("minepiece:s_shark")],
          ["S-Hawk, S-Snake, S-Bear e S-Shark."], ["egg"]),
        Q("cp0", "Il CP0", "mini", [K("minepiece:lucci_cp_0"), K("minepiece:kaku_cp_0")], ["Lucci e Kaku sono tornati."], ["seraphim"]),
        Q("stussy", "Stussy", "mini", [K("minepiece:stussy")], ["La regina del mondo sotterraneo."], ["cp0"], col=1),
        Q("fleet", "La flotta dei vice-ammiragli", "mini", [K("minepiece:doll"), K("minepiece:bluegrass"), K("minepiece:red_king")],
          ["La Marina circonda Egghead."], ["cp0"], note=MARINE_NOTE),
        Q("kizaru", "Boss: Kizaru di Egghead", "boss", [K("voidcentury:kizaru_egghead")],
          ["Kizaru combattuto tra il dovere e l'amicizia."], ["fleet"], note=MARINE_NOTE),
        Q("saturn", "Saturn", "mini", [K("voidcentury:saturn")], ["Il primo degli Astri di Saggezza."], ["kizaru"]),
        Q("elders", "Boss: gli Astri di Saggezza", "boss",
          [K("voidcentury:warcury_beast"), K("voidcentury:ju_peter_beast"), K("voidcentury:marcus_mars_beast"),
           K("voidcentury:nusjuro_beast")],
          ["Le forme bestia di Warcury, Ju Peter, Mars e Nusjuro. Raid di server.",
           "Ricompensa: il Pass per Elbaph."], ["saturn"], items=[("crazypiece:elbaph_pass", 1)]),
        Q("hachi", "Hachinosu", "trama", [K("minepiece:kuzan"), K("minepiece:shiryu_2")],
          ["Garp attacca l'isola dei Pirati di Barbanera. Sconfiggi Kuzan e Shiryu."], ["egg"], col=2),
        Q("hachi2", "La ciurma di Barbanera", "trama", [K("minepiece:jesus_burgess_2"), K("minepiece:van_augur_2")],
          ["Burgess e Augur a Hachinosu."], ["hachi"], col=2),
        Q("daily", "Assedio di Egghead", "daily", [K("minepiece:pacifista", 5), K("mineminenomi:marine_vice_admiral", 1)],
          ["Quest ripetibile."], [], col=-2, note=MARINE_NOTE),
        Q("elders_human", "Sfida: gli Astri in forma umana", "duel",
          [K("voidcentury:warcury"), K("voidcentury:ju_peter"), K("voidcentury:marcus_mars"), K("minepiece:ethanbaron_v_nusjuro")],
          ["Facoltativa."], ["saturn"], col=3),
        Q("duel_garp", "Duello: Garp e Koby", "duel", [K("minepiece:monkey_d_garp_2"), K("minepiece:coby_2"), K("minepiece:helmeppo_2")],
          ["Gli eroi della Marina a Hachinosu."], ["hachi"], col=4),
        Q("duel_crew", "Duello: la ciurma a Egghead", "duel",
          [K("voidcentury:luffy_egghead"), K("voidcentury:zoro_egghead"), K("voidcentury:sanji_egghead")],
          ["Rufy (Gear 5), Zoro e Sanji."], ["egg"], col=4),
        Q("lilith", "Duello: Lilith", "duel", [K("minepiece:lilith")], ["Uno dei satelliti di Vegapunk."], ["egg"], col=4),
    ],
})

# ------------------------------------------------------------------ 17
ARCS.append({
    "key": "a17", "file": "cp_17_elbaph", "title": "17. Elbaph",
    "sub": "Livello consigliato 92+ · Capitoli 1126+", "icon": "minecraft:oak_sapling", "bounty": 500 * M,
    "quests": [
        Q("elbaph", "La terra dei giganti", "trama", [D("crazypiece:elbaph", "Arriva a Elbaph")],
          ["Il paese dei guerrieri giganti.", "Ci si arriva con il Pass per Elbaph (ricompensa degli Astri di Saggezza, o si crafta: arbusto di quercia, 4 oro, 4 diamanti).", "Livello consigliato: 92."]),
        Q("redhair", "La Ciurma del Rosso", "mini",
          [K("minepiece:benn_beckman_2"), K("minepiece:lucky_roux_2"), K("minepiece:yasopp_2")],
          ["Sulla costa di Elbaph i Pirati del Rosso fermano chi arriva (capitolo 1079)."], ["elbaph"], col=1),
        Q("nightmares", "Gli incubi", "trama",
          [K("voidcentury:nightmare_wolf", 10), K("voidcentury:nightmare_bear", 5), K("voidcentury:nightmare_draugr", 5)],
          ["Creature degli incubi invadono Elbaph."], ["elbaph"]),
        Q("knights1", "I Cavalieri Divini", "mini", [K("minepiece:gunko"), K("voidcentury:sommers")],
          ["Gunko e Sommers."], ["nightmares"]),
        Q("killingham", "Killingham", "mini",
          [K("voidcentury:killingham"), K("voidcentury:killingham_armor"), K("voidcentury:killingham_kirin")],
          ["Il cavaliere in tutte le sue forme."], ["knights1"]),
        Q("shamrock", "Figarland Shamrock", "mini", [K("minepiece:shamrock")], ["Il capo dei Cavalieri Divini sul campo."], ["killingham"], col=1),
        Q("harald", "Harald", "mini", [K("voidcentury:harald")], ["Flashback: il vecchio re di Elbaph."], ["killingham"]),
        Q("ragnir", "Il martello Ragnir", "mini", [K("voidcentury:ragnir")], ["Ragnir sceglie il suo padrone."], ["harald"]),
        Q("loki", "Loki, il principe maledetto", "mini", [K("voidcentury:loki"), K("voidcentury:loki_hybrid")],
          ["Il figlio di Harald."], ["ragnir"]),
        Q("nidhogg", "Boss: Nidhogg", "boss", [K("voidcentury:nidhogg")], ["Il drago di Loki. Raid di server."], ["loki"]),
        Q("daily", "Caccia agli incubi", "daily", [K("voidcentury:nightmare_wolf", 10), K("voidcentury:nightmare_draugr", 5)],
          ["Quest ripetibile."], [], col=-2),
        Q("giants", "Duello: Dorry e Brogy", "duel", [K("minepiece:dorry"), K("minepiece:brogy")],
          ["I vecchi giganti di Little Garden."], ["elbaph"], col=3),
        Q("gerd", "Duello: Gerd", "duel", [K("hakminepiece:gerd")], ["La medica dei Nuovi Pirati Giganti."], ["elbaph"], col=3),
        Q("redhair2", "Sfida: il resto della Ciurma del Rosso", "duel",
          [K("minepiece:building_snake_2"), K("minepiece:hongo_2"), K("minepiece:bonk_punch_2"), K("minepiece:lime_juice_2"),
           K("minepiece:gab_2"), K("minepiece:rockstar")],
          ["Facoltativa."], ["redhair"], col=3),
        Q("shanks_god", "Sfida: Shanks (Cavalieri Divini)", "duel", [K("minepiece:shanks_knightsof_god")],
          ["Identità del mob da verificare."], ["shamrock"], col=4),
        Q("duel_crew", "Duello: la ciurma a Elbaph", "duel",
          [K("voidcentury:luffy_elbaph"), K("voidcentury:zoro_elbaph"), K("voidcentury:sanji_elbaph")],
          ["Rufy, Zoro e Sanji di Elbaph."], ["elbaph"], col=4),
    ],
})

# ------------------------------------------------------------------ 18
ARCS.append({
    "key": "a18", "file": "cp_18_god_valley", "title": "18. God Valley",
    "sub": "Livello consigliato 95+ · Flashback dell'arco di Elbaph", "icon": "minecraft:golden_apple", "bounty": 500 * M,
    "quests": [
        Q("gv", "L'isola degli dèi", "trama", [K("voidcentury:shiki"), K("voidcentury:stussy_rocks")],
          ["Il flashback di God Valley: Shiki e Stussy dei Pirati del Rocks.", "Livello consigliato: 95."]),
        Q("young", "I futuri Imperatori", "mini",
          [K("voidcentury:kaido_young"), K("voidcentury:linlin_young"), K("voidcentury:edward_newgate_young")],
          ["Kaido, Linlin e Newgate da giovani."], ["gv"]),
        Q("garling", "Il Cavaliere Garling", "mini", [K("voidcentury:garling")], ["Il campione dei Draghi Celesti."], ["young"]),
        Q("roger_garp", "Roger e Garp", "mini", [K("hakminepiece:roger_2"), K("minepiece:monkey_d_garp")],
          ["I due che a God Valley si allearono contro Rocks. Pirati e Marina possono sceglierne uno solo spuntando la quest."],
          ["young"], col=1),
        Q("rocks", "Boss: Rocks D. Xebec", "boss", [K("voidcentury:rocks_xebec")],
          ["Il pirata che volle diventare re del mondo. Raid di server."], ["garling"]),
        Q("daily", "Il campo di battaglia", "daily", [K("mineminenomi:pirate_notorious_captain", 3), K("mineminenomi:marine_vice_admiral", 1)],
          ["Quest ripetibile."], [], col=-2),
    ],
})

# ------------------------------------------------------------------ 19
ARCS.append({
    "key": "a19", "file": "cp_19_saga_finale", "title": "19. Saga finale (oltre il manga)",
    "sub": "Livello consigliato 98+ · Non ancora nel manga", "icon": "minecraft:nether_star", "bounty": 1 * B,
    "quests": [
        Q("yonko", "I nuovi Imperatori", "mini", [K("minepiece:marshall_d_teach_four_emperors"), K("minepiece:shanks_four_emperors")],
          ["Barbanera e Shanks.", "Questo arco non è ancora nel manga: è il finale proposto dalle mod."]),
        Q("crossguild", "La Cross Guild", "mini", [K("minepiece:crocodile_cross_guild"), K("minepiece:mihawk_cross_guild")],
          ["Crocodile e Mihawk mettono taglie sui marine."], [], col=1),
        Q("akainu", "Il Grand'Ammiraglio", "mini", [K("minepiece:akainu_fleet_admira")], ["Akainu al comando della Marina."], [], col=2,
          note=MARINE_NOTE),
        Q("imu1", "Il trono vuoto", "trama", [K("voidcentury:gunko_imu")], ["Imu si impossessa di Gunko."], ["yonko"]),
        Q("imu2", "Imu, seconda e terza forma", "mini", [K("voidcentury:imu_second_form"), K("voidcentury:imu_third_form")],
          ["Il sovrano nascosto del mondo."], ["imu1"]),
        Q("imu", "Boss finale: Imu", "boss", [K("voidcentury:imu_true_form"), K("voidcentury:imu_god_form")],
          ["La vera forma e la forma divina di Imu. Raid di server."], ["imu2"]),
        Q("nika", "Duello finale: Nika Oscuro", "duel", [K("voidcentury:luffy_dark_nika")], ["La versione oscura di Nika."], ["imu"], col=3),
        Q("legends", "Le leggende", "duel",
          [K("minepiece:gol_d_roger"), K("minepiece:edward_newgate_heyday"), K("minepiece:silvers_rayleigh"), K("minepiece:scopper_gaban")],
          ["Roger, Barbabianca nel fiore degli anni, Rayleigh e Gaban."], [], col=3),
        Q("redhair", "La Ciurma del Rosso al completo", "duel",
          [K("minepiece:benn_beckman"), K("minepiece:lucky_roux"), K("minepiece:yasopp"), K("minepiece:building_snake"),
           K("minepiece:hongo"), K("minepiece:bonk_punch"), K("minepiece:lime_juice"), K("minepiece:gab")],
          ["Facoltativa."], ["yonko"], col=4),
        Q("daily", "Taglie della fine del mondo", "daily", [K("mineminenomi:marine_vice_admiral", 2), K("mineminenomi:pirate_notorious_captain", 3)],
          ["Quest ripetibile."], [], col=-2),
    ],
})

# ------------------------------------------------------------------ Film (events, outside manga order)
ARCS.append({
    "key": "film", "file": "cp_20_film", "title": "Eventi: i Film",
    "sub": "Non canonici, da aprire come eventi del server", "icon": "minecraft:jukebox", "bounty": 100 * M,
    "quests": [
        Q("strong", "Strong World", "boss", [K("voidcentury:shiki"), K("minepiece:dr_indigo")],
          ["Il Leone d'Oro Shiki e il dottor Indigo."]),
        Q("filmz", "Film Z", "boss", [K("minepiece:zephyr")], ["Z, l'ex ammiraglio dal braccio d'acciaio."], [], col=1),
        Q("red", "Film Red", "trama", [K("minepiece:note_warrior_1", 10), K("minepiece:note_warrior_2", 10)],
          ["I soldati di note del mondo di Uta."], [], col=2),
        Q("uta", "Uta", "boss", [K("minepiece:uta")], ["La cantante più famosa del mondo."], ["red"], col=2),
        Q("luffy_red", "Duello: Rufy di Film Red", "duel", [K("hakminepiece:luffy_film_red")], ["Facoltativa."], ["uta"], col=3),
    ],
})
