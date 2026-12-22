# Entity Model Effects

`entity_model` is `entity_particles`, but it spawns a model. All the same properties work, plus `aspects` and `lifetime`.

```json
{
  "type": "entity_model",
  "effect": "cobblemon:my_effect",
  "aspects": ["fire"],
  "lifetime": 2,
  "locators": ["special", "target"],
  "targetLocators": ["target"]
}
```

- `effect`: the model's ID from its variations file. Any existing model works.
- `aspects`: optional, for picking a variation or pose.
- `lifetime`: seconds, can be MoLang. Defaults to `1`.

The model plays the animations of its `NONE` pose.

## Moving to the target

Animations can use the same `target_*` and `entity_*` MoLang as particles. `q.` is live, `v.` is fixed at spawn. This reaches the target in 1 second:

```json
"position": [
  "q.target_deltax * 16 * math.min(q.anim_time, 1)",
  "q.target_deltay * 16 * math.min(q.anim_time, 1)",
  "-q.target_deltaz * 16 * math.min(q.anim_time, 1)"
]
```

- Only Z is negated.
- Put this on a bone whose parents aren't moved, rotated or scaled.
- The model's `[0, 0, 0]` is the point that spawns on the source locator and lands on the target locator.
- Loop the animation, with `animation_length` at least as long as `lifetime`.

Particle keyframes in the animation also lock onto the target, measured from the locator they come from.

## Limits

- The model faces the way the source faced at spawn, and doesn't follow the source.
- It lasts its full `lifetime`, even if the source faints.

## Example

Water Gun: see `watergun.json`, and `thrown` in the `substitute` poser and animation files.
