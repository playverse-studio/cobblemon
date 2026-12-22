/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.api.pokeball.catching.effects

import com.bedrockk.molang.runtime.MoLangRuntime
import com.cobblemon.mod.common.api.molang.MoLangFunctions.asBiomeMoLangValue
import com.cobblemon.mod.common.api.molang.MoLangFunctions.asMoLangValue
import com.cobblemon.mod.common.api.molang.MoLangFunctions.asStruct
import com.cobblemon.mod.common.api.molang.MoLangFunctions.asWorldMoLangValue
import com.cobblemon.mod.common.api.molang.MoLangFunctions.setup
import com.cobblemon.mod.common.pokemon.Pokemon
import com.cobblemon.mod.common.util.toBlockPos
import com.cobblemon.mod.common.util.withPlayerValue
import com.cobblemon.mod.common.util.withQueryValue
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerPlayer

class InstantEffect: MoLangEffect() {
    companion object {
        const val VARIANT = "instant"
    }

    @delegate:Transient // dont expose it in json
    val runtime by lazy { MoLangRuntime().setup() }

    private fun runtime(pokemon: Pokemon, thrower: ServerPlayer? = null): MoLangRuntime {
        var effectRuntime = runtime.withQueryValue("pokemon", pokemon.asStruct())

        if (pokemon.entity != null) {
            val entity = pokemon.entity!!

            val biomeValue = entity.level().getBiome(entity.position().toBlockPos()).asBiomeMoLangValue()
            val worldValue = entity
                .level()
                .registryAccess()
                .registryOrThrow(Registries.DIMENSION)
                .wrapAsHolder(entity.level())
                .asWorldMoLangValue()

            effectRuntime = effectRuntime
                .withQueryValue("biome", biomeValue)
                .withQueryValue("world", worldValue)
        }

        if (thrower != null) effectRuntime = effectRuntime.withPlayerValue("thrower", thrower)
        if (pokemon.entity?.battle != null) effectRuntime = effectRuntime.withQueryValue("battle", pokemon.entity!!.battle!!.asMoLangValue())

        return effectRuntime
    }

    override fun apply(pokemon: Pokemon) {
        query.resolve(runtime(pokemon))
    }

    fun apply(pokemon: Pokemon, player: ServerPlayer) {
        query.resolve(runtime(pokemon, player))
    }
}
