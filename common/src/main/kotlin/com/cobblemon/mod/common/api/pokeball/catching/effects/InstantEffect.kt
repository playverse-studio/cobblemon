/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.api.pokeball.catching.effects

import com.cobblemon.mod.common.pokemon.Pokemon

class InstantEffect: MoLangEffect() {
    companion object {
        const val VARIANT = "instant"
    }

    override fun apply(pokemon: Pokemon) {
        query.resolve(runtime(pokemon))
    }
}
