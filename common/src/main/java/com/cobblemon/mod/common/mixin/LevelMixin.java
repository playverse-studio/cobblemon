/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.mixin;

import com.cobblemon.mod.common.duck.HitboxPartLevelDuck;
import com.cobblemon.mod.common.entity.pokemon.PokemonHitboxPart;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin implements HitboxPartLevelDuck {
    @Unique
    private final Int2ObjectMap<PokemonHitboxPart> cobblemon$hitboxParts = new Int2ObjectOpenHashMap<>();

    @Override
    public Int2ObjectMap<PokemonHitboxPart> cobblemon$getHitboxParts() {
        return cobblemon$hitboxParts;
    }

    @Inject(method = "getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;", at = @At("RETURN"))
    private void cobblemon$addHitboxParts(@Nullable Entity except, AABB area, Predicate<? super Entity> predicate, CallbackInfoReturnable<List<Entity>> cir) {
        if (cobblemon$hitboxParts.isEmpty()) return;
        List<Entity> result = cir.getReturnValue();
        Iterator<PokemonHitboxPart> iterator = cobblemon$hitboxParts.values().iterator();
        while (iterator.hasNext()) {
            PokemonHitboxPart part = iterator.next();
            if (cobblemon$isStale(part)) {
                iterator.remove();
            } else if (part != except && part.getParent() != except && part.getBoundingBox().intersects(area) && predicate.test(part)) {
                result.add(part);
            }
        }
    }

    @Inject(method = "getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;Ljava/util/List;I)V", at = @At("RETURN"))
    private <T extends Entity> void cobblemon$addHitboxParts(EntityTypeTest<Entity, T> test, AABB area, Predicate<? super T> predicate, List<? super T> output, int maxResults, CallbackInfo ci) {
        if (cobblemon$hitboxParts.isEmpty()) return;
        Iterator<PokemonHitboxPart> iterator = cobblemon$hitboxParts.values().iterator();
        while (iterator.hasNext() && output.size() < maxResults) {
            PokemonHitboxPart part = iterator.next();
            if (cobblemon$isStale(part)) {
                iterator.remove();
                continue;
            }
            T cast = test.tryCast(part);
            if (cast != null && part.getBoundingBox().intersects(area) && predicate.test(cast)) {
                output.add(cast);
            }
        }
    }

    @Unique
    private boolean cobblemon$isStale(PokemonHitboxPart part) {
        return part.getParent().isRemoved() || part.getParent().level() != (Object) this;
    }
}
