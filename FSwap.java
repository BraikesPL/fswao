package pl.fswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.lwjgl.glfw.GLFW;

public class FSwap implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof InventoryScreen || screen instanceof AbstractSignEditScreen)) return;

            ScreenKeyboardEvents.afterKeyPress(screen).register((s, key, scancode, mods) -> {
                if (key != GLFW.GLFW_KEY_LEFT_SHIFT) return;

                if (s instanceof InventoryScreen inv) {
                    // nie przeszkadzaj w shift+klik na slocie
                    if (((SlotAccessor) inv).fswap$getFocusedSlot() != null) return;
                    if (!inv.getScreenHandler().getCursorStack().isEmpty()) return;
                    int slot = 36 + client.player.getInventory().selectedSlot;
                    client.interactionManager.clickSlot(
                            inv.getScreenHandler().syncId, slot, 40,
                            SlotActionType.SWAP, client.player);
                } else {
                    // tabliczka: to samo, co F w grze
                    client.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(
                            PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND,
                            BlockPos.ORIGIN, Direction.DOWN));
                }
            });
        });
    }
}
