package com.aknoia.crazypiece.integration.tpp;
import java.util.List;
import java.util.Map;

public class TPPAbilitysList {

    public static final List<Map<String, String>> ABILITIES = List.of(
        Map.of(
            "type", "Combat",
            "masteryField", "basecombatmastery",
            "name", "Strike",
            "description", "Do a quick strike forward.",
            "req", "0",
            "icon", "combat1",
            "move", "1"
        ),
        Map.of(
            "type", "Combat",
            "masteryField", "basecombatmastery",
            "name", "Left, Right",
            "description", "Do a left hook followed by a stronger right.",
            "req", "5",
            "icon", "combat2",
            "move", "3"
        ),
        Map.of(
            "type", "Combat",
            "masteryField", "basecombatmastery",
            "name", "Uppercut",
            "description", "Uppercut an enemy, flinging them upward.",
            "req", "15",
            "icon", "combat3",
            "move", "5"
        ),
        Map.of(
            "type", "Combat",
            "masteryField", "basecombatmastery",
            "name", "Downslam",
            "description", "Strike your fists downward, slamming enemies.",
            "req", "25",
            "icon", "combat4",
            "move", "7"
        ),
        Map.of(
            "type", "Combat",
            "masteryField", "basecombatmastery",
            "name", "Sliding Fist",
            "description", "Slide along the ground before doing a heavy strike.",
            "req", "40",
            "icon", "combat5",
            "move", "9"
        ),
        Map.of(
            "type", "Combat",
            "masteryField", "basecombatmastery",
            "name", "Relentless Barrage",
            "description", "Unleash a barrage of fist blows.",
            "req", "50",
            "icon", "combat6",
            "move", "11"
        ),
        Map.of(
            "type", "Blackleg",
            "masteryField", "blacklegmastery",
            "name", "Collier",
            "description", "Kick the target in the neck, stunning them.",
            "req", "0",
            "icon", "bl1",
            "move", "1"
        ),
        Map.of(
            "type", "Blackleg",
            "masteryField", "blacklegmastery",
            "name", "Concasser",
            "description", "Flip up and do a spinning kick downward.",
            "req", "15",
            "icon", "bl2",
            "move", "3"
        ),
        Map.of(
            "type", "Blackleg",
            "masteryField", "blacklegmastery",
            "name", "Joue Shot",
            "description", "Do a hyper-Speed kick forward at a target.",
            "req", "30",
            "icon", "bl3",
            "move", "5"
        ),
        Map.of(
            "type", "Blackleg",
            "masteryField", "blacklegmastery",
            "name", "Party Table",
            "description", "Spin around while kicking dealing aoe damage.",
            "req", "45",
            "icon", "bl4",
            "move", "7"
        ),
        Map.of(
            "type", "Blackleg",
            "masteryField", "blacklegmastery",
            "name", "Anti-Manner",
            "description", "Do an all-out kick upward, flinging enemies and dealing huge damage.",
            "req", "65",
            "icon", "bl5",
            "move", "9"
        ),
        Map.of(
            "type", "Doku",
            "masteryField", "venommastery",
            "name", "Chomp",
            "description", "Strike forward with a hydra head snapping infront.",
            "req", "0",
            "icon", "venom1",
            "move", "1"
        ),
        Map.of(
            "type", "Doku",
            "masteryField", "venommastery",
            "name", "Chloroball",
            "description", "Spit a ball of venom that combusts into poisonous tear gas that blinds.",
            "req", "10",
            "icon", "venom2",
            "move", "3"
        ),
        Map.of(
            "type", "Doku",
            "masteryField", "venommastery",
            "name", "Discharge",
            "description", "Discharge a large burst of venom and poison from your body, flinging enemies.",
            "req", "20",
            "icon", "venom3",
            "move", "5"
        ),
        Map.of(
            "type", "Doku",
            "masteryField", "venommastery",
            "name", "Hydra",
            "description", "Form a hydra behind you and launch their heads forward.",
            "req", "45",
            "icon", "venom4",
            "move", "7"
        ),
        Map.of(
            "type", "Doku",
            "masteryField", "venommastery",
            "name", "Gumo",
            "description", "Create a large venom octopus that expels poison around a very large area.",
            "req", "65",
            "icon", "venom5",
            "move", "9"
        ),
        Map.of(
            "type", "Doku",
            "masteryField", "venommastery",
            "name", "Demon",
            "description", "Transform into a demon made out of extreme venom, changes skills.",
            "req", "95",
            "icon", "venom6",
            "move", "11"
        ),
        Map.of(
            "type", "Dragon",
            "masteryField", "dragonmastery",
            "name", "Violent Thrash",
            "description", "Hit an enemy, followed by a brutal combo.",
            "req", "0",
            "icon", "dragon1",
            "move", "1"
        ),
        Map.of(
            "type", "Dragon",
            "masteryField", "dragonmastery",
            "name", "Bolo Breath",
            "description", "Charge up and launch a gigantic beam of destructive fire.",
            "req", "20",
            "icon", "dragon2",
            "move", "3"
        ),
        Map.of(
            "type", "Dragon",
            "masteryField", "dragonmastery",
            "name", "Tatsumaki",
            "description", "Spin around creating a giant storming cyclone.",
            "req", "45",
            "icon", "dragon3",
            "move", "5"
        ),
        Map.of(
            "type", "Dragon",
            "masteryField", "dragonmastery",
            "name", "Bolo Fury",
            "description", "Launch fireballs into the sky, they then rain down like meteors.",
            "req", "60",
            "icon", "dragon4",
            "move", "7"
        ),
        Map.of(
            "type", "Dragon",
            "masteryField", "dragonmastery",
            "name", "Comet Drop",
            "description", "Fly upward and slam down creating a huge shockwave.",
            "req", "90",
            "icon", "dragon5",
            "move", "9"
        ),
        Map.of(
            "type", "Dragon",
            "masteryField", "dragonmastery",
            "name", "Flaming Drum Dragon",
            "description", "Cowl your body in flames, in this form you burn everything around you.",
            "req", "140",
            "icon", "dragon6",
            "move", "11"
        ),
        Map.of(
            "type", "Mera",
            "masteryField", "meramastery",
            "name", "Higen",
            "description", "Shoot flaming bullets from your fingertips.",
            "req", "0",
            "icon", "higenpng",
            "move", "1"
        ),
        Map.of(
            "type", "Mera",
            "masteryField", "meramastery",
            "name", "Arsenal",
            "description", "Jump into the air, throwing flame lances downward, Shift+Use to cook food.",
            "req", "10",
            "icon", "variantsflamepng",
            "move", "3"
        ),
        Map.of(
            "type", "Mera",
            "masteryField", "meramastery",
            "name", "Hotarubi",
            "description", "Shoot green flame balls forward that track your curser and erupt into flames.",
            "req", "20",
            "icon", "firefliespng",
            "move", "5"
        ),
        Map.of(
            "type", "Mera",
            "masteryField", "meramastery",
            "name", "Jet Dash",
            "description", "Charge up before dashing forward with flames, burning targets.",
            "req", "30",
            "icon", "flamedashpng",
            "move", "7"
        ),
        Map.of(
            "type", "Mera",
            "masteryField", "meramastery",
            "name", "Hiken",
            "description", "Launch a giant flame fist forward for heavy impact.",
            "req", "65",
            "icon", "hikenpng",
            "move", "9"
        ),
        Map.of(
            "type", "Mera",
            "masteryField", "meramastery",
            "name", "Hibashira",
            "description", "Create a spiralling flame piller upward.",
            "req", "85",
            "icon", "hibashirapng",
            "move", "11"
        ),
        Map.of(
            "type", "Mera",
            "masteryField", "meramastery",
            "name", "Entai",
            "description", "Charge up and throw a giant ball of flames downward for a titanic explosion..",
            "req", "125",
            "icon", "enkaipng",
            "move", "13"
        ),
        Map.of(
            "type", "Gomu",
            "masteryField", "gomumastery",
            "name", "Pistol",
            "description", "Launch your first forward with extended range.",
            "req", "0",
            "icon", "gumpistol",
            "move", "1"
        ),
        Map.of(
            "type", "Gomu",
            "masteryField", "gomumastery",
            "name", "Bazooka",
            "description", "Charge up and strike your arms forward, knocking targets away.",
            "req", "10",
            "icon", "gumbazooka",
            "move", "3"
        ),
        Map.of(
            "type", "Gomu",
            "masteryField", "gomumastery",
            "name", "Battle Axe",
            "description", "Stretch your leg up and slam it down.",
            "req", "20",
            "icon", "gumstamp",
            "move", "5"
        ),
        Map.of(
            "type", "Gomu",
            "masteryField", "gomumastery",
            "name", "Rocket",
            "description", "Stretch your arms forward and propell yourself, if contact is made, knockback the target.",
            "req", "30",
            "icon", "gumrocket",
            "move", "7"
        ),
        Map.of(
            "type", "Gomu",
            "masteryField", "gomumastery",
            "name", "Gatling",
            "description", "Unleash a barrage of blows with your rubber fists.",
            "req", "40",
            "icon", "gumgatling",
            "move", "9"
        ),
        Map.of(
            "type", "Gomu",
            "masteryField", "gomumastery",
            "name", "Rifle",
            "description", "Spiral your arm back and dash forward, unspiraling it into the target, blowing them away.",
            "req", "50",
            "icon", "gumrifle",
            "move", "11"
        ),
        Map.of(
            "type", "Goro",
            "masteryField", "goromastery",
            "name", "Beasts",
            "description", "Launch a projectile forward, changed depending on your voltage.",
            "req", "0",
            "icon", "lightninganimals",
            "move", "1"
        ),
        Map.of(
            "type", "Goro",
            "masteryField", "goromastery",
            "name", "Shock",
            "description", "paralyze nearby targets, Sneak use for varient (KARI) Charge up and unleash an AOE shockwave.",
            "req", "10",
            "icon", "thundershock",
            "move", "3"
        ),
        Map.of(
            "type", "Goro",
            "masteryField", "goromastery",
            "name", "Volt Vari",
            "description", "Enter a flying state, if clicked again do an electric burst.",
            "req", "20",
            "icon", "flashingsmash",
            "move", "5"
        ),
        Map.of(
            "type", "Goro",
            "masteryField", "goromastery",
            "name", "El'Thor",
            "description", "Concentrate an electric field, if clicked again strike a huge thunder beam.",
            "req", "40",
            "icon", "elthor",
            "move", "7"
        ),
        Map.of(
            "type", "Goro",
            "masteryField", "goromastery",
            "name", "Mamaragan",
            "description", "Create a giant storm cloud that strikes everyone in a large area.",
            "req", "75",
            "icon", "mamaragan",
            "move", "9"
        ),
        Map.of(
            "type", "Goro",
            "masteryField", "goromastery",
            "name", "Raigo",
            "description", "Charge up a giant compressed thunder cloud and drop it, causing a nuclear sized explosion.",
            "req", "130",
            "icon", "raigo",
            "move", "11"
        ),
        Map.of(
            "type", "Goro",
            "masteryField", "goromastery",
            "name", "Amaru",
            "description", "Turn into the god of Thunder, keeping your volts at max and enabling flight + buffs.",
            "req", "150",
            "icon", "amaru",
            "move", "13"
        ),
        Map.of(
            "type", "Gura",
            "masteryField", "guramastery",
            "name", "Quake",
            "description", "Charge up and launch a shockwave forward for extreme destruction, flinging mobs, sneak use for varient (Concetrate) Shooting a projectile that breaks bones.",
            "req", "0",
            "icon", "gura1",
            "move", "1"
        ),
        Map.of(
            "type", "Gura",
            "masteryField", "guramastery",
            "name", "Rampage",
            "description", "Jump high into the air and slam downward for a huge shockwave, sneak use for varient (Stomp) a super quick jump forward into a slam.",
            "req", "20",
            "icon", "gura2",
            "move", "3"
        ),
        Map.of(
            "type", "Gura",
            "masteryField", "guramastery",
            "name", "Devastate",
            "description", "Do a fierce uppercut followed by a huge shockwave.",
            "req", "40",
            "icon", "gura3",
            "move", "5"
        ),
        Map.of(
            "type", "Gura",
            "masteryField", "guramastery",
            "name", "Head Crush",
            "description", "Grab a target, and focus a shockwave directly into their head.",
            "req", "50",
            "icon", "gura4",
            "move", "7"
        ),
        Map.of(
            "type", "Gura",
            "masteryField", "guramastery",
            "name", "SeaQuake",
            "description", "Do a large smash to your sides, dragging in two tsunami's with its force.",
            "req", "75",
            "icon", "gura5",
            "move", "9"
        ),
        Map.of(
            "type", "Gura",
            "masteryField", "guramastery",
            "name", "Heaven'n'Earth",
            "description", "Grab the air, ripping it down which flips the atmosphere flinging everything.",
            "req", "120",
            "icon", "gura6",
            "move", "11"
        ),
        Map.of(
            "type", "Gura",
            "masteryField", "guramastery",
            "name", "Vicious Rage",
            "description", "Grab a target, throwing them in the air and strike them with an all-out shockwave.",
            "req", "140",
            "icon", "gura7",
            "move", "13"
        ),
        Map.of(
            "type", "Guru",
            "masteryField", "gurumastery",
            "name", "Spin",
            "description", "Fly around temporarily, dealing small damage to targets you run into.",
            "req", "0",
            "icon", "spin1",
            "move", "1"
        ),
        Map.of(
            "type", "Guru",
            "masteryField", "gurumastery",
            "name", "Fan Throw",
            "description", "Grab a target, spinning and throwing them.",
            "req", "10",
            "icon", "spin2",
            "move", "3"
        ),
        Map.of(
            "type", "Guru",
            "masteryField", "gurumastery",
            "name", "Gust",
            "description", "Spin your arms, launching a whirlwind projectile.",
            "req", "25",
            "icon", "spin3",
            "move", "5"
        ),
        Map.of(
            "type", "Guru",
            "masteryField", "gurumastery",
            "name", "Typhoon",
            "description", "Charge up before flying forward at max power, throwing everyone nearby.",
            "req", "45",
            "icon", "spin4",
            "move", "7"
        ),
        Map.of(
            "type", "Leopard",
            "masteryField", "leopardmastery",
            "name", "Prowl",
            "description", "Rush forward with an onslaught of strikes.",
            "req", "0",
            "icon", "leopard1",
            "move", "1"
        ),
        Map.of(
            "type", "Leopard",
            "masteryField", "leopardmastery",
            "name", "Feral",
            "description", "Do a barrage of scratches followed by a dashing strike.",
            "req", "10",
            "icon", "leopard2",
            "move", "3"
        ),
        Map.of(
            "type", "Leopard",
            "masteryField", "leopardmastery",
            "name", "Tail Grab",
            "description", "Grab an enemy with your tail and kick them away.",
            "req", "25",
            "icon", "leopard3",
            "move", "5"
        ),
        Map.of(
            "type", "Leopard",
            "masteryField", "leopardmastery",
            "name", "Ravage",
            "description", "Charge up before launching forward with a powerful pounce.",
            "req", "40",
            "icon", "leopard4",
            "move", "7"
        ),
        Map.of(
            "type", "Leopard",
            "masteryField", "leopardmastery",
            "name", "The Hunt",
            "description", "Vanishing before going on a vicious slaughter of slashes.",
            "req", "55",
            "icon", "leopard5",
            "move", "9"
        ),
        Map.of(
            "type", "Magu",
            "masteryField", "magumastery",
            "name", "Meigo",
            "description", "Rush forward, and strike with a deadly magma punch.",
            "req", "0",
            "icon", "magma1",
            "move", "1"
        ),
        Map.of(
            "type", "Magu",
            "masteryField", "magumastery",
            "name", "Swamp",
            "description", "Turn into magma puddles, moving forward and launch into the air slamming magma down.",
            "req", "15",
            "icon", "magma2",
            "move", "3"
        ),
        Map.of(
            "type", "Magu",
            "masteryField", "magumastery",
            "name", "Hound",
            "description", "Launch a magma projectile in the shape of a Hound.",
            "req", "30",
            "icon", "magma3",
            "move", "5"
        ),
        Map.of(
            "type", "Magu",
            "masteryField", "magumastery",
            "name", "Grand Eruption",
            "description", "Place your hands on the ground, Erupting magma all around you.",
            "req", "50",
            "icon", "magma4",
            "move", "7"
        ),
        Map.of(
            "type", "Magu",
            "masteryField", "magumastery",
            "name", "Volcanic Assault",
            "description", "Launch magma fists into the sky that crash down.",
            "req", "85",
            "icon", "magma5",
            "move", "9"
        ),
        Map.of(
            "type", "Magu",
            "masteryField", "magumastery",
            "name", "Global Decimation",
            "description", "Jump into the air and rocket down, creating a gargantuan magma explosion.",
            "req", "135",
            "icon", "magma6",
            "move", "11"
        ),
        Map.of(
            "type", "Mochi",
            "masteryField", "mochimastery",
            "name", "Mogura Drill",
            "description", "Create a trident of mochi and thrust it with rapid speeds, drilling the target.",
            "req", "0",
            "icon", "mochi1",
            "move", "1"
        ),
        Map.of(
            "type", "Mochi",
            "masteryField", "mochimastery",
            "name", "Better Bazooka",
            "description", "Launch two fists of mochi forward for a heavy strike.",
            "req", "5",
            "icon", "mochi2",
            "move", "3"
        ),
        Map.of(
            "type", "Mochi",
            "masteryField", "mochimastery",
            "name", "Birdlime Mochi",
            "description", "Using a mochi tendril, grab and slam a target before throwing them.",
            "req", "20",
            "icon", "mochi3",
            "move", "5"
        ),
        Map.of(
            "type", "Mochi",
            "masteryField", "mochimastery",
            "name", "Blade Bullets",
            "description", "Blast a minigun of mochi bullets.",
            "icon", "mochi4",
            "req", "30",
            "move", "7"
        ),
        Map.of(
            "type", "Mochi",
            "masteryField", "mochimastery",
            "name", "Better Gatling",
            "description", "Jump into the air and launch a barrag of mochi fists.",
            "req", "55",
            "icon", "mochi5",
            "move", "9"
        ),
        Map.of(
            "type", "Mochi",
            "masteryField", "mochimastery",
            "name", "Yaki Mochi",
            "description", "Launch a heavily propelled mochi fist forward, dragging targets it hits.",
            "req", "70",
            "icon", "mochi6",
            "move", "11"
        ),
        Map.of(
            "type", "Mochi",
            "masteryField", "mochimastery",
            "name", "Buzzcut Mochi",
            "description", "Spin a massive mochi mace around, grabbing targets before slamming it for heavy damage.",
            "req", "110",
            "icon", "mochi7",
            "move", "13"
        ),
        Map.of(
            "type", "Nikyu",
            "masteryField", "nikyumastery",
            "name", "Padho",
            "description", "A 3 sequence skill of projectiles, the third launching 3.",
            "req", "0",
            "icon", "paw1",
            "move", "1"
        ),
        Map.of(
            "type", "Nikyu",
            "masteryField", "nikyumastery",
            "name", "Reflect",
            "description", "Guard with your hand, capable of deflecting ANYTHING with a shockwave.",
            "req", "10",
            "icon", "paw2",
            "move", "3"
        ),
        Map.of(
            "type", "Nikyu",
            "masteryField", "nikyumastery",
            "name", "Vacation",
            "description", "Dash forward, flinging an enemy super far away, if Mirage is set, they're sent to it.",
            "req", "25",
            "icon", "paw3",
            "move", "5"
        ),
        Map.of(
            "type", "Nikyu",
            "masteryField", "nikyumastery",
            "name", "Seismic Stomp",
            "description", "Repel your self into the air, after some time Slam down with a shockwave.",
            "req", "40",
            "icon", "paw4",
            "move", "7"
        ),
        Map.of(
            "type", "Nikyu",
            "masteryField", "nikyumastery",
            "name", "Tsuppari",
            "description", "Ground yourself, before unleashing a massive barrage of projectiles, Sneak use for varient (PSUEDO-URSUS) Jump into the air and launch a huge paw.",
            "req", "65",
            "icon", "paw5",
            "move", "9"
        ),
        Map.of(
            "type", "Nikyu",
            "masteryField", "nikyumastery",
            "name", "Repel",
            "description", "Repel something from the target whether its: Pain, Self Pain, Memories or Actions.",
            "req", "80",
            "icon", "paw6",
            "move", "11"
        ),
        Map.of(
            "type", "Nikyu",
            "masteryField", "nikyumastery",
            "name", "Ursus Shock",
            "description", "Compress air into a small paw and unleash it as it expands into a huge shockwave.",
            "req", "120",
            "icon", "paw7",
            "move", "13"
        ),
        Map.of(
            "type", "Oness",
            "masteryField", "onessmastery",
            "name", "Pound Phoenix",
            "description", "Launch a spiralling projectile of wind.",
            "req", "0",
            "icon", "oness1",
            "move", "1"
        ),
        Map.of(
            "type", "Oness",
            "masteryField", "onessmastery",
            "name", "Blade Barrage",
            "description", "Continue's Slashes, ending with a small dash.",
            "req", "15",
            "icon", "oness2",
            "move", "3"
        ),
        Map.of(
            "type", "Oness",
            "masteryField", "onessmastery",
            "name", "Lions Song",
            "description", "Charge up before doing a hyper-speed dash forward, cutting through the target.",
            "req", "40",
            "icon", "oness3",
            "move", "5"
        ),
        Map.of(
            "type", "Oness",
            "masteryField", "onessmastery",
            "name", "Dragon Blaze",
            "description", "Jump into the air before launching down with an afterimage of a dragon.",
            "req", "60",
            "icon", "oness4",
            "move", "7"
        ),
        Map.of(
            "type", "Ope",
            "masteryField", "opemastery",
            "name", "Scan",
            "description", "Able to scan people in ROOM under specific things, scanned targets are highlighted and your attacks bypass armor.",
            "req", "0",
            "icon", "ope1",
            "move", "15"
        ),
        Map.of(
            "type", "Ope",
            "masteryField", "opemastery",
            "name", "Counter Shock",
            "description", "Grab a target, electrocuting them intensely, stunning them.",
            "req", "20",
            "icon", "ope2",
            "move", "17"
        ),
        Map.of(
            "type", "Ope",
            "masteryField", "opemastery",
            "name", "Injection Shot",
            "description", "Using a sword, charge up before doing a lock-on TP strike attack.",
            "req", "55",
            "icon", "ope3",
            "move", "19"
        ),
        Map.of(
            "type", "Ope",
            "masteryField", "opemastery",
            "name", "Radio Knife",
            "description", "Flip into the air and unleash 5 amputating strikes that burst at the end.",
            "req", "70",
            "icon", "ope4",
            "move", "21"
        ),
        Map.of(
            "type", "Ope",
            "masteryField", "opemastery",
            "name", "MES",
            "description", "Dash forward, if contact is made you grab the targets heart, if used again crush their heart. Executed under 25% HP.",
            "req", "110",
            "icon", "ope5",
            "move", "23"
        ),
        Map.of(
            "type", "Ope",
            "masteryField", "opemastery",
            "name", "Shambles",
            "description", "Swap places with targets in Room you're looking at.",
            "req", "0",
            "icon", "ope6",
            "move", "1"
        ),
        Map.of(
            "type", "Ope",
            "masteryField", "opemastery",
            "name", "Thorn",
            "description", "Erupt a spike from the earth, throwing enemies.",
            "req", "0",
            "icon", "ope7",
            "move", "3"
        ),
        Map.of(
            "type", "Ope",
            "masteryField", "opemastery",
            "name", "Takt",
            "description", "Lift chunks of the earth that can be shambles'd with, if used again launches these where you aim all at once.",
            "req", "20",
            "icon", "ope8",
            "move", "5"
        ),
        Map.of(
            "type", "Ope",
            "masteryField", "opemastery",
            "name", "Amputate",
            "description", "Using a sword, you can launch a projectile that dissects the target, stunning them.",
            "req", "30",
            "icon", "ope9",
            "move", "7"
        ),
        Map.of(
            "type", "Ope",
            "masteryField", "opemastery",
            "name", "Sterban Blade",
            "description", "Disconnect your arm using a sword, Doing a buzz-saw attack in two parts.",
            "req", "50",
            "icon", "ope10",
            "move", "9"
        ),
        Map.of(
            "type", "Ope",
            "masteryField", "opemastery",
            "name", "Jinkaku",
            "description", "Deform everybody in Room, giving them random debuffs and causing cofusion, Buffs Crewmates.",
            "req", "65",
            "icon", "ope11",
            "move", "11"
        ),
        Map.of(
            "type", "Ope",
            "masteryField", "opemastery",
            "name", "Gamma Knife",
            "description", "Grab a target and impale them with a blade of energy, causing erupting power from inside-out.",
            "req", "90",
            "icon", "ope12",
            "move", "13"
        ),
        Map.of(
            "type", "Pika",
            "masteryField", "pikamastery",
            "name", "Light Kick",
            "description", "Launch a lightspeed kick forward that explodes on impact.",
            "req", "0",
            "icon", "pika1",
            "move", "1"
        ),
        Map.of(
            "type", "Pika",
            "masteryField", "pikamastery",
            "name", "Amaterasu",
            "description", "Shine a bright burst of light, blinding enemies, Sneak use to change varient (TELEPORT) A very quick dash skill with 3 uses before cooldown.",
            "req", "5",
            "icon", "pika2",
            "move", "3"
        ),
        Map.of(
            "type", "Pika",
            "masteryField", "pikamastery",
            "name", "Mirror Kick",
            "description", "Use reflected light to teleport upward and unleash a huge kick downward.",
            "req", "25",
            "icon", "pika3",
            "move", "5"
        ),
        Map.of(
            "type", "Pika",
            "masteryField", "pikamastery",
            "name", "Light Kick Vanish",
            "description", "Kick a target up, then unleash a combo of attacks ending with a strong kick.",
            "req", "50",
            "icon", "pika4",
            "move", "7"
        ),
        Map.of(
            "type", "Pika",
            "masteryField", "pikamastery",
            "name", "Jewels of Light",
            "description", "Fly upward and launch a massive barrage of light beams down.",
            "req", "80",
            "icon", "pika5",
            "move", "9"
        ),
        Map.of(
            "type", "Pika",
            "masteryField", "pikamastery",
            "name", "Clone Assault",
            "description", "Create clones of light before jumping and firing them at targets, these clones then combo them and vanish.",
            "req", "100",
            "icon", "pika6",
            "move", "11"
        ),
        Map.of(
            "type", "Tori",
            "masteryField", "torimastery",
            "name", "Blue Blitz",
            "description", "Dash forward with a kick, followed by a barrage and ending with a slam.",
            "req", "0",
            "icon", "tori1",
            "move", "1"
        ),
        Map.of(
            "type", "Tori",
            "masteryField", "torimastery",
            "name", "Ongle",
            "description", "Charge up before doing a hyper-speed Kick forward with for a fatal blow.",
            "req", "10",
            "icon", "tori2",
            "move", "3"
        ),
        Map.of(
            "type", "Tori",
            "masteryField", "torimastery",
            "name", "Pyreapple",
            "description", "Unleash a burst of your flames, healing allies but throwing enemies.",
            "req", "30",
            "icon", "tori3",
            "move", "5"
        ),
        Map.of(
            "type", "Tori",
            "masteryField", "torimastery",
            "name", "Blue Bird",
            "description", "launch a ball of your flames, throwing you back and grabbing targets it hits.",
            "req", "50",
            "icon", "tori4",
            "move", "7"
        ),
        Map.of(
            "type", "Tori",
            "masteryField", "torimastery",
            "name", "Whirlwind",
            "description", "Spin around causing a whirlwind of flames, throwing enemies.",
            "req", "75",
            "icon", "tori5",
            "move", "9"
        ),
        Map.of(
            "type", "Tori",
            "masteryField", "torimastery",
            "name", "Hoo-In",
            "description", "Jump into the air and Launch downward with a focused kick, causing a devastating shockwave.",
            "req", "100",
            "icon", "tori6",
            "move", "11"
        ),
        Map.of(
            "type", "Tori",
            "masteryField", "torimastery",
            "name", "From Ashes",
            "description", "Dash around, grabbing enemies before flying upward and right down with a shockwave, if under 50% health, this heals you.",
            "req", "125",
            "icon", "tori7",
            "move", "13"
        ),
        Map.of(
            "type", "Twoss",
            "masteryField", "twossmastery",
            "name", "Caliber Phoenix",
            "description", "Launch a quick spiralling projectile of sharp wind.",
            "req", "0",
            "icon", "twosword1",
            "move", "1"
        ),
        Map.of(
            "type", "Twoss",
            "masteryField", "twossmastery",
            "name", "Tower Climb",
            "description", "Charge up before doing an upward strike, flinging enemies.",
            "req", "15",
            "icon", "twosword2",
            "move", "3"
        ),
        Map.of(
            "type", "Twoss",
            "masteryField", "twossmastery",
            "name", "Tower: Return",
            "description", "Strike your blades down, sending a force that grabs targets.",
            "req", "35",
            "icon", "twosword3",
            "move", "5"
        ),
        Map.of(
            "type", "Twoss",
            "masteryField", "twossmastery",
            "name", "Rashomon Draw",
            "description", "Charge up before doing a dash strike, executing under 10%.",
            "req", "50",
            "icon", "twosword4",
            "move", "7"
        ),
        Map.of(
            "type", "Twoss",
            "masteryField", "twossmastery",
            "name", "Tiger Hunt",
            "description", "Embody an afterimage of a tiger as you leap forward and do a huge strike.",
            "req", "65",
            "icon", "twosword5",
            "move", "9"
        ),
        Map.of(
            "type", "Zushi",
            "masteryField", "zushimastery",
            "name", "Dominence",
            "description", "Unleash a field of forced gravity, forcing targets to the ground, stopping movement.",
            "req", "0",
            "icon", "zushi1",
            "move", "1"
        ),
        Map.of(
            "type", "Zushi",
            "masteryField", "zushimastery",
            "name", "Fierce Tiger",
            "description", "Focus gravity forwards, blasting everyone away, range is boosted with a sword.",
            "req", "20",
            "icon", "zushi2",
            "move", "3"
        ),
        Map.of(
            "type", "Zushi",
            "masteryField", "zushimastery",
            "name", "Rubble Surf",
            "description", "Ride a piece of earth for flight, on second activation or when Expires, jump off, launching the rock.",
            "req", "35",
            "icon", "zushi3",
            "move", "5"
        ),
        Map.of(
            "type", "Zushi",
            "masteryField", "zushimastery",
            "name", "Terra Storm",
            "description", "Lift and Spin earth around you, also stunning enemies, then blast the earth chunks outward.",
            "req", "55",
            "icon", "zushi4",
            "move", "7"
        ),
        Map.of(
            "type", "Zushi",
            "masteryField", "zushimastery",
            "name", "Global Attraction",
            "description", "Lift massive chunks of earth into the air and nearby enemies, then release for chaos.",
            "req", "80",
            "icon", "zushi5",
            "move", "9"
        ),
        Map.of(
            "type", "Zushi",
            "masteryField", "zushimastery",
            "name", "Extinction Event",
            "description", "Drag a meteor to your location, causing a gigantic explosion, the meteor can be broken however.",
            "req", "130",
            "icon", "zushi6",
            "move", "11"
        )
    );
}