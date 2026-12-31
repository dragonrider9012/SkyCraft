package dev.rimehold.mixin;

import dev.rimehold.rpg.Progression;
import dev.rimehold.rpg.Skill;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResultSlot.class)
public abstract class ResultSlotMixin {
	@Inject(method = "onTake", at = @At("HEAD"))
	private void rimehold$smithingXp(Player player, ItemStack stack, CallbackInfo ci) {
		if (player instanceof ServerPlayer sp && (stack.getItem() instanceof TieredItem || stack.getItem() instanceof ArmorItem)) {
			Progression.addXp(sp, Skill.SMITHING, 18);
		}
	}
}
