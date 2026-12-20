/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.net.serverhandling.npc

import com.cobblemon.mod.common.api.net.ServerNetworkPacketHandler
import com.cobblemon.mod.common.entity.npc.NPCEntity
import com.cobblemon.mod.common.net.messages.server.npc.RInteractPacket
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer

object RInteractHandler : ServerNetworkPacketHandler<RInteractPacket> {
    override fun handle(packet: RInteractPacket, server: MinecraftServer, player: ServerPlayer) {
        val npcEntity = player.serverLevel().getEntity(packet.targetedEntityId) ?: return // No such entity bruv
        if (npcEntity !is NPCEntity) {
            return // ... Meant to only do this for NPCs, what are you doing
        }

        val interaction = npcEntity.interaction ?: npcEntity.npc.interaction ?: return
        if (!interaction.rInteraction) {
            return // It's not an rInteraction NPC
        }

        interaction.interact(npcEntity, player, packet.selectedPokemonId)
    }
}