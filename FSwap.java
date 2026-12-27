package pl.fswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.screen.slot.SlotActionType;

public class FSwap implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof InventoryScreen inv)) return;

            ScreenKeyboardEvents.afterKeyPress(screen).register((s, key, scancode, mods) -> {
                if (!client.options.swapHandsKey.matchesKey(key, scancode)) return;
                // gdy kursor jest na slocie, gra sama zamienia ten slot
                if (((SlotAccessor) inv).fswap$getFocusedSlot() != null) return;
                if (!inv.getScreenHandler().getCursorStack().isEmpty()) return;

                // sloty paska to 36-44, przycisk 40 = lewa reka
                int slot = 36 + client.player.getInventory().selectedSlot;
                client.interactionManager.clickSlot(
                        inv.getScreenHandler().syncId, slot, 40,
                        SlotActionType.SWAP, client.player);
            });
        });
    }
}
