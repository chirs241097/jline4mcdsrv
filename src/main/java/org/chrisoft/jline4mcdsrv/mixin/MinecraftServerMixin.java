package org.chrisoft.jline4mcdsrv.mixin;

import net.minecraft.server.MinecraftServer;
import org.chrisoft.jline4mcdsrv.Console;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
	@Inject(method = "loadLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;createLevels()V", shift = At.Shift.AFTER))
	public void startConsoleThread(CallbackInfo ci) {
		// createCommandSourceStack() is now guaranteed to not be null and Thread.start() has a happens-before relationship
		Console.thread.start();
	}
}
