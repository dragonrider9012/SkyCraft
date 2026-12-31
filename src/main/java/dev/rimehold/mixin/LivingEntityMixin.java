package dev.rimehold.mixin;

import dev.rimehold.rpg.Combat;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
	private float rimehold$scaleDamage(float amount, DamageSource source) {
		return Combat.scaleDamage((LivingEntity) (Object) this, source, amount);
	}
}
