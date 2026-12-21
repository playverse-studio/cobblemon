/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.item

import com.cobblemon.mod.common.item.components.IsCosmeticComponent
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

/**
 * Base for custom items in Cobblemon.
 *
 * Containing common shared code.
 */
open class CobblemonItem @JvmOverloads constructor(settings: Properties, private val cosmetic: Boolean = false) :
    Item(settings) {
    override fun getDefaultInstance(): ItemStack? {
        if (this.cosmetic) return IsCosmeticComponent.setCosmetic(super.getDefaultInstance(), true)
        return super.getDefaultInstance()
    }
}
