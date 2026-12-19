package com.maceauto;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.VaultBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.VaultBlockEntity;
import net.minecraft.block.enums.VaultState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class MaceAutoClient implements ClientModInitializer {
    private static KeyBinding toggleKey, configKey;
    private int cooldown = 0;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("maceauto", "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.maceauto.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, cat));
        configKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.maceauto.config", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, cat));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient client) {
        Config cfg = Config.INSTANCE;

        while (toggleKey.wasPressed()) {
            cfg.enabled = !cfg.enabled;
            Config.save();
            if (client.player != null)
                client.player.sendMessage(Text.literal("Mace Auto: " + (cfg.enabled ? "§aВКЛ" : "§cВЫКЛ")), true);
        }
        while (configKey.wasPressed()) {
            client.setScreen(new ConfigScreen(client.currentScreen));
        }

        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null || client.interactionManager == null) return;
        if (client.currentScreen != null) return;
        if (cfg.enabled) vault(client, p);
    }

    private void vault(MinecraftClient client, ClientPlayerEntity p) {
        Config cfg = Config.INSTANCE;
        if (cooldown > 0) { cooldown--; return; }

        if (!(client.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockState st = client.world.getBlockState(hit.getBlockPos());
        if (!st.isOf(Blocks.VAULT)) return;
        if (!st.get(Properties.OMINOUS)) return;
        if (st.get(VaultBlock.VAULT_STATE) != VaultState.ACTIVE) return;

        // Нажимаем только если в хранилище показан нужный предмет (настраивается на K)
        BlockEntity be = client.world.getBlockEntity(hit.getBlockPos());
        if (!(be instanceof VaultBlockEntity vaultBe)) return;
        var shared = vaultBe.getSharedData();
        if (!shared.hasDisplayItem()) return;
        if (!cfg.matchesTarget(shared.getDisplayItem())) return;

        if (!p.getMainHandStack().isOf(Items.OMINOUS_TRIAL_KEY)) {
            if (!cfg.autoSwitchToKey) return;
            int slot = -1;
            for (int i = 0; i < 9; i++)
                if (p.getInventory().getStack(i).isOf(Items.OMINOUS_TRIAL_KEY)) { slot = i; break; }
            if (slot < 0) return;
            p.getInventory().setSelectedSlot(slot);
        }

        switch (cfg.clickMode) {
            case RIGHT_CLICK -> {
                ActionResult r = client.interactionManager.interactBlock(p, Hand.MAIN_HAND, hit);
                if (r.isAccepted()) p.swingHand(Hand.MAIN_HAND);
            }
            case LEFT_CLICK -> {
                client.interactionManager.attackBlock(hit.getBlockPos(), hit.getSide());
                p.swingHand(Hand.MAIN_HAND);
            }
        }
        cooldown = Math.max(0, cfg.delayTicks);
    }
}
