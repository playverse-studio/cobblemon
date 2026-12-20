/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.api.net.serializers

import com.cobblemon.mod.common.api.ai.movement.MovementIntent
import com.cobblemon.mod.common.util.cobblemonResource
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.syncher.EntityDataSerializer

object MovementIntentDataSerializer : EntityDataSerializer<MovementIntent> {
    val ID = cobblemonResource("movement_intent")
    fun read(buf: RegistryFriendlyByteBuf) = MovementIntent.entries[buf.readInt()]
    override fun copy(value: MovementIntent) = value
    fun write(buf: RegistryFriendlyByteBuf, value: MovementIntent) {
        buf.writeInt(value.ordinal)
    }

    override fun codec() = StreamCodec.of(::write, ::read)
}