package com.cobblemon.mod.common.api.pokeball.catching.effects

import com.cobblemon.mod.common.pokemon.Pokemon
import net.minecraft.resources.ResourceLocation

class LingeringEffect(val callback: ResourceLocation): MoLangEffect() {
    fun apply(callee: ResourceLocation, pokemon: Pokemon) {
        if (callback != callee) return
        query.resolve(runtime(pokemon))
    }

    override fun apply(pokemon: Pokemon) = Unit
}
