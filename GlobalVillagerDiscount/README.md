# GlobalVillagerDiscount (Paper 1.21.8)

This plugin mirrors **vanilla curing discounts** but applies them **globally** so **every player** (even offline ones) gets the same discount as the curer.

## How it works
- When a Zombie Villager is *cured* into a Villager, we wait 1 tick so vanilla finishes updating.
- We try to detect the *curing player* (Paper API's `EntityTransformEvent#getTransformers()`).
- We read the Villager's **reputation** value for the curer and then **set that same value** for **all players** (`Villager#setReputation`).
- If we can't detect the curer (API differences), we apply a sane vanilla-like default reputation of **25** to all players.
- The reputation lives on the villager and persists like vanilla (no databases, no commands).

## Build (Replit or local Maven)
- Open the project (Replit: "Java with Maven") and run:
```
mvn -q -e -U package
```
- Output JAR: `target/GlobalVillagerDiscount-1.0-SNAPSHOT.jar`

## Install
- Drop the JAR into your Paper server's `plugins/` folder.
- Restart or `/reload`.

## Notes
- Requires **Paper 1.21.8** or compatible API providing `Villager#getReputation` and `#setReputation`.
- This aims to behave **vanilla-like**; exact internal gossip math may differ by minor versions.
