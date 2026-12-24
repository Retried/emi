package dev.emi.emi.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.blaze3d.systems.RenderSystem;

import dev.emi.emi.EmiPort;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

@Mixin(InputUtil.Key.class)
public class InputUtilKeyMixin {

	/**
	 * Vanilla asks GLFW for the name of the unknown key, which is always an error, and GLFW's error callback throws
	 * outside of the render thread. EMI bakes tooltips on its own thread, and tooltips can mention unbound keys.
	 */
	@Inject(at = @At("HEAD"), method = "getLocalizedText", cancellable = true)
	private void getLocalizedText(CallbackInfoReturnable<Text> info) {
		InputUtil.Key self = (InputUtil.Key) (Object) this;
		if (!RenderSystem.isOnRenderThread() && self == InputUtil.UNKNOWN_KEY) {
			info.setReturnValue(EmiPort.translatable(self.getTranslationKey()));
		}
	}
}
