# Petty Pigeon

A Minecraft pigeon that remembers what you did. For Minecraft 1.21.1, on both NeoForge and Fabric.

Feed it and it brings you presents. Slap it and it waits for the right moment, flies over your head, and lets go. The flock hears about it too.

![A slapped pigeon flies over the player and splats the screen, then a pigeon steals a diamond sword and flies away with it](docs/pigeon.gif)

## The rules

Every pigeon keeps a score for every player, from -100 to 100.

| You do this | Score | What happens |
|---|---|---|
| Give it bread, seeds or a cookie | +15, or +7 if it's offended | At 30 you're a friend: it brings you small presents |
| Slap it | -40 | At -30 it's offended: it bombs you from above |
| Slap it again | -40 | At -70 you're a sworn enemy: it also steals what you're holding |
| Slap another pigeon while it watches | -20 | Word spreads |
| Kill another pigeon while it watches | -60 | Word spreads faster |
| Nothing, for 20 seconds | +1, only if it's angry | It forgives. Slowly |

## Every bad thing has a good side

This is the idea behind the mod: being bombed should make you laugh, and sometimes it should even be useful.

- **Droppings cover your screen, but bring good luck.** Italians say that about pigeons, so the game gives you a minute of Luck. Water washes your face.
- **Droppings feed crops**, like bone meal. A farmer may want an angry pigeon above the field.
- **A thief always gives the item back**: for bread, for another slap, or after 40 seconds, when it gets bored.
- **You can hide.** A roof stops the bombs. A carved pumpkin on your head means it has no idea who you are.

Server owners can turn off the stealing with the `mobGriefing` game rule. The presents are a loot table, so a data pack can change them.

## How the code is organised

- [`Grudges`](common/src/main/java/yna/pettypigeon/Grudges.java) holds all the reputation rules and no Minecraft code, so [its tests](common/src/test/java/yna/pettypigeon/GrudgesTest.java) run without the game.
- [`Pigeon`](common/src/main/java/yna/pettypigeon/Pigeon.java) is the creature. The three things it can do to you are in [`goal`](common/src/main/java/yna/pettypigeon/goal), and share one small base class.
- `fabric` and `neoforge` only contain what is different between the two loaders. They compile the same `common` code.
- [`PigeonGameTests`](common/src/main/java/yna/pettypigeon/PigeonGameTests.java) runs inside a real server on both loaders. One of them offends a pigeon and then waits for its revenge, from take-off to splat.
- The model and animations use [GeckoLib](https://github.com/bernie-g/geckolib) and open in Blockbench. [`make_assets.py`](tools/make_assets.py) draws them.

```
./gradlew build
./gradlew :fabric:runGametest
./gradlew :neoforge:runGameTestServer
```

To play, you need GeckoLib for 1.21.1. On Fabric you also need Fabric API.

## Who made it

Directed by YNA, from Conegliano, Italy, who chose the idea and the tone. The code, the assets and the detailed rules were made with an AI coding tool, Claude Code, and checked with the tests above and by filming the pigeon in the real game.

You can read the code and play the mod for free. Please don't publish it again: see the [license](LICENSE.md).

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
