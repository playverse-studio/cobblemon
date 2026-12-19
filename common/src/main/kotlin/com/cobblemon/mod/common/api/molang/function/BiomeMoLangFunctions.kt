/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.api.molang.function

import com.bedrockk.molang.runtime.MoParams
import com.bedrockk.molang.runtime.value.DoubleValue
import com.cobblemon.mod.common.client.gui.pokedex.renderTooltip
import net.minecraft.core.Holder
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.biome.Biome

object BiomeMoLangFunctions : AbstractMoLangFunctionHolder<Holder<Biome>>() {
    override fun Holder<Biome>.moLangFunctions(): MutableMap<String, (MoParams) -> Any> {
        val biome = this
        val functions = hashMapOf<String, (MoParams) -> Any>()

        functions["has_tag"] = hasTag@{ params ->
            val tag = params.getString(0)

            return@hasTag DoubleValue(biome.`is`(ResourceLocation.parse(tag)))
        }

        return functions
    }
}
