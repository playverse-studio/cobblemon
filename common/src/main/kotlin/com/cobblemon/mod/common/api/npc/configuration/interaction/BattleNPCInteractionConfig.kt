/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.api.npc.configuration.interaction

import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.api.npc.configuration.NPCInteractConfiguration
import com.cobblemon.mod.common.battles.BattleBuilder
import com.cobblemon.mod.common.battles.BattleFormat
import com.cobblemon.mod.common.battles.BattleType
import com.cobblemon.mod.common.battles.BattleTypes
import com.cobblemon.mod.common.battles.SuccessfulBattleStart
import com.cobblemon.mod.common.entity.npc.NPCEntity
import com.cobblemon.mod.common.util.DataKeys
import com.cobblemon.mod.common.util.party
import com.cobblemon.mod.common.util.readString
import com.cobblemon.mod.common.util.writeString
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.server.level.ServerPlayer
import java.util.UUID

/**
 * An NPC interaction which immediately starts a battle, if everyone is capable of it.
 *
 * @author Hiroku
 * @since December 17th, 2026
 */
class BattleNPCInteractionConfig : NPCInteractConfiguration {
    override val type = "battle"
    override var rInteraction = true
    var battleType = BattleTypes.SINGLES
    var healPlayer = false
    var healNPC = false
    var adjustLevel = -1

    override fun encode(buffer: RegistryFriendlyByteBuf) {
        buffer.writeBoolean(rInteraction)
        buffer.writeString(battleType.name)
        buffer.writeBoolean(healPlayer)
        buffer.writeBoolean(healNPC)
        buffer.writeInt(adjustLevel)
    }

    override fun decode(buffer: RegistryFriendlyByteBuf) {
        rInteraction = buffer.readBoolean()
        battleType = parseBattleType(buffer.readString())
        healPlayer = buffer.readBoolean()
        healNPC = buffer.readBoolean()
        adjustLevel = buffer.readInt()
    }

    override fun readFromNBT(compoundTag: CompoundTag) {
        rInteraction = compoundTag.getBoolean(DataKeys.NPC_INTERACT_R_INTERACTION)
        battleType = parseBattleType(compoundTag.getString(DataKeys.NPC_INTERACT_BATTLE_TYPE))
        healPlayer = compoundTag.getBoolean(DataKeys.NPC_INTERACT_HEAL_PLAYER)
        healNPC = compoundTag.getBoolean(DataKeys.NPC_INTERACT_HEAL_NPC)
        adjustLevel = compoundTag.getInt(DataKeys.NPC_INTERACT_ADJUST_LEVEL)
    }

    override fun writeToNBT(compoundTag: CompoundTag) {
        compoundTag.putBoolean(DataKeys.NPC_INTERACT_R_INTERACTION, rInteraction)
        compoundTag.putString(DataKeys.NPC_INTERACT_BATTLE_TYPE, battleType.name)
        compoundTag.putBoolean(DataKeys.NPC_INTERACT_HEAL_PLAYER, healPlayer)
        compoundTag.putBoolean(DataKeys.NPC_INTERACT_HEAL_NPC, healNPC)
        compoundTag.putInt(DataKeys.NPC_INTERACT_ADJUST_LEVEL, adjustLevel)
    }

    private fun parseBattleType(battleTypeName: String): BattleType {
        return BattleTypes.ALL.find { battleType -> battleType.name == battleTypeName }
            ?: run {
                Cobblemon.LOGGER.error("Unrecognized battle type '$battleTypeName' in battle NPC interaction.")
                BattleTypes.SINGLES
            }
    }

    override fun interact(npc: NPCEntity, player: ServerPlayer, selectedPokemonId: UUID?): Boolean {
        if (healNPC) {
            npc.party?.heal()
        }
        if (healPlayer) {
            player.party().heal()
        }

        val format = BattleFormat(
            battleType = battleType,
            adjustLevel = adjustLevel,
        )

        val playerChallenger = BattleBuilder.PlayerChallenger(
            player = player,
            leadingPokemon = selectedPokemonId,
        )

        val npcChallenger = BattleBuilder.NPCChallenger(
            npcEntity = npc,
            party = npc.party ?: return false,
        )

        val result = BattleBuilder.build(
            options = BattleBuilder.BattleBuildOptions(
                format = format,
                healFirst = false,
                cloneParties = false
            ),
            side1 = listOf(playerChallenger),
            side2 = listOf(npcChallenger),
            side2Theme = npc.getBattleTheme()
        )

        return result is SuccessfulBattleStart
    }
}