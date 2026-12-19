/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.api.pokeball.catching.effects

import com.bedrockk.molang.runtime.MoLangRuntime
import com.cobblemon.mod.common.api.molang.ExpressionLike
import com.cobblemon.mod.common.api.molang.MoLangFunctions.asBiomeMoLangValue
import com.cobblemon.mod.common.api.molang.MoLangFunctions.asMoLangValue
import com.cobblemon.mod.common.api.molang.MoLangFunctions.asStruct
import com.cobblemon.mod.common.api.molang.MoLangFunctions.asWorldMoLangValue
import com.cobblemon.mod.common.api.molang.MoLangFunctions.setup
import com.cobblemon.mod.common.api.pokeball.catching.modifiers.ExpressionModifier
import com.cobblemon.mod.common.pokemon.Pokemon
import com.cobblemon.mod.common.util.asExpressionLike
import com.cobblemon.mod.common.util.toBlockPos
import com.cobblemon.mod.common.util.withQueryValue
import net.minecraft.core.registries.Registries

abstract class MoLangEffect: CaptureEffect {
    companion object {
        val runtime = MoLangRuntime().setup()
    }

    val query: ExpressionLike = "1.0".asExpressionLike()

    fun runtime(pokemon: Pokemon): MoLangRuntime {
        var runtime = ExpressionModifier.runtime
            .withQueryValue("pokemon", pokemon.asStruct())

        if (pokemon.entity != null) {
            val entity = pokemon.entity!!

            val biomeValue = entity.level().getBiome(entity.position().toBlockPos()).asBiomeMoLangValue()
            val worldValue = entity
                .level()
                .registryAccess()
                .registryOrThrow(Registries.DIMENSION)
                .wrapAsHolder(entity.level())
                .asWorldMoLangValue()

            runtime = runtime
                .withQueryValue("biome", biomeValue)
                .withQueryValue("world", worldValue)
        }

        if (pokemon.entity?.battle != null) {
            return runtime.withQueryValue("battle", pokemon.entity!!.battle!!.asMoLangValue())
        }

        return runtime
    }
}
