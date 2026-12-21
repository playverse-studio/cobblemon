/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.entity.pokemon

import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerEntity
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import com.cobblemon.mod.common.duck.HitboxPartLevelDuck
import java.util.function.Predicate

class PokemonHitboxPart(val parent: PokemonEntity) : Entity(parent.type, parent.level()) {
    private var size: EntityDimensions = EntityDimensions.scalable(0F, 0F)

    init {
        noPhysics = true
    }

    fun setSize(size: EntityDimensions) {
        if (size.width == this.size.width && size.height == this.size.height) return
        this.size = size
        refreshDimensions()
    }

    override fun getDimensions(pose: Pose): EntityDimensions = size
    override fun defineSynchedData(builder: SynchedEntityData.Builder) {}
    override fun readAdditionalSaveData(tag: CompoundTag) {}
    override fun addAdditionalSaveData(tag: CompoundTag) {}
    override fun shouldBeSaved() = false
    override fun isPickable() = true
    override fun `is`(entity: Entity) = this === entity || parent === entity
    override fun getPickResult(): ItemStack? = parent.pickResult
    override fun hurt(source: DamageSource, amount: Float) = parent.hurt(source, amount)
    override fun interact(player: Player, hand: InteractionHand): InteractionResult = parent.interact(player, hand)
    override fun getAddEntityPacket(entity: ServerEntity): Packet<ClientGamePacketListener> =
        throw UnsupportedOperationException("Pokémon hitbox parts are never sent to clients")
}

fun Entity.hitboxOwner(): Entity = (this as? PokemonHitboxPart)?.parent ?: this

object PokemonHitboxParts {
    @JvmStatic
    fun addTo(level: Level, entities: MutableList<Entity>, source: Entity?, area: AABB, predicate: Predicate<in Entity>) {
        val parts = (level as HitboxPartLevelDuck).`cobblemon$getHitboxParts`()
        if (parts.isEmpty()) return
        val sourceVehicle = source?.rootVehicle
        val iterator = parts.values.iterator()
        while (iterator.hasNext()) {
            val part = iterator.next()
            if (part.parent.isRemoved || part.parent.level() !== level) {
                iterator.remove()
            } else if (part.parent.rootVehicle !== sourceVehicle && part.boundingBox.intersects(area) && predicate.test(part)) {
                entities.add(part)
            }
        }
    }
}
