/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.api.entity

import com.cobblemon.mod.common.util.readEntityDimensions
import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import io.netty.buffer.ByteBuf
import java.lang.reflect.Type
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.phys.Vec3

data class PokemonHitbox(val dimensions: EntityDimensions, val offset: Vec3 = Vec3.ZERO) {
    fun encode(buffer: ByteBuf) {
        buffer.writeFloat(dimensions.width)
        buffer.writeFloat(dimensions.height)
        buffer.writeBoolean(dimensions.fixed)
        buffer.writeDouble(offset.x)
        buffer.writeDouble(offset.y)
        buffer.writeDouble(offset.z)
    }

    companion object {
        fun decode(buffer: ByteBuf) = PokemonHitbox(
            buffer.readEntityDimensions(),
            Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble())
        )
    }
}

object PokemonHitboxAdapter : JsonSerializer<PokemonHitbox>, JsonDeserializer<PokemonHitbox> {
    const val OFFSET = "offset"

    override fun serialize(hitbox: PokemonHitbox, type: Type, ctx: JsonSerializationContext): JsonElement {
        val json = EntityDimensionsAdapter.serialize(hitbox.dimensions, type, ctx) as JsonObject
        json.add(OFFSET, JsonArray().apply {
            add(hitbox.offset.x)
            add(hitbox.offset.y)
            add(hitbox.offset.z)
        })
        return json
    }

    override fun deserialize(json: JsonElement, type: Type, ctx: JsonDeserializationContext): PokemonHitbox {
        val dimensions = EntityDimensionsAdapter.deserialize(json, type, ctx)
        val offset = (json as? JsonObject)?.getAsJsonArray(OFFSET)?.let {
            require(it.size() == 3) { "Hitbox offset must be [x, y, z], got $it" }
            Vec3(it[0].asDouble, it[1].asDouble, it[2].asDouble)
        } ?: Vec3.ZERO
        return PokemonHitbox(dimensions, offset)
    }
}
