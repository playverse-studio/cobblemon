# Capture effects

Capture effects are extra actions attached to a [Pokeball](./index.md)
through its `effects` array. They run after a successful capture and can either
act immediately or trigger later based on provided callback for particular pokemon caught by the particular effectual ball.

## Effect entry format

Each entry in `effects` is an object:

```json
"effects": [
  {
    "type": "instant",
    "query": "q.pokemon.set_friendship(150.0)"
  }
]
```

| Field | Type | Description |
| --- | --- | --- |
| `type` | string | Effect type: `instant` happens immediately after the catch, `lingering` happens when responsive callback triggers for particular pokemon. |
| `query` | string or string array | MoLang to execute. Can be an inline expression or the resource location of a `.molang` script. Simple expression can be declared as list of lines. |
| `callback` | callback identifier | Required for `lingering` effects: the callback that triggers the effect. You can observe the list of callbacks [here](../callbacks/index.md)|

### Effect queries

`query` accepts the same forms as an expression catch-rate modifier:

```json
"query": "q.pokemon.heal()"
```

```json
"query": "cobblemon:luxury_ball"
```

The second variant resolves to a MoLang script loaded from
`data/<namespace>/molang/`. Scripts are identified by file name, so
`cobblemon:luxury_ball` looks for `data/cobblemon/molang/luxury_ball.molang`.


Subfolders such as `molang/pokeball/` are ignored when resolving the ID.
Multiple statements can be supplied as an array, which is useful for scripts
with more than one line:

```json
"query": [
  "q.pokemon.set_friendship(100.0)",
  "q.pokemon.heal()"
]
```

#### MoLang context

Effect queries run with the captured Pokémon as `q.pokemon`. You can observe available molang function by these links:

[here for pokemon](../../common/src/main/kotlin/com/cobblemon/mod/common/api/molang/function/PokemonMoLangFunctions.kt)

[for living entity](../../common/src/main/kotlin/com/cobblemon/mod/common/api/molang/function/LivingEntityMoLangFunctions.kt)

and for [generic entity](../../common/src/main/kotlin/com/cobblemon/mod/common/api/molang/function/EntityMoLangFunctions.kt)

When the Pokemon is out and in the world, `q.world` and `q.biome` are also
available.

`q.world` is [here](../../common/src/main/kotlin/com/cobblemon/mod/common/api/molang/function/WorldMoLangFunctions.kt)

and `q.biome` is [there](../../common/src/main/kotlin/com/cobblemon/mod/common/api/molang/function/BiomeMoLangFunctions.kt)


When the Pokemon is in battle, `q.battle` is available too, you can observe molang expose by that link: [click me](../../common/src/main/kotlin/com/cobblemon/mod/common/api/molang/function/BattleMoLangFunctions.kt)

## `instant`

Runs immediately after a successful capture, before the Pokémon is added to
the party or storage and before the capture event is posted.

```json
{
  "type": "instant",
  "query": "q.pokemon.set_friendship(150.0)"
}
```

## `lingering`

Does not run at capture time. Instead, it is checked whenever a callback with
the matching ID fires for the captured Pokémon. The Pokémon must no longer be
wild, so effects from a thrown ball can keep acting on it after it has been
caught.

```json
{
  "type": "lingering",
  "callback": "cobblemon:friendship_updated",
  "query": "cobblemon:luxury_ball"
}
```
