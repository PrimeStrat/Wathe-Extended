package cat.rezelyn.watheextended.mixin.wathe;

import dev.doctor4t.wathe.entity.PlayerBodyEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(PlayerBodyEntity.class)
public class PlayerBodyEntityScaleMixin {

    /**
     * Gives a body the scale of the player it shows, whether it came from a real death or was made by a role.
     * @param playerUuid The player the body shows.
     * @param ci The callback info.
     */
    @Inject(method = "setPlayerUuid", at = @At("TAIL"))
    private void watheextended$matchPlayerScale(UUID playerUuid, CallbackInfo ci) {
        PlayerBodyEntity body = (PlayerBodyEntity) (Object) this;
        if (body.getWorld().isClient) return;
        PlayerEntity player = body.getWorld().getPlayerByUuid(playerUuid);
        if (player == null) return;
        body.getAttributeInstance(EntityAttributes.GENERIC_SCALE).setBaseValue(player.getAttributeValue(EntityAttributes.GENERIC_SCALE));
    }
}
