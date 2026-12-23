/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.api.ai.biggerbrain.objective

import com.bedrockk.molang.Expression
import com.cobblemon.mod.common.api.ai.BehaviourConfigurationContext
import com.cobblemon.mod.common.api.ai.asSimplifiedExpression
import com.cobblemon.mod.common.api.ai.biggerbrain.BiggerBrain
import com.cobblemon.mod.common.api.ai.biggerbrain.WanderType
import com.cobblemon.mod.common.api.ai.biggerbrain.distraction.Distraction
import com.cobblemon.mod.common.api.ai.biggerbrain.distraction.DistractionType
import com.cobblemon.mod.common.api.ai.biggerbrain.fixation.EntityFixation
import com.cobblemon.mod.common.api.ai.biggerbrain.sense.HurtBySense
import com.cobblemon.mod.common.api.ai.config.objective.ObjectiveConfig
import com.cobblemon.mod.common.api.ai.resolveFloat
import com.cobblemon.mod.common.api.ai.resolveInt
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity
import com.cobblemon.mod.common.util.asExpression
import com.cobblemon.mod.common.util.resolveBoolean
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.phys.Vec3

// Temporary recreation of the old brain's panic task
// Will be replaced with more advanced objectives in the future
class TemporaryPanics(
    val speedModifier: Float,
    val fleeRange: Int,
    val allowLand: Expression = "(q.entity.movement.can_walk && !q.entity.movement.avoids_land) || q.entity.movement.can_fly".asExpression(),
    val allowWater: Expression = "q.entity.movement.can_swim_in_water && !q.entity.movement.avoids_water".asExpression(),
    val allowAir: Expression = "q.entity.movement.can_fly && !q.entity.movement.can_walk".asExpression()
) : Objective {
    private var movementTask: EntityFixation? = null

    override fun getDescription(entity: LivingEntity) = "Panicking"

    override fun perform(
        entity: LivingEntity,
        brain: BiggerBrain,
        activeObjectiveTags: MutableSet<String>
    ): ObjectiveStatus {
        if (entity !is PokemonEntity || !entity.isAlive) return ObjectiveStatus.INVALID
        if (brain.isFixation(movementTask)) return ObjectiveStatus.FIXATED
        movementTask = null

        if (entity.isBattling) return ObjectiveStatus.INACTIVE

        val hurt = brain.getMemory(MemoryModuleType.HURT_BY_ENTITY) ?: return ObjectiveStatus.INACTIVE
        if (!hurt.isAlive || hurt.isRemoved || hurt.level() != entity.level()) return ObjectiveStatus.INACTIVE
        if (hurt.distanceTo(entity) > fleeRange) return ObjectiveStatus.INACTIVE
        val distraction = Distraction(DistractionType.DAMAGE)
        if (!brain.canDistract(distraction)) return ObjectiveStatus.BLOCKED

        val allowLand = molang.resolveBoolean(allowLand)
        val allowAir = molang.resolveBoolean(allowAir)
        val allowWater = molang.resolveBoolean(allowWater)

        val types = mutableSetOf<WanderType>()
        if ((allowLand || allowAir) && WanderType.LAND.isValid(entity)) types.add(WanderType.LAND)
        if (allowWater && WanderType.WATER.isValid(entity)) types.add(WanderType.WATER)
        if (WanderType.SEABED.isValid(entity)) types.add(WanderType.SEABED)

        val searchRange = (fleeRange.toLong() * 2 + 4).coerceIn(8, 64).toInt()
        val minimumDistanceSqr = fleeRange.toDouble() * fleeRange
        for (type in types) {
            repeat(10) {
                val pos = type.choosePosition(entity, 0, if (allowAir) 6 else -1, searchRange, 7) ?: return@repeat
                if (Vec3.atBottomCenterOf(pos).distanceToSqr(hurt.position()) <= minimumDistanceSqr || entity.tethering?.canRoamTo(pos) == false) return@repeat

                val (fixation, status) = brain.tryMovementFixation(
                    blockPos = { pos },
                    speedMultiplier = speedModifier.toString().asExpression(),
                    description = "Fleeing attacker",
                    distraction = distraction,
                    distractionTypes = setOf(DistractionType.DAMAGE, DistractionType.FORCE)
                )
                if (fixation != null) {
                    movementTask = fixation
                    return status
                }
            }
        }
        return ObjectiveStatus.INACTIVE
    }

    class Config : ObjectiveConfig {
        var speedModifier = createVariable("0.5")
        var fleeRange = createVariable("15")
        var allowLand = createVariable("(q.entity.movement.can_walk && !q.entity.movement.avoids_land) || q.entity.movement.can_fly")
        var allowWater = createVariable("q.entity.movement.can_swim_in_water && !q.entity.movement.avoids_water")
        var allowAir = createVariable("q.entity.movement.can_fly && !q.entity.movement.can_walk")

        override fun getVariables(entity: LivingEntity, ctx: BehaviourConfigurationContext) =
            variables(speedModifier, fleeRange, allowLand, allowWater, allowAir)

        override fun create(entity: LivingEntity, ctx: BehaviourConfigurationContext): Objective {
            ctx.addSenses(HurtBySense())
            ctx.addMemories(MemoryModuleType.WALK_TARGET, MemoryModuleType.PATH)
            return TemporaryPanics(
                speedModifier = speedModifier.resolveFloat(ctx.runtime),
                fleeRange = fleeRange.resolveInt(ctx.runtime),
                allowLand = allowLand.asSimplifiedExpression(entity),
                allowWater = allowWater.asSimplifiedExpression(entity),
                allowAir = allowAir.asSimplifiedExpression(entity)
            )
        }
    }
}