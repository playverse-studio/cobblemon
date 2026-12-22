/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.api.moves.animations.keyframes

import com.cobblemon.mod.common.api.molang.ExpressionLike
import com.cobblemon.mod.common.api.moves.animations.ActionEffectContext
import com.cobblemon.mod.common.api.net.NetworkPacket
import com.cobblemon.mod.common.net.messages.client.effect.SpawnEntityModelEffectPacket
import com.cobblemon.mod.common.util.asExpressionLike
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity

class EntityModelActionEffectKeyframe : EntityParticlesActionEffectKeyframe() {
    val aspects: Set<String> = emptySet()
    val lifetime: ExpressionLike = "1".asExpressionLike()

    override fun createPacket(context: ActionEffectContext, effect: ResourceLocation, source: Entity, target: Entity?): NetworkPacket<*> =
        SpawnEntityModelEffectPacket(
            model = effect,
            aspects = aspects,
            lifetimeTicks = (lifetime.resolveFloat(context.runtime) * 20).toInt(),
            sourceEntityId = source.id,
            sourceLocators = locators,
            targetedEntityId = target?.id,
            targetLocators = target?.let { targetLocators?.toList() }
        )
}
