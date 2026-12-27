package macepvp;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;

public class MacePvp implements ModInitializer {
	// Tamanho máximo dos stacks
	private static final int MAX_STACK = 16;

	@Override
	public void onInitialize() {
		DefaultItemComponentEvents.MODIFY.register(context -> {
			context.modify(Items.END_CRYSTAL, builder -> builder.set(DataComponents.MAX_STACK_SIZE, MAX_STACK));
			context.modify(Items.RESPAWN_ANCHOR, builder -> builder.set(DataComponents.MAX_STACK_SIZE, MAX_STACK));
			context.modify(Items.ENCHANTED_GOLDEN_APPLE, builder -> builder.set(DataComponents.MAX_STACK_SIZE, MAX_STACK));
		});

		// Um smash que acertou (ou matou) começa o cooldown
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damage, blocked) -> {
			if (!blocked) {
				onHit(source);
			}
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> onHit(source));

		// Ovo do dragão no inventário = Força II
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 10 != 0) {
				return;
			}
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				if (player.isAlive() && player.getInventory().contains(stack -> stack.is(Items.DRAGON_EGG))) {
					// 40 ticks de duração, amplificador 1 = nível II, sem partículas, com ícone
					player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 40, 1, true, false, true));
				}
			}
		});

		ServerLifecycleEvents.SERVER_STOPPED.register(server -> MaceCooldown.clear());
	}

	private static void onHit(DamageSource source) {
		if (source.is(DamageTypes.MACE_SMASH) && source.getEntity() instanceof ServerPlayer player) {
			MaceCooldown.start(player);
		}
	}
}
