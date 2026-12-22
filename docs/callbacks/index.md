# Callback context values

`CallbackHandler` subscribes to provided events and runs the matching data-pack callbacks
(folders under `data/<namespace>/callbacks/<event>/`).

There are some special cases for subfolders named `client` or `pokeball`.

* callbacks in `client` folder will run client side only
* callbacks in `pokeball` folder will run only for pokeballs

For example, `cobblemon:pokemon_captured` exposes `pokemon`, so a callback can use `pokemon.level` etc.;
`cobblemon:friendship_updated` exposes `new_friendship`. This document lists every value exposed this way.

## Cobblemon events

### Pokémon

#### `cobblemon:starter_chosen`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct or `0.0` when absent | The player who chose the starter. |
| `pokemon` | Pokemon struct | The starter Pokémon that was chosen. |

#### `cobblemon:pokemon_captured`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon that was captured. |
| `player` | Player struct | The player who made the capture. |
| `poke_ball` | PokeBall struct | The empty Poké Ball entity that performed the capture. |
| `item` | ItemLike struct | The Poké Ball item (as a registry holder). |
| `stack` | ItemStack struct | The item stack of the Poké Ball used. |

#### `cobblemon:pokemon_healed`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon being healed. |
| `amount` | float | HP amount healed; `-1.0` means a full heal. |
| `source` | string | The healing source (e.g. force, berry, potion). |

#### `cobblemon:pokemon_aspects_changed`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct or `0.0` when absent | The owner of the Pokémon, if the owner could be resolved. |
| `pokemon` | Pokemon struct | The Pokémon whose aspects changed. |

#### `cobblemon:level_up`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon that leveled up. |
| `old_level` | float | Level before the gain. |
| `new_level` | float | Level that will be reached (modifiable via `set_new_level`). |

#### `cobblemon:friendship_updated`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon whose friendship changed. |
| `new_friendship` | float | The new friendship value (modifiable via `set_new_friendship`). |

#### `cobblemon:fullness_updated`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon whose fullness changed. |
| `new_fullness` | float | The new fullness value (modifiable via `set_new_fullness`). |

#### `cobblemon:hyper_trained_iv_pre` / `cobblemon:hyper_trained_iv_post`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon being hyper trained. |
| `stat` | string | The stat whose IV is being hyper trained. |
| `value` | float | The IV value being set (pre: mutable; post: final). |

#### `cobblemon:ev_gained_pre` / `cobblemon:ev_gained_post`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon gaining EVs (from the EV source). |
| `stat` | string | The stat receiving the EVs. |
| `amount` | float | EVs gained (pre: mutable via `set_amount`). |
| `source` | string | `battle`, `interaction`, a sidemod id, or `unknown`. |

#### `cobblemon:experience_gained_pre`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon gaining experience. |
| `source` | string | `battle`, `interaction`, `command`, a sidemod id, or `unknown`. |
| `experience` | float | Experience about to be gained (modifiable via `set_amount`). |

#### `cobblemon:experience_gained_post`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon that gained experience. |
| `source` | string | `battle`, `interaction`, `command`, a sidemod id, or `unknown`. |
| `experience` | float | Experience that was gained. |
| `previous_level` | float | Level before the gain. |
| `current_level` | float | Level after the gain. |

#### `cobblemon:pokemon_fainted`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon that fainted. |
| `fainted_timer` | float | The faint timer value. |

#### `cobblemon:pokemon_gained`

| Key | Type | Explanation |
|---|---|---|
| `player_id` | string | UUID string of the player who gained the Pokémon. |
| `player` | Player struct or `0.0` when absent | The player who gained the Pokémon, if online. |
| `pokemon` | Pokemon struct | The Pokémon that was gained. |

#### `cobblemon:pokemon_seen`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct | The player who saw the Pokémon. |
| `pokemon` | Pokemon struct | The Pokémon that was seen. |

#### `cobblemon:pokemon_scanned`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct| The player performing the scan. |
| `pokemon` | Pokemon struct | The Pokémon data obtained from the scan. |
| `disguise` | Pokemon struct or `0.0` when absent | The disguise species, if the scanned Pokémon was disguised. |
| `entity` | Entity struct or `0.0` when absent | The scanned entity itself, when it is a living entity. |
| `is_owned` | `1.0 / 0.0` | Whether the scanned Pokémon is owned by the scanning player. |

#### `cobblemon:pokemon_sent_pre`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The party Pokémon about to be sent out. |
| `position` | string | The world position the Pokémon will be sent out at. |

#### `cobblemon:pokemon_sent_post`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The party Pokémon that was sent out. |
| `pokemon_entity` | Pokemon entity struct | The entity spawned for that Pokémon. |

#### `cobblemon:pokemon_recall_pre` / `cobblemon:pokemon_recall_post`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon being recalled. |
| `old_entity` | Pokemon entity struct, or `"null"` | The entity being removed, or the string `"null"` if there was none. |

#### `cobblemon:pokemon_released_pre` / `cobblemon:pokemon_released_post`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct or `0.0` when absent | The player releasing the Pokémon. |
| `pokemon` | Pokemon struct | The Pokémon being released. |

#### `cobblemon:pokemon_nicknamed`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct or `0.0` when absent | The player attempting the nickname. |
| `nickname` | string | The nickname being applied; `null` when the nickname is being removed. |
| `pokemon` | Pokemon struct | The Pokémon being nicknamed. |

#### `cobblemon:held_item_pre` / `cobblemon:cosmetic_item_pre`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon involved in the item swap. |
| `receiving` | ItemStack struct | The item being received (usually the item that triggered the interaction). |
| `returning` | ItemStack struct | The item being returned (usually the currently held/cosmetic item). |
| `decrement` | `1.0 / 0.0` | Whether the received stack should be decremented. |

#### `cobblemon:held_item_post` / `cobblemon:cosmetic_item_post`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon involved in the item swap. |
| `received` | ItemStack struct | The item that was received and set on the Pokémon (a copy). |
| `returned` | ItemStack struct | The item returned by the swap (a copy). |
| `decremented` | `1.0 / 0.0` | Whether the received stack was decremented. |

#### `cobblemon:fossil_revived`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon revived from the fossil. |
| `player` | Player struct or `0.0` when absent | The player who revived it, if any. |

#### `cobblemon:shoulder_mount`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct or `0.0` when absent | The player mounting the Pokémon. |
| `pokemon` | Pokemon struct | The Pokémon being mounted on the shoulder. |
| `is_left` | `1.0 / 0.0` | Whether it is mounted on the left shoulder. |

#### `cobblemon:collect_egg`

| Key | Type | Explanation |
|---|---|---|
| `male_parent` | Pokemon struct | The male parent of the egg. |
| `female_parent` | Pokemon struct | The female parent of the egg. |
| `player` | Player struct or `0.0` when absent | The player collecting the egg. |

#### `cobblemon:hatch_egg_pre` / `cobblemon:hatch_egg_post`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct or `0.0` when absent | The player whose egg hatched. |

#### `cobblemon:trade_event_pre` / `cobblemon:trade_event_post`

| Key | Type | Explanation |
|---|---|---|
| `trade_participant_1` | Player struct or `0.0` when absent | First trade participant. |
| `trade_participant_2` | Player struct or `0.0` when absent | Second trade participant. |
| `trade_participant_1_pokemon` | Pokemon struct | Pokémon offered by the first participant. |
| `trade_participant_2_pokemon` | Pokemon struct | Pokémon offered by the second participant. |

#### `cobblemon:ride_event_pre` / `cobblemon:ride_event_post`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct | The player mounting (pre) or riding (post) the Pokémon. |
| `pokemon` | Pokemon entity struct | The Pokémon entity being ridden. |

#### `cobblemon:ride_event_apply_stamina`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct | The player riding the Pokémon. |
| `pokemon` | Pokemon entity struct | The Pokémon entity being ridden. |
| `ride_stamina` | float | Current stamina in the `0.0-1.0` range; `-1.0` means infinite (modifiable via `set_ride_stamina` / `set_infinite_stamina`). |

### Evolution

#### `cobblemon:evolution_tested`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon sruct | The Pokémon being tested for evolution. |
| `evolution` | Evolution struct | The evolution being tested. |
| `original_result` | `1.0 / 0.0` | The base result from Cobblemon's own evolution test. |

The final result is exposed/modified with the `result()` and `set_result(…)` functions.

#### `cobblemon:evolution_accepted`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon about to evolve. |
| `evolution` | Evolition struct | The evolution being used. |

#### `cobblemon:evolution_completed`

| Key | Type | Explanation |
|---|---|---|
| `pokemon` | Pokemon struct | The Pokémon resulting from the evolution. |
| `source_pokemon` | Pokemon struct | The Pokémon that was the source of the evolution. |
| `evolution` | Evolution struct | The evolution that was used. |

### Battles

The battle events share a common set of actor-array keys: `players`, `npcs`, and `wild_pokemon` are the actors of
each type in the battle; `battle` is the battle struct.

#### `cobblemon:battle_started_pre` / `cobblemon:battle_started_post`

| Key | Type | Explanation |
|---|---|---|
| `battle` | Battle struct | The battle that is starting. |
| `players` | actor array | Player actors in the battle. |
| `npcs` | actor array | NPC actors in the battle. |
| `wild_pokemon` | actor array | Wild Pokémon actors in the battle. |

#### `cobblemon:battle_victory`

| Key | Type | Explanation |
|---|---|---|
| `battle` | Battle struct | The battle that was won. |
| `winners` | actor array | All winning actors. |
| `losers` | actor array | All losing actors. |
| `was_wild_capture` | `1.0 / 0.0` | Whether the battle ended in a wild capture. |
| `player_winners` / `player_losers` | actor array | Winning/losing player actors. |
| `npc_winners` / `npc_losers` | actor array | Winning/losing NPC actors. |
| `wild_pokemon_winners` / `wild_pokemon_losers` | actor array | Winning/losing wild Pokémon actors. |
| `scriptable_winners` / `scriptable_losers` | actor array | Winning/losing scriptable (MoLang) entity actors. |
| `players` / `npcs` / `wild_pokemon` | actor array | All actors of each type in the battle. |

#### `cobblemon:battle_ended`

| Key | Type | Explanation |
|---|---|---|
| `battle` | Battle struct| The battle that ended. |
| `result` | string | How it ended: `victory`, `capture`, `forfeit`, `fled`, or `stopped`. |
| `has_winner` | `1.0 / 0.0` | Whether the battle had a winner (includes captures and forfeits). |
| `was_victory` / `was_capture` / `was_forfeit` / `was_fled` / `was_stopped` | `1.0 / 0.0` | Which end result occurred. |
| `is_pvw` | `1.0 / 0.0` | Whether it was player vs. wild Pokémon. |
| `is_pvn` | `1.0 / 0.0` | Whether it was player vs. NPC. |
| `is_pvp` | `1.0 / 0.0` | Whether it was player vs. player. |
| `winners` / `losers` | actor array | Winners and losers (only populated when there is a winner). |
| `players` / `npcs` / `wild_pokemon` | actor array | All actors of each type in the battle. |
| `forfeited_by` | Actor struct (optional) | The actor that forfeited; present only for forfeits. |

#### `cobblemon:battle_fainted`

| Key | Type | Explanation |
|---|---|---|
| `battle` | Battle struct | The battle the faint happened in. |
| `players` / `npcs` / `wild_pokemon` | actor array | All actors of each type in the battle. |
| `pokemon` | Pokemon struct | The battle Pokémon that fainted (`BattlePokemon` struct). |
| `context` | Battle struct | The battle context describing how it fainted. |
| `pnx` | string | Battle slot identifier of the fainted Pokémon (Showdown id + slot letter, e.g. `p1a`). |

#### `cobblemon:battle_fled`

| Key | Type | Explanation |
|---|---|---|
| `battle` | Battle struct | The battle that was fled. |
| `players` / `npcs` / `wild_pokemon` | actor array | All actors of each type in the battle. |

#### `cobblemon:forme_change`

| Key | Type | Explanation |
|---|---|---|
| `battle` | Battle struct | The battle where the change occurred. |
| `players` / `npcs` / `wild_pokemon` | actor array | All actors of each type in the battle. |
| `pokemon` | Pokemon struct | The battle Pokémon that changed form. |
| `forme` | string | The name of the form it changed into. |
| `pnx` | string | Battle slot identifier of the Pokémon (e.g. `p1a`). |

#### `cobblemon:mega_evolution` / `cobblemon:zpower_used`

| Key | Type | Explanation |
|---|---|---|
| `battle` | Battle struct | The battle where the move was used. |
| `players` / `npcs` / `wild_pokemon` | actor array | All actors of each type in the battle. |
| `pokemon` | Pokemon struct | The battle Pokémon that Mega Evolved / used the Z-Move. |

#### `cobblemon:terastallization`

| Key | Type | Explanation |
|---|---|---|
| `battle` | Battle struct | The battle where the Terastallization occurred. |
| `players` / `npcs` / `wild_pokemon` | actor array | All actors of each type in the battle. |
| `pokemon` | Pokemon struct | The battle Pokémon that Terastallized. |
| `tera_type` | string | The Tera type that was used. |

### Poké Balls and catching

#### `cobblemon:pokemon_entity_spawn`

| Key | Type | Explanation |
|---|---|---|
| `pokemon_entity` | Pokemon entity struct | The Pokémon entity that was spawned. |
| `pokemon` | Pokemon struct | The Pokémon carried by the spawned entity. |

#### `cobblemon:pokemon_catch_rate_calculated`

| Key | Type | Explanation |
|---|---|---|
| `thrower` | Entity struct | The living entity that threw the Poké Ball. |
| `poke_ball_entity` | Pokeball entity struct | The thrown Poké Ball entity. |
| `pokemon_entity` | Pokemon entity struct | The Pokémon entity being targeted. |
| `catch_rate` | float | The current catch rate (modifiable via `set_catch_rate`). |

#### `cobblemon:poke_ball_capture_calculated`

| Key | Type | Explanation |
|---|---|---|
| `thrower` | Entity struct | The living entity that threw the Poké Ball. |
| `pokemon` | Pokemon entity | The Pokémon entity being captured. |
| `poke_ball` | Poke Ball entity struct | The thrown Poké Ball entity. |
| `is_successful_capture` | `1.0 / 0.0` | Whether the capture calculation succeeded. |
| `is_critical_capture` | `1.0 / 0.0` | Whether it was a critical capture. |

The outcome can be changed with `set_shakes(…)` and `set_critical_capture(…)`.

#### `cobblemon:thrown_pokeball_hit`

| Key | Type | Explanation |
|---|---|---|
| `pokeball` | Pokeball entity struct | The thrown Poké Ball entity. |
| `pokemon` | Pokemon entity | The Pokémon entity that was hit. |

Canceling prevents the capture from starting.

### Drops, farming and berries

#### `cobblemon:loot_dropped`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct or `0.0` when absent | The player targeted by the drops. |
| `entity` | Entity struct or `0.0` when absent | The entity causing the drops, if any. |
| `drops` | DropEntry struct array | The drop entries that will be dropped. |

#### `cobblemon:apricorn_harvested`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct | The player who harvested the Apricorn. |
| `apricorn` | string | The name of the harvested Apricorn. |
| `world` | World struct | The dimension the harvest happened in. |
| `pos` | array of numbers | The block position (`[x, y, z]`) of the harvest. |

#### `cobblemon:berry_harvested`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct | The player who harvested the berry. |
| `berry` | string | The identifier of the berry. |
| `world` | World struct | The dimension the harvest happened in. |
| `pos` | array of numbers | The block position (`[x, y, z]`) of the berry tree. |

### Fishing and cooking

#### `cobblemon:bait_set` / `cobblemon:bait_set_pre`

| Key | Type | Explanation |
|---|---|---|
| `rod` | ItemStack struct | The fishing rod the bait was set on (empty context if no server is available). |
| `bait` | ItemStack struct | The bait that was set on the rod. |

#### `cobblemon:bait_consumed`

| Key | Type | Explanation |
|---|---|---|
| `rod` | ItemStack struct | The fishing rod that consumed the bait. |

#### `cobblemon:pokerod_cast_pre` / `cobblemon:pokerod_cast_post`

| Key | Type | Explanation |
|---|---|---|
| `rod` | ItemStack struct | The fishing rod being cast. |
| `bait` | ItemStack struct | The bait set on the rod. |

#### `cobblemon:pokerod_reel`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct | The player reeling in the rod. |
| `rod` | ItemStack struct | The fishing rod being reeled. |

#### `cobblemon:bobber_spawn_pokemon_pre`

| Key | Type | Explanation |
|---|---|---|
| `rod` | ItemStack struct | The fishing rod attached to the bobber. |

#### `cobblemon:bobber_spawn_pokemon_post`

| Key | Type | Explanation |
|---|---|---|
| `chosen_bucket` | string | The spawn bucket chosen for the Pokémon. |
| `bait` | ItemLike struct | The bait item (as a registry holder). |
| `pokemon_entity` | Pokemon entity struct | The Pokémon entity that was spawned. |

#### `cobblemon:poke_snack_spawn_pokemon_pre` / `cobblemon:poke_snack_spawn_pokemon_post`

No context values.

### Pokédex and PC storage

#### `cobblemon:pokedex_data_changed_pre` / `cobblemon:pokedex_data_changed_post`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player or `0.0` when absent | The player whose Pokédex changed. |
| `pokemon` | Pokemon struct | The Pokémon data that was gained/updated. |
| `disguise` | Pokemon struct or `0.0` when absent | The disguise species, if any. |
| `knowledge` | string | The new Pokédex knowledge level: `unregistered`, `seen`, or `owned`. |
| `pokedex` | Pokedex struct | The Pokédex manager the record belongs to. |

#### `cobblemon:wallpaper_unlocked`

| Key | Type | Explanation |
|---|---|---|
| `pc` | PC struct | The PC whose wallpaper was unlocked. |
| `wallpaper` | Wallpaper struct | The wallpaper that was unlocked. |
| `player` | Player struct or `0.0` when absent | The observing player, if exactly one is online. |
| `players` | array of player structs | All online players observing the PC. |
| `should_notify` | `1.0 / 0.0` | Whether a notification will be sent (modifiable via `set_should_notify`). |

#### `cobblemon:change_pc_box_wallpaper_pre` / `cobblemon:change_pc_box_wallpaper`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct | The player changing the wallpaper. |
| `box` | string | The PC box whose wallpaper is being changed. |
| `wallpaper` | string | The wallpaper location being changed to. |
| `altWallpaper` | string | The alternative wallpaper location, if available. |

Note the camelCase key `altWallpaper`.

---

## Platform events

All platform callbacks use the `cobblemon:` namespace too. Most inherit the base `ServerPlayerEvent` context,
which exposes `player`.

#### `cobblemon:player_logged_in` / `cobblemon:player_logged_out`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct | The player who logged in / out. |

#### `cobblemon:player_tick_pre` / `cobblemon:player_tick_post`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct | The player being ticked. |

#### `cobblemon:server_stopping`

No context values.

#### `cobblemon:advancement_earned`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct | The player who earned the advancement. |
| `advancement` | string | The identifier of the advancement. |

#### `cobblemon:right_clicked_block`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct | The player who clicked the block. |
| `x` / `y` / `z` | float | The block position coordinates. |
| `hand` | string | The hand used (`MAIN_HAND` / `OFF_HAND`). |
| `face` | string (optional) | The block face that was clicked, when there is one. |

#### `cobblemon:right_clicked_entity`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct | The player who clicked the entity. |
| `item` | ItemStack struct | The item used to click the entity. |
| `hand` | string | The hand used (`MAIN_HAND` / `OFF_HAND`). |
| `entity` | Entity struct | The entity that was clicked. |

#### `cobblemon:player_died`

| Key | Type | Explanation |
|---|---|---|
| `player` | Player struct | The player who died. |
