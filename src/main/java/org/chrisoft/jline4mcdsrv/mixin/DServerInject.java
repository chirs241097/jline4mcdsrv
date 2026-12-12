package org.chrisoft.jline4mcdsrv.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.server.dedicated.DedicatedServer;
import org.chrisoft.jline4mcdsrv.Console;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DedicatedServer.class)
public abstract class DServerInject
{
	@Inject(at = @At("HEAD"), method = "initServer()Z")
	private void captureServer(CallbackInfoReturnable<Boolean> info)
	{
		Console.server = (DedicatedServer) (Object) this;
	}

	@WrapWithCondition(at = @At(value = "INVOKE", target = "Ljava/lang/Thread;start()V", ordinal = 0), method = "initServer()Z")
	private boolean captureConsoleThread(Thread instance)
	{
		Console.thread = instance;
		return false;  // we are delaying this until the levels are loaded
	}
}
