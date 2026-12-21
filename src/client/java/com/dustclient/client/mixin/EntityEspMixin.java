package com.dustclient.client.mixin;

import com.dustclient.module.modules.EntityEspModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class EntityEspMixin {
	@Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
	private void dustclient$entityEspHasOutline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		MinecraftClient client = (MinecraftClient) (Object) this;
		if (EntityEspModule.isActive() && entity instanceof LivingEntity && entity != client.player) {
			cir.setReturnValue(true);
		}
	}
}
