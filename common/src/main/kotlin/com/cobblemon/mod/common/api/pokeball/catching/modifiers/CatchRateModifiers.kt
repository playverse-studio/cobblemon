/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.api.pokeball.catching.modifiers

import com.cobblemon.mod.common.api.pokeball.PokeBalls
import com.cobblemon.mod.common.api.pokeball.catching.CatchRateModifier
import com.cobblemon.mod.common.api.pokemon.status.Status
import com.cobblemon.mod.common.api.tags.CobblemonBiomeTags
import com.cobblemon.mod.common.api.types.ElementalType
import com.cobblemon.mod.common.battles.BattleRegistry

/**
 * A collection of some default usages of [CatchRateModifier]s.
 *
 * @author Licious
 * @since May 7th, 2022
 */
object CatchRateModifiers {
    /**
     * Used by [PokeBalls.DUSK_BALL].
     * Boosts the catch rate by various values depending on the light level.
     * *3 on light level of 0.
     * *1.5 on light level of 7 or lower, excluding 0.
     * *1 otherwise
     */
    val LIGHT_LEVEL = WorldStateModifier { _, entity ->
        when (entity.level().getMaxLocalRawBrightness(entity.blockPosition())) {
            0 -> 3.5F
            in 1..7 -> 3F
            else -> 1F
        }
    }

    /**
     * Used by [PokeBalls.PARK_BALL].
     * Checks if the entity is in a biome valid for the tag [CobblemonBiomeTags.IS_TEMPERATE].
     * If yes boosts the catch rate by *2.5
     */
    val PARK = WorldStateModifier { _, entity ->
        if (entity.level().getBiome(entity.blockPosition()).`is`(CobblemonBiomeTags.IS_TEMPERATE))
            2.5F
        else
            1F
    }
}
