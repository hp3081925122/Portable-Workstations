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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = Portable_workstations.MODID, value = Dist.CLIENT)
public final class PortableWorkstationsClient {
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Portable_workstations.location("portable_workstations"));
    public static final KeyMapping OPEN_WHEEL = new KeyMapping(
            "key.portable_workstations.open_wheel",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            CATEGORY);
    private static boolean suppressOpenWheelKeyUntilRelease;

    private PortableWorkstationsClient() {
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(OPEN_WHEEL);
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, Portable_workstations.location("portable_workstations_wheel"),
                (graphics, deltaTracker) -> PortableWorkstationsWheelOverlay.render(graphics));
    }

    @EventBusSubscriber(modid = Portable_workstations.MODID, value = Dist.CLIENT)
    public static final class ClientEvents {
        private ClientEvents() {
        }

        @SubscribeEvent
        public static void keyInput(InputEvent.Key event) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null || minecraft.level == null || !OPEN_WHEEL.matches(event.getKeyEvent())) {
                return;
            }

            if (event.getAction() == GLFW.GLFW_PRESS) {
                if (minecraft.screen == null && !PortableWorkstationsClientState.entries().isEmpty()) {
                    suppressOpenWheelKeyUntilRelease = true;
                    PortableWorkstationsWheelState.open();
                    Portable_workstations.LOGGER.debug("Suppressing open-wheel key input until release");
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
            if (OPEN_WHEEL.matches(event.getKeyEvent())) {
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
                    || !InputConstants.isKeyDown(minecraft.getWindow(), key.getValue())) {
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
