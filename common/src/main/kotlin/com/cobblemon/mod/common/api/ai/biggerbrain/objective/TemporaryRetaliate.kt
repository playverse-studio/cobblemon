/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.api.ai.biggerbrain.objective

import com.cobblemon.mod.common.api.ai.BehaviourConfigurationContext
import com.cobblemon.mod.common.api.ai.biggerbrain.BiggerBrain
import com.cobblemon.mod.common.api.ai.biggerbrain.MovementStatus
import com.cobblemon.mod.common.api.ai.biggerbrain.MovementTracker
import com.cobblemon.mod.common.api.ai.biggerbrain.RegularMovementTracker
import com.cobblemon.mod.common.api.ai.biggerbrain.distraction.Distraction
import com.cobblemon.mod.common.api.ai.biggerbrain.fixation.EntityFixation
import com.cobblemon.mod.common.api.ai.biggerbrain.fixation.MovementTrackerFixation
import com.cobblemon.mod.common.api.ai.config.objective.ObjectiveConfig
import com.cobblemon.mod.common.api.ai.movement.MovementIntent
import com.cobblemon.mod.common.api.ai.movement.TraversalPolicy
import com.cobblemon.mod.common.api.ai.resolveFloat
import com.cobblemon.mod.common.api.ai.resolveInt
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.player.Player

// Temporary recreation of the old brain's retaliation task
// Will be replaced with more advanced objectives in the future
class TemporaryRetaliate(
    val tickCooldown: Int,
    val hitCooldown: Int,
    val speedModifier: Float,
    val angryAtLength: Int
) : Objective {
    var remainingCooldownTicks = tickCooldown
    var movementTask: EntityFixation? = null

    override fun getDescription(entity: LivingEntity) = "Attacking entity"

    override fun perform(
        entity: LivingEntity,
        brain: BiggerBrain,
        activeObjectiveTags: MutableSet<String>
    ): ObjectiveStatus {
        brain.checkObjectivePrerequisites<PokemonEntity>(
            cooldownTicks = remainingCooldownTicks--,
            fixation = movementTask,
            ifIneligible = { remainingCooldownTicks = tickCooldown }
        )?.let { return it }

        entity as PokemonEntity

        val target = brain.getMemory(MemoryModuleType.HURT_BY_ENTITY) ?: return ObjectiveStatus.INACTIVE
        if (target as? Player != null && (target.isCreative || target.isSpectator)) return ObjectiveStatus.INACTIVE

        val tracker = RegularMovementTracker.attempt(
            entity, WalkTarget(target, speedModifier, 0),
            TraversalPolicy.forIntent(entity, MovementIntent.URGENT)
        ) ?: return ObjectiveStatus.INACTIVE

        movementTask = brain.fixate(AttackTargetFixation(
                tracker, target, hitCooldown, angryAtLength, speedModifier
            ))
        return ObjectiveStatus.FIXATED
    }

    class AttackTargetFixation(
        override var movementTracker: RegularMovementTracker,
        val target: Entity,
        val hitCooldown: Int,
        var angryAtLength: Int,
        val speedModifier: Float
    ) : EntityFixation, MovementTrackerFixation {
        var hitCooldownRemaining = hitCooldown
        override fun canDistract(distraction: Distraction, entity: LivingEntity) = distraction.isForce

        override fun tick(
            entity: LivingEntity,
            brain: BiggerBrain
        ): Boolean {
            hitCooldownRemaining--
            angryAtLength--
            entity as PokemonEntity
            if (entity.distanceTo(target) > entity.pokemon.species.hitbox.width + 0.25) {
                brain.sendDebugMessage(movementTracker.lastStatus.toString())
                if (movementTracker.lastStatus == MovementStatus.COMPLETED || movementTracker.lastStatus == MovementStatus.FAILED) {
                    movementTracker = RegularMovementTracker.attempt(
                        entity, WalkTarget(target, speedModifier, 0),
                        TraversalPolicy.forIntent(entity, MovementIntent.URGENT)
                    ) ?: return false
                } else {
                    tickMovementFixation()
                }
                return true
            } else if (hitCooldownRemaining <= 0) {
                hitCooldownRemaining = hitCooldown
                entity.doHurtTarget(target)
                return true
            }
            if (angryAtLength <= 0) return false
            return true
        }

        override fun getDescription(entity: LivingEntity) = "Attacking target"

    }

    class Config : ObjectiveConfig {
        var tickCooldown = createVariable("20")
        var hitCooldown = createVariable("20")
        var speedModifier = createVariable("0.7")
        var angryAtLength = createVariable("300")

        override fun getVariables(entity: LivingEntity, ctx: BehaviourConfigurationContext) =
            variables(tickCooldown, hitCooldown, speedModifier, angryAtLength)

        override fun create(entity: LivingEntity, ctx: BehaviourConfigurationContext): Objective {
            ctx.addMemories(MemoryModuleType.ATTACK_TARGET)
            return TemporaryRetaliate(
                tickCooldown = tickCooldown.resolveInt(ctx.runtime),
                hitCooldown = hitCooldown.resolveInt(ctx.runtime),
                speedModifier = speedModifier.resolveFloat(ctx.runtime),
                angryAtLength = angryAtLength.resolveInt(ctx.runtime)
            )
        }
    }
}