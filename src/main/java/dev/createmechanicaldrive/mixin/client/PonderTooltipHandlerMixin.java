package dev.createmechanicaldrive.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.createmechanicaldrive.CreateMechanicalDrive;
import dev.createmechanicaldrive.infrastructure.ponder.CreateMechanicalDrivePonderTags;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.ponder.api.registration.SceneRegistryAccess;
import net.createmod.ponder.foundation.PonderTooltipHandler;
import net.createmod.ponder.foundation.ui.PonderTagScreen;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PonderTooltipHandler.class)
public abstract class PonderTooltipHandlerMixin {

    @Shadow
    static LerpedFloat holdKeyProgress;

    @Shadow
    static ItemStack trackingStack;

    // WrapOperation instead of Redirect: other mods (Gadgets & Gizmos, Unbound)
    // redirect the same call, and two Redirects on one call crash the game.
    // WrapOperations chain with each other and with a foreign Redirect.
    // require = 0: this only adds the Ponder prompt to two items, so if another
    // mod ever rewrites the method, the prompt is lost instead of the client.
    @WrapOperation(
            method = "updateHovered",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/createmod/ponder/api/registration/SceneRegistryAccess;doScenesExistForId(Lnet/minecraft/resources/ResourceLocation;)Z"
            ),
            require = 0
    )
    private static boolean createMechanicalDrive$makeSelectorPonderable(
            SceneRegistryAccess sceneRegistry,
            ResourceLocation component,
            Operation<Boolean> original
    ) {
        return createMechanicalDrive$isSelector(component)
                || original.call(sceneRegistry, component);
    }

    @Inject(
            method = "deferredTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/createmod/ponder/foundation/ui/PonderUI;of(Lnet/minecraft/world/item/ItemStack;)Lnet/createmod/ponder/foundation/ui/PonderUI;"
            ),
            cancellable = true,
            require = 0
    )
    private static void createMechanicalDrive$openSelector(
            CallbackInfo ci
    ) {
        ResourceLocation selector = createMechanicalDrive$getSelector(trackingStack);
        if (selector == null) {
            return;
        }

        ScreenOpener.transitionTo(
                new PonderTagScreen(selector)
        );
        holdKeyProgress.startWithValue(0);
        ci.cancel();
    }

    private static boolean createMechanicalDrive$isSelector(
            ResourceLocation component
    ) {
        return component.equals(CreateMechanicalDrive.RIGID_LINK_JOINT_ITEM.getId())
                || component.equals(CreateMechanicalDrive.TANK_TRANSMISSION_FRAME_ITEM.getId());
    }

    private static ResourceLocation createMechanicalDrive$getSelector(
            ItemStack stack
    ) {
        if (stack.is(CreateMechanicalDrive.RIGID_LINK_JOINT_ITEM.get())) {
            return CreateMechanicalDrivePonderTags.RIGID_LINKS;
        }
        if (stack.is(CreateMechanicalDrive.TANK_TRANSMISSION_FRAME_ITEM.get())) {
            return CreateMechanicalDrivePonderTags.TANK_TRANSMISSION;
        }
        return null;
    }
}
