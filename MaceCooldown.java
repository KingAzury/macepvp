package macepvp;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class MaceCooldown {
	// 20 ticks = 1 segundo, então 200 = 10s
	public static final int TICKS = 200;

	// Guardado por jogador: morrer, relogar ou trocar de mace não zera
	private static final Map<UUID, Long> END = new HashMap<>();

	private MaceCooldown() {
	}

	public static void start(ServerPlayer player) {
		END.put(player.getUUID(), player.level().getGameTime() + TICKS);
		// Animação de recarga no ícone da mace
		player.getCooldowns().addCooldown(new ItemStack(Items.MACE), TICKS);
	}

	public static long remaining(ServerPlayer player) {
		return Math.max(0, END.getOrDefault(player.getUUID(), 0L) - player.level().getGameTime());
	}

	public static void clear() {
		END.clear();
	}
}
