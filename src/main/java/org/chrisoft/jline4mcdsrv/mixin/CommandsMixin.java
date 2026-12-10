package org.chrisoft.jline4mcdsrv.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.chrisoft.jline4mcdsrv.Console;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public abstract class CommandsMixin {
	@Inject(method = "registerVanillaCommands", at = @At("HEAD"))
	private static void captureDispatcher(CallbackInfo ci, @Local(argsOnly = true) CommandDispatcher<CommandSourceStack> dispatcher) {
		// runs on a worker thread
		Console.commandDispatcher = dispatcher;
	}
}
