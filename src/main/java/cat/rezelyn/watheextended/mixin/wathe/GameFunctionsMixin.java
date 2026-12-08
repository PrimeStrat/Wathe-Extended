package cat.rezelyn.watheextended.mixin.wathe;

import cat.rezelyn.watheextended.cca.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.modifiers.TaxedModifier;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.doctor4t.wathe.entity.PlayerBodyEntity;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameFunctions.class)
public class GameFunctionsMixin {

    @Inject(method = "killPlayer(Lnet/minecraft/entity/player/PlayerEntity;ZLnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Identifier;)V", at = @At("HEAD"))
    private static void watheextended$recordTaxedKill(PlayerEntity victim, boolean spawnBody, @Nullable PlayerEntity killer, Identifier deathReason, CallbackInfo ci) {
        if (killer instanceof ServerPlayerEntity sp) {
            try {
                TaxedModifier.recordKill(sp.getUuid());
            } catch (Throwable ignored) {
            }
        }
    }

    @Inject(method = "killPlayer(Lnet/minecraft/entity/player/PlayerEntity;ZLnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Identifier;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerPlayerEntity;changeGameMode(Lnet/minecraft/world/GameMode;)Z", shift = At.Shift.AFTER))
    private static void watheextended$trackKilledPlayer(PlayerEntity victim, boolean spawnBody, @Nullable PlayerEntity killer, Identifier deathReason, CallbackInfo ci) {
        if (victim instanceof ServerPlayerEntity serverPlayer) {
            try {
                WatheExtendedWorldComponent wec = WatheExtendedWorldComponent.KEY.get(serverPlayer.getServerWorld());
                wec.markPlayerKilled(serverPlayer.getUuid());
            } catch (Throwable ignored) {
            }
        }
    }

    @WrapOperation(method = "killPlayer(Lnet/minecraft/entity/player/PlayerEntity;ZLnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Identifier;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z"))
    private static boolean watheextended$matchBodyScale(World world, Entity entity, Operation<Boolean> original, PlayerEntity victim) {
        if (entity instanceof PlayerBodyEntity body) {
            body.getAttributeInstance(EntityAttributes.GENERIC_SCALE).setBaseValue(victim.getAttributeValue(EntityAttributes.GENERIC_SCALE));
        }
        return original.call(world, entity);
    }
}
