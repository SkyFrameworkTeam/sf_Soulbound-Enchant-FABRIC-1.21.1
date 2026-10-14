package com.skyframework.soulbound.mixin;

import com.skyframework.soulbound.death.KeptItem;
import com.skyframework.soulbound.death.SoulboundAttachments;
import com.skyframework.soulbound.enchantment.ModEnchantments;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.GameRules;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code PlayerInventory#dropAll} is only ever called once death has already been decided and
 * {@code keepInventory} is off (vanilla checks the gamerule before calling it at all), and it drops
 * every slot one at a time. Injecting at its head lets us pull Soulbound stacks out of the
 * inventory (by emptying their slot) before that loop ever sees them, so they are never dropped as
 * an {@code ItemEntity} in the first place — no window where they could be lost, stolen or duped.
 */
@Mixin(PlayerInventory.class)
public abstract class PlayerInventoryDropAllMixin {
	@Inject(method = "dropAll", at = @At("HEAD"))
	private void soulbound$keepItems(CallbackInfo ci) {
		PlayerInventory self = (PlayerInventory) (Object) this;
		PlayerEntity owner = self.player;
		if (!(owner instanceof ServerPlayerEntity player) || player.isSpectator()) {
			return;
		}
		if (player.getWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY)) {
			return;
		}

		List<KeptItem> kept = new ArrayList<>();
		for (int slot = 0; slot < self.size(); slot++) {
			ItemStack stack = self.getStack(slot);
			if (!stack.isEmpty() && ModEnchantments.getLevel(player.getWorld(), stack) > 0) {
				kept.add(new KeptItem(slot, stack.copy()));
				self.setStack(slot, ItemStack.EMPTY);
			}
		}
		if (kept.isEmpty()) {
			return;
		}

		List<KeptItem> existing = player.getAttachedOrCreate(SoulboundAttachments.KEPT_ITEMS);
		List<KeptItem> merged = new ArrayList<>(existing);
		merged.addAll(kept);
		player.setAttached(SoulboundAttachments.KEPT_ITEMS, merged);
	}
}
