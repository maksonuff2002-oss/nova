package dev.nova;

import dev.nova.config.ConfigManager;
import dev.nova.event.EventBus;
import dev.nova.event.Events;
import dev.nova.gui.ClickGuiScreen;
import dev.nova.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public final class NovaClient implements ClientModInitializer {
    public static final String ID = "nova";
    public static final String NAME = "Nova";
    public static final EventBus BUS = new EventBus();

    public static KeyBinding guiKey;
    private static ModuleManager modules;
    private static ConfigManager config;
    private boolean wasOnGround = true;

    public static ModuleManager modules() { return modules; }
    public static ConfigManager config() { return config; }

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();
        config = new ConfigManager(modules);
        config.load();

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nova.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.nova"));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudRenderCallback.EVENT.register((context, counter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            // Пока открыт ClickGUI, HUD рисует сам экран (поверх размытия).
            if (mc.player == null || mc.options.hudHidden || mc.currentScreen instanceof ClickGuiScreen
                    || mc.getDebugHud().shouldShowDebugHud()) return;
            BUS.post(new Events.Hud(context, counter.getTickDelta(false)));
        });
        WorldRenderEvents.LAST.register(context -> BUS.post(new Events.World(context)));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && entity instanceof LivingEntity living) BUS.post(new Events.Attack(living));
            return ActionResult.PASS;
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> config.save());
    }

    private void tick(MinecraftClient mc) {
        while (guiKey.wasPressed()) {
            if (mc.currentScreen == null) mc.setScreen(new ClickGuiScreen());
        }
        if (mc.player == null) return;
        boolean onGround = mc.player.isOnGround();
        if (wasOnGround && !onGround && mc.player.getVelocity().y > 0) BUS.post(new Events.Jump());
        wasOnGround = onGround;
        BUS.post(new Events.Tick());
    }
}
