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
