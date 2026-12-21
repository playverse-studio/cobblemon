/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.item.components

import com.cobblemon.mod.common.CobblemonItemComponents
import com.mojang.serialization.Codec
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

class IsCosmeticComponent(val cosmetic: Boolean) {
    companion object {
        val CODEC: Codec<IsCosmeticComponent> = Codec.BOOL.xmap(
            { cosmetic -> IsCosmeticComponent(cosmetic) },
            { component -> component.cosmetic }
        )

        val PACKET_CODEC: StreamCodec<ByteBuf, IsCosmeticComponent> = ByteBufCodecs.fromCodec(CODEC)

        fun isCosmetic(stack: ItemStack): Boolean {
            return stack.has(CobblemonItemComponents.COSMETIC) && (stack.get(CobblemonItemComponents.COSMETIC)?.cosmetic ?: false)
        }

        fun setCosmetic(stack: ItemStack, cosmetic: Boolean) = stack.also {
            it.set(CobblemonItemComponents.COSMETIC, IsCosmeticComponent(cosmetic))
        }

        fun createStack(item: Item, cosmetic: Boolean): ItemStack = item.defaultInstance.also {
            setCosmetic(it, cosmetic)
        }
    }
}
