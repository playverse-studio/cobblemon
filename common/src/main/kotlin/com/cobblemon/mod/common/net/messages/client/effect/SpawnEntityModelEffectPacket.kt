/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.net.messages.client.effect

import com.cobblemon.mod.common.api.net.NetworkPacket
import com.cobblemon.mod.common.util.*
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.resources.ResourceLocation

class SpawnEntityModelEffectPacket(
    val model: ResourceLocation,
    val aspects: Set<String>,
    val lifetimeTicks: Int,
    val sourceEntityId: Int,
    val sourceLocators: List<String>,
    val targetedEntityId: Int? = null,
    val targetLocators: List<String>? = null
) : NetworkPacket<SpawnEntityModelEffectPacket> {
    companion object {
        val ID = cobblemonResource("spawn_entity_model_effect")

        fun decode(buffer: RegistryFriendlyByteBuf) = SpawnEntityModelEffectPacket(
            model = buffer.readIdentifier(),
            aspects = buffer.readList { it.readString() }.toSet(),
            lifetimeTicks = buffer.readInt(),
            sourceEntityId = buffer.readInt(),
            sourceLocators = buffer.readList { it.readString() },
            targetedEntityId = buffer.readNullable { it.readInt() },
            targetLocators = buffer.readNullable { buffer.readList { it.readString() } }
        )
    }

    override val id = ID

    override fun encode(buffer: RegistryFriendlyByteBuf) {
        buffer.writeIdentifier(model)
        buffer.writeCollection(aspects) { _, value -> buffer.writeString(value) }
        buffer.writeInt(lifetimeTicks)
        buffer.writeInt(sourceEntityId)
        buffer.writeCollection(sourceLocators) { _, value -> buffer.writeString(value) }
        buffer.writeNullable(targetedEntityId) { _, value -> buffer.writeInt(value) }
        buffer.writeNullable(targetLocators) { _, value ->
            buffer.writeCollection(value) { _, locator -> buffer.writeString(locator) }
        }
    }
}
