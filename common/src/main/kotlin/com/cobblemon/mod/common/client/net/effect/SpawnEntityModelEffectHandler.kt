/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.client.net.effect

import com.cobblemon.mod.common.api.net.ClientNetworkPacketHandler
import com.cobblemon.mod.common.client.ClientMoLangFunctions.addEffectEntityFunctions
import com.cobblemon.mod.common.client.ClientMoLangFunctions.addEffectTargetFunctions
import com.cobblemon.mod.common.client.entity.GenericBedrockClientDelegate
import com.cobblemon.mod.common.client.render.MatrixWrapper
import com.cobblemon.mod.common.client.render.models.blockbench.PosableState
import com.cobblemon.mod.common.entity.PosableEntity
import com.cobblemon.mod.common.entity.generic.GenericBedrockEntity
import com.cobblemon.mod.common.net.messages.client.effect.SpawnEntityModelEffectPacket
import com.cobblemon.mod.common.util.math.geometry.toRadians
import net.minecraft.client.Minecraft
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import org.joml.Matrix4f

object SpawnEntityModelEffectHandler : ClientNetworkPacketHandler<SpawnEntityModelEffectPacket> {
    override fun handle(packet: SpawnEntityModelEffectPacket, client: Minecraft) {
        val world = client.level ?: return
        val source = world.getEntity(packet.sourceEntityId) ?: return
        val sourceState = (source as? PosableEntity)?.delegate as? PosableState ?: return
        val target = packet.targetedEntityId?.let { world.getEntity(it) }
        val targetState = (target as? PosableEntity)?.delegate as? PosableState
        val sourceLocators = packet.sourceLocators.firstNotNullOfOrNull { locator -> sourceState.getMatchingLocators(locator).takeIf { it.isNotEmpty() } } ?: return
        val targetLocator = packet.targetLocators?.firstOrNull { targetState?.getMatchingLocators(it)?.isNotEmpty() == true }

        val yaw = 180F - ((source as? LivingEntity)?.yBodyRot ?: source.yRot)

        sourceLocators.forEach { locator ->
            val origin = sourceState.locatorStates[locator]!!.getOrigin()
            val entity = GenericBedrockEntity(world)
            entity.id = -entity.id
            entity.category = packet.model
            entity.aspects = packet.aspects
            entity.effectSource = source
            entity.effectLifetime = packet.lifetimeTicks
            entity.noCulling = true
            entity.moveTo(origin.x, origin.y, origin.z, yaw, 0F)

            val state = entity.delegate as GenericBedrockClientDelegate
            state.currentAspects = packet.aspects
            state.runtime.addEffectEntityFunctions(source)
            if (target != null) {
                val space = MatrixWrapper().updateMatrix(Matrix4f().rotateY(yaw.toRadians())).updatePosition(origin)
                val targetPos = { targetLocator?.let { targetState?.locatorStates?.get(it) }?.getOrigin() ?: target.position() }
                entity.effectTarget = targetPos
                state.runtime.addEffectTargetFunctions { space.deltaBetween(origin, targetPos()) }
            }
            state.initialize(entity)
            world.addEntity(entity)
        }
    }
}
