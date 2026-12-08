package cat.rezelyn.watheextended.mixin.client.noellesroles;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.agmas.noellesroles.morphling.MorphlingPlayerComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(LivingEntityRenderer.class)
public class MorphlingScaleMixin {

    /**
     * Renders a morphed player at the scale of the player they are disguised as.
     * @param entity The entity being rendered.
     * @param original The original getScale call.
     * @return The disguise's scale while morphed, otherwise the entity's own scale.
     */
    @WrapOperation(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;getScale()F"))
    private float watheExtended$useDisguiseScale(LivingEntity entity, Operation<Float> original) {
        if (entity instanceof PlayerEntity player) {
            try {
                MorphlingPlayerComponent morph = MorphlingPlayerComponent.KEY.get(player);
                if (morph.getMorphTicks() > 0 && morph.disguise != null) {
                    PlayerEntity disguise = player.getWorld().getPlayerByUuid(morph.disguise);
                    if (disguise != null) return disguise.getScale();
                }
            } catch (Throwable ignored) {
            }
        }
        return original.call(entity);
    }
}
