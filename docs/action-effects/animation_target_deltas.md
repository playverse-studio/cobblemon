# Animation Target Deltas

The `animation` keyframe takes `targetLocators`, just like `entity_particles`. With it, the Pokémon's own animation knows where the target is.

```json
{
  "type": "animation",
  "animation": ["q.bedrock_stateful('quickattack', 'actor')"],
  "targetLocators": ["root"]
}
```

- `targetLocators`: the first one the target has is used. `root` is its feet, `target` is the front of its body.
- Leave it out and the keyframe works as it always has.

## Moving to the target

Use the `target_*` MoLang in the animation's bone keyframes. This dashes to the target and back:

```json
"root_part": {
  "position": {
    "0.5": [0, 0, 0],
    "0.7": ["q.target_deltax * 16", "q.target_deltay * 16", "-q.target_deltaz * 16"],
    "1.0": ["q.target_deltax * 16", "q.target_deltay * 16", "-q.target_deltaz * 16"],
    "1.3": [0, 0, 0]
  }
}
```

- Only Z is negated.
- `q.` is live, `v.` is fixed when the animation starts.
- Deltas go from the Pokémon's feet to the locator. Its size and rotation are already accounted for.
- To stop short of the target, multiply all three by something like `0.8`.
- Use `root_part`, or a bone whose parents aren't moved, rotated or scaled. `root_part` works on every model.

Particle keyframes in the animation also lock onto the target, measured from the locator they come from.

## Limits

- The deltas are `0` without a target, and go back to `0` when the animation ends.
- Moves with several targets aim at the first one.
- Only the model moves. The hitbox, shadow and name stay put, and the model disappears if the hitbox is off-screen.
- `bedrock_primary` animations fade in and out, which also shrinks the movement. Use `bedrock_stateful`, or `q.curve('one')`.

## Example

Quick Attack: see `quickattack.json` and `quickattack.animation.json`.
