package com.portable_workstations.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.portable_workstations.Portable_workstations;
import com.portable_workstations.common.PortableWorkstationsConfig;
import com.portable_workstations.common.WorkstationType;
import com.portable_workstations.network.PortableWorkstationsNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = Portable_workstations.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PortableWorkstationsClient {
    public static final KeyMapping OPEN_WHEEL = new KeyMapping(
            "key.portable_workstations.open_wheel",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.portable_workstations");
    private static boolean suppressOpenWheelKeyUntilRelease;

    private PortableWorkstationsClient() {
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_WHEEL);
    }

    @SubscribeEvent
    public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "portable_workstations_wheel", (gui, graphics, partialTick, screenWidth, screenHeight) ->
                PortableWorkstationsWheelOverlay.render(gui, graphics, partialTick, screenWidth, screenHeight));
    }

    @Mod.EventBusSubscriber(modid = Portable_workstations.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class ClientEvents {
        private ClientEvents() {
        }

        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void keyInput(InputEvent.Key event) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null || minecraft.level == null || !OPEN_WHEEL.matches(event.getKey(), event.getScanCode())) {
                return;
            }

            if (event.getAction() == GLFW.GLFW_PRESS) {
                if (minecraft.screen == null && !PortableWorkstationsClientState.entries().isEmpty()) {
                    suppressOpenWheelKeyUntilRelease = true;
                    Portable_workstations.LOGGER.debug("Suppressing open-wheel key input until release");
                    PortableWorkstationsWheelState.open();
                }
                while (OPEN_WHEEL.consumeClick()) {
                }
            } else if (event.getAction() == GLFW.GLFW_RELEASE) {
                suppressOpenWheelKeyUntilRelease = false;
                PortableWorkstationsWheelState.close();
            }
        }

        @SubscribeEvent
        public static void screenKeyPressed(ScreenEvent.KeyPressed.Pre event) {
            if (!isSuppressingOpenWheelKey()) {
                return;
            }
            if (OPEN_WHEEL.matches(event.getKeyCode(), event.getScanCode())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void screenCharacterTyped(ScreenEvent.CharacterTyped.Pre event) {
            if (!isSuppressingOpenWheelKey()) {
                return;
            }
            InputConstants.Key key = OPEN_WHEEL.getKey();
            if (key.getType() == InputConstants.Type.KEYSYM) {
                String keyName = GLFW.glfwGetKeyName(key.getValue(), 0);
                if (keyName != null && keyName.length() == 1 && Character.toLowerCase(keyName.charAt(0)) == Character.toLowerCase(event.getCodePoint())) {
                    event.setCanceled(true);
                }
            }
        }

        private static boolean isSuppressingOpenWheelKey() {
            if (!suppressOpenWheelKeyUntilRelease) {
                return false;
            }
            Minecraft minecraft = Minecraft.getInstance();
            InputConstants.Key key = OPEN_WHEEL.getKey();
            if (key.getType() != InputConstants.Type.KEYSYM
                    || !InputConstants.isKeyDown(minecraft.getWindow().getWindow(), key.getValue())) {
                suppressOpenWheelKeyUntilRelease = false;
                return false;
            }
            return true;
        }

        @SubscribeEvent
        public static void mouseButton(InputEvent.MouseButton.Pre event) {
            if (!PortableWorkstationsWheelState.isOpen() || event.getAction() != GLFW.GLFW_PRESS) {
                return;
            }

            event.setCanceled(true);
            if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT && event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
                return;
            }

            int hovered = PortableWorkstationsWheelState.hoveredIndex();
            if (hovered < 0 || hovered >= PortableWorkstationsClientState.entries().size()) {
                return;
            }

            PortableWorkstationsClientState.ClientEntry entry = PortableWorkstationsClientState.entries().get(hovered);
            if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                PortableWorkstationsNetwork.requestAction(entry.type(), false);
                PortableWorkstationsWheelState.close();
            } else {
                PortableWorkstationsNetwork.requestAction(entry.type(), true);
            }
        }

        @SubscribeEvent
        public static void itemTooltip(ItemTooltipEvent event) {
            ItemStack stack = event.getItemStack();
            if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem)) {
                return;
            }
            if (stack.is(Blocks.BOOKSHELF.asItem())) {
                event.getToolTip().add(Component.translatable("tooltip.portable_workstations.bookshelf").withStyle(ChatFormatting.GRAY));
                return;
            }
            WorkstationType type = WorkstationType.fromStack(stack);
            if (type == null || PortableWorkstationsConfig.isBlacklisted(stack)) {
                return;
            }
            event.getToolTip().add(Component.translatable("tooltip.portable_workstations.store").withStyle(ChatFormatting.GRAY));
            Component keyComponent = OPEN_WHEEL.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.YELLOW);
            event.getToolTip().add(Component.translatable("tooltip.portable_workstations.open", keyComponent).withStyle(ChatFormatting.GRAY));
        }
    }
}
