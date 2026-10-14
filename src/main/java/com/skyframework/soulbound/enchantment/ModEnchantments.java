package com.skyframework.soulbound.enchantment;

import com.skyframework.soulbound.SoulboundMod;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/**
 * Soulbound is pure data (data/soulbound/enchantment/soulbound.json): no effect components. The
 * keep-on-death behaviour lives in {@link com.skyframework.soulbound.death.SoulboundDeathHandler}
 * and the inventory-drop mixin.
 */
public final class ModEnchantments {
	public static final RegistryKey<Enchantment> SOULBOUND =
			RegistryKey.of(RegistryKeys.ENCHANTMENT, Identifier.of(SoulboundMod.MOD_ID, "soulbound"));

	private ModEnchantments() {
	}

	/** Level of Soulbound on {@code stack} in {@code world}. 0 if absent or the stack is empty. */
	public static int getLevel(World world, ItemStack stack) {
		if (stack.isEmpty()) {
			return 0;
		}
		return world.getRegistryManager()
				.get(RegistryKeys.ENCHANTMENT)
				.getEntry(SOULBOUND)
				.map(entry -> EnchantmentHelper.getLevel(entry, stack))
				.orElse(0);
	}
}
