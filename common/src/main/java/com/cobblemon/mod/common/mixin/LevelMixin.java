/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.mixin;

import com.cobblemon.mod.common.duck.HitboxPartLevelDuck;
import com.cobblemon.mod.common.entity.pokemon.PokemonHitboxPart;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Level.class)
public abstract class LevelMixin implements HitboxPartLevelDuck {
    @Unique
    private final Int2ObjectMap<PokemonHitboxPart> cobblemon$hitboxParts = new Int2ObjectOpenHashMap<>();

    @Override
    public Int2ObjectMap<PokemonHitboxPart> cobblemon$getHitboxParts() {
        return cobblemon$hitboxParts;
    }
}
