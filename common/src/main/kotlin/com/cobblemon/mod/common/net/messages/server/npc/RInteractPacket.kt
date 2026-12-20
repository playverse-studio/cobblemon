/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.net.messages.server.npc

import com.cobblemon.mod.common.api.net.NetworkPacket
import com.cobblemon.mod.common.util.cobblemonResource
import net.minecraft.network.RegistryFriendlyByteBuf
import java.util.UUID

/**
 * Packet sent when interacting with an NPC using the R bind. Only applicable for NPCs whose interactions are
 * R-interaction enabled.
 *
 * @author Hiroku
 * @since December 16th, 2026
 */
class RInteractPacket(
    val targetedEntityId: Int,
    val selectedPokemonId: UUID?,
) : NetworkPacket<RInteractPacket> {
    override val id = ID
    override fun encode(buffer: RegistryFriendlyByteBuf) {
        buffer.writeInt(targetedEntityId)
        buffer.writeNullable(selectedPokemonId) { _, value -> buffer.writeUUID(value) }
    }

    companion object {
        val ID = cobblemonResource("r_interact")
        fun decode(buffer: RegistryFriendlyByteBuf): RInteractPacket {
            val targetedEntityId = buffer.readInt()
            val selectedPokemonId = buffer.readNullable { buffer.readUUID() }
            return RInteractPacket(targetedEntityId, selectedPokemonId)
        }
    }
}