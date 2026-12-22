/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.api.pokeball.catching.effects

import com.cobblemon.mod.common.pokemon.Pokemon
import net.minecraft.resources.ResourceLocation

class LingeringEffect(val callback: ResourceLocation): MoLangEffect() {
    companion object {
        const val VARIANT = "lingering"
    }

    /**
     * Handled by callback
     */
    override fun apply(pokemon: Pokemon) = Unit
}
