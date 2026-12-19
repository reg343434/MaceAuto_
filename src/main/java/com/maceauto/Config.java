package com.maceauto;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public enum ClickMode { RIGHT_CLICK, LEFT_CLICK }

    public boolean enabled = false;          // G
    public ClickMode clickMode = ClickMode.RIGHT_CLICK;
    public int delayTicks = 5;
    public boolean autoSwitchToKey = false;

    // На какие предметы в хранилище нажимать (K -> меню)
    public boolean targetWindBurst = true;   // книга «Порыв ветра»
    public boolean targetMace = false;       // булава
    public boolean targetHeavyCore = false;  // тяжёлое ядро
    public String customItem = "";           // свой предмет, например minecraft:diamond

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("maceauto.json");
    public static Config INSTANCE = new Config();

    public boolean matchesTarget(ItemStack s) {
        if (s == null || s.isEmpty()) return false;

        if (targetWindBurst && s.isOf(Items.ENCHANTED_BOOK)) {
            ItemEnchantmentsComponent ench = s.get(DataComponentTypes.STORED_ENCHANTMENTS);
            if (ench != null) {
                for (RegistryEntry<Enchantment> e : ench.getEnchantments()) {
                    if (e.matchesKey(Enchantments.WIND_BURST)) return true;
                }
            }
        }
        if (targetMace && s.isOf(Items.MACE)) return true;
        if (targetHeavyCore && s.isOf(Items.HEAVY_CORE)) return true;

        if (customItem != null && !customItem.isBlank()) {
            Identifier id = Identifier.tryParse(customItem.trim());
            if (id != null && Registries.ITEM.getId(s.getItem()).equals(id)) return true;
        }
        return false;
    }

    public static void load() {
        try {
            if (Files.exists(PATH)) {
                Config c = GSON.fromJson(Files.readString(PATH), Config.class);
                if (c != null) INSTANCE = c;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (INSTANCE.clickMode == null) INSTANCE.clickMode = Config.ClickMode.RIGHT_CLICK;
        if (INSTANCE.customItem == null) INSTANCE.customItem = "";
    }

    public static void save() {
        try {
            Files.writeString(PATH, GSON.toJson(INSTANCE));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
