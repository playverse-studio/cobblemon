/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common

import com.bedrockk.molang.runtime.MoLangRuntime
import com.bedrockk.molang.runtime.MoParams
import com.bedrockk.molang.runtime.value.MoValue
import com.cobblemon.mod.common.CobblemonNetwork.sendPacket
import com.cobblemon.mod.common.api.data.DataRegistry
import com.cobblemon.mod.common.api.events.Cancelable
import com.cobblemon.mod.common.api.molang.ExpressionLike
import com.cobblemon.mod.common.api.molang.MoLangFunctions.setup
import com.cobblemon.mod.common.api.pokeball.PokeBalls
import com.cobblemon.mod.common.api.pokeball.catching.effects.LingeringEffect
import com.cobblemon.mod.common.api.reactive.SimpleObservable
import com.cobblemon.mod.common.api.scripting.CobblemonScripts
import com.cobblemon.mod.common.net.messages.client.data.CallbackRegistrySyncPacket
import com.cobblemon.mod.common.util.asExpressionLike
import com.cobblemon.mod.common.util.asMoLangValue
import com.cobblemon.mod.common.util.cobblemonResource
import com.cobblemon.mod.common.util.endsWith
import java.util.concurrent.ExecutionException
import java.util.function.Predicate
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.resources.ResourceManager

/**
 * Holds all the callbacks that are loaded from the server's data packs. A callback is foldered under the event identifier,
 * which can be Cobblemon's namespace but can also be minecraft or any other namespace someone has added hooks for.
 * The value of the map is a list of MoLang scripts that will execute when that event occurs.
 *
 * @author Hiroku
 * @since February 24th, 2024
 */
object CobblemonCallbacks : DataRegistry {
    override val id = cobblemonResource("callbacks")
    override val observable = SimpleObservable<CobblemonCallbacks>()
    override val type = PackType.SERVER_DATA
    override fun sync(player: ServerPlayer) {
        player.sendPacket(CallbackRegistrySyncPacket(clientCallbacks.entries))
    }

    val runtime by lazy { MoLangRuntime().setup() } // Lazy for if someone adds to generalFunctions in MoLangFunctions

    val clientCallbacks = hashMapOf<ResourceLocation, MutableList<ExpressionLike>>()
    val callbacks = hashMapOf<ResourceLocation, MutableList<ExpressionLike>>()
    val pokeballCallbacks = hashMapOf<ResourceLocation, MutableList<LingeringEffect>>()

    override fun reload(manager: ResourceManager) {
        clientCallbacks.clear()
        callbacks.clear()

        val unsortedCallbacks = mutableMapOf<ResourceLocation, MutableList<Pair<String, ExpressionLike>>>()
        val folderBeforeNameRegex = ".*\\/([^\\/]+)\\/[^\\/]+\$".toRegex()
        val predicate: Predicate<ResourceLocation> =
            Predicate { path -> path.endsWith(CobblemonScripts.MOLANG_EXTENSION) }

        manager.listResources("callbacks", predicate)
            .plus(manager.listResources("flows", predicate)) // old name
            .forEach { (identifier, resource) ->
                resource.openAsReader().use { stream ->
                    stream.buffered().use { reader ->
                        try {
                            val expression = reader.readText().asExpressionLike()

                            val event = folderBeforeNameRegex.find(identifier.path)?.groupValues?.get(1)
                                ?: throw IllegalArgumentException("Invalid callback path: $identifier. Should have a folder structure that includes the name of the event to callback.")

                            val callbackKey = ResourceLocation.fromNamespaceAndPath(identifier.namespace, event)
                            unsortedCallbacks.putIfAbsent(callbackKey, mutableListOf())
                            unsortedCallbacks[callbackKey]!!.add(identifier.path to expression)
                        } catch (exception: Exception) {
                            throw ExecutionException("Error loading MoLang script for callback: $identifier", exception)
                        }
                    }
                }
            }

        unsortedCallbacks.forEach { (key, value) ->
            value.sortBy { it.first }
            value.forEach { (path, entry) ->
                if (path.startsWith("flows/client/") || path.startsWith("callbacks/client/")) {
                    clientCallbacks.getOrPut(key) { mutableListOf() }.add(entry)
                } else if (path.startsWith("flows/pokeball/") || path.startsWith("callbacks/pokeball/")) {
                    // NOOP, handled by pokeballs
                } else {
                    callbacks.getOrPut(key) { mutableListOf() }.add(entry)
                }
            }
        }

        unsortedCallbacks.clear()

        Cobblemon.LOGGER.info("Loaded ${callbacks.size} callbacks; ${clientCallbacks.size} client callbacks; ${pokeballCallbacks.size} pokeball callbacks")
        observable.emit(this)
    }

    fun run(
        eventResourceLocation: ResourceLocation,
        context: Map<String, MoValue>,
        functions: Map<String, (MoParams) -> Any> = emptyMap(),
        cancellable: Cancelable? = null
    ) {
        val hasCallbacks = eventResourceLocation !in callbacks
        val hasPokeballCallbacks = pokeballCallbacks.any { c ->
            c.value.any { it.callback == eventResourceLocation }
        }
        if (!hasCallbacks && !hasPokeballCallbacks) return

        if (cancellable == null) {
            runtime.environment.query.functions.remove("cancel")
        } else {
            runtime.environment.query.addFunction("cancel") { cancellable }
        }

        // Most places in the mod use query structs so it's probably nicer to present the things as query values.
        context.forEach { (key, value) -> runtime.environment.query.addFunction(key) { return@addFunction value } }

        functions.forEach { (name, function) -> runtime.environment.query.addFunction(name, function) }

        // callbacks can cancel event execution
        // but we might want to run them for pokeballs separately and cancel them separately too - gito
        if (hasCallbacks) {
            runCallbacks(callbacks, eventResourceLocation, cancellable, context)
        }
        if (hasPokeballCallbacks) {
            runLingeringEffects(pokeballCallbacks, eventResourceLocation, context)
        }
    }

    private fun runCallbacks(
        callbacks: Map<ResourceLocation, MutableList<ExpressionLike>>,
        eventResourceLocation: ResourceLocation,
        cancellable: Cancelable?,
        context: Map<String, MoValue>,
        isPokeball: Boolean = false
    ) {
        callbacks[eventResourceLocation]?.forEach { callback ->
            if ((cancellable != null && cancellable.isCanceled) && !isPokeball) return
            callback.resolve(runtime, context)
        }
    }

    private fun runLingeringEffects(
        callbacks: Map<ResourceLocation, MutableList<LingeringEffect>>,
        eventResourceLocation: ResourceLocation,
        context: Map<String, MoValue>
    ) {
        val ballQuery = "q.pokemon != 0.0 && q.pokemon.pokeball().name == q.identifier".asExpressionLike()
        val eligible = callbacks.filter { (_, value) -> value.any { it.callback == eventResourceLocation } }

        eligible.forEach { (location, effects) ->
            val ballContext = context.toMutableMap().also {
                it["identifier"] = location.asMoLangValue()
            }
            val check = ballQuery.resolve(runtime, ballContext)
            if (check.asDouble() != 1.0) return@forEach

            effects.forEach { effect ->
                if (effect.callback != eventResourceLocation) return@forEach
                effect.query.resolve(runtime, context)
            }
        }
    }
}
