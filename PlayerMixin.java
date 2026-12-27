package macepvp.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import macepvp.MaceCooldown;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Player.class)
public abstract class PlayerMixin {
	@WrapMethod(method = "attack")
	private void macepvp$blockSmash(Entity target, Operation<Void> original) {
		Player self = (Player) (Object) this;

		if (!(self instanceof ServerPlayer player)
				|| !player.getWeaponItem().is(Items.MACE)
				|| player.fallDistance <= 1.5
				|| MaceCooldown.remaining(player) == 0) {
			original.call(target);
			return;
		}

		long seconds = (MaceCooldown.remaining(player) + 19) / 20;
		player.sendOverlayMessage(Component.literal("Smash em cooldown: " + seconds + "s"));

		// Durante o cooldown o golpe vira um hit normal: sem dano de smash,
		// sem knockback em área e sem Wind Burst. O crítico continua valendo.
		double fall = player.fallDistance;
		player.fallDistance = 1.0;
		try {
			original.call(target);
		} finally {
			// Devolve a queda, para não anular o dano de queda
			player.fallDistance = fall;
		}
	}
}
