package com.maceauto;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {
    private static final int[] DELAYS = {1, 2, 3, 5, 10, 20};
    private final Screen parent;
    private static final int Y0 = 30, STEP = 21, W = 230;

    public ConfigScreen(Screen parent) {
        super(Text.literal("Mace Auto — настройки"));
        this.parent = parent;
    }

    private static String onOff(boolean b) { return b ? "§aВКЛ" : "§cВЫКЛ"; }

    private static String modeName(Config.ClickMode m) {
        return m == Config.ClickMode.RIGHT_CLICK ? "ПКМ (использовать)" : "ЛКМ (атака)";
    }

    @Override
    protected void init() {
        Config cfg = Config.INSTANCE;
        int x = width / 2 - W / 2;

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Автооткрытие: " + onOff(cfg.enabled)), b -> {
                    cfg.enabled = !cfg.enabled;
                    b.setMessage(Text.literal("Автооткрытие: " + onOff(cfg.enabled)));
                }).dimensions(x, Y0, W, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Что нажимать: " + modeName(cfg.clickMode)), b -> {
                    Config.ClickMode[] v = Config.ClickMode.values();
                    cfg.clickMode = v[(cfg.clickMode.ordinal() + 1) % v.length];
                    b.setMessage(Text.literal("Что нажимать: " + modeName(cfg.clickMode)));
                }).dimensions(x, Y0 + STEP, W, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Задержка: " + cfg.delayTicks + " тиков"), b -> {
                    int idx = 0;
                    for (int i = 0; i < DELAYS.length; i++) if (DELAYS[i] == cfg.delayTicks) idx = i;
                    cfg.delayTicks = DELAYS[(idx + 1) % DELAYS.length];
                    b.setMessage(Text.literal("Задержка: " + cfg.delayTicks + " тиков"));
                }).dimensions(x, Y0 + STEP * 2, W, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Брать ключ из хотбара сам: " + onOff(cfg.autoSwitchToKey)), b -> {
                    cfg.autoSwitchToKey = !cfg.autoSwitchToKey;
                    b.setMessage(Text.literal("Брать ключ из хотбара сам: " + onOff(cfg.autoSwitchToKey)));
                }).dimensions(x, Y0 + STEP * 3, W, 20).build());

        // подпись «Нажимать, только если...» рисуется в render на строке 4
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Книга «Порыв ветра»: " + onOff(cfg.targetWindBurst)), b -> {
                    cfg.targetWindBurst = !cfg.targetWindBurst;
                    b.setMessage(Text.literal("Книга «Порыв ветра»: " + onOff(cfg.targetWindBurst)));
                }).dimensions(x, Y0 + STEP * 5, W, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Булава: " + onOff(cfg.targetMace)), b -> {
                    cfg.targetMace = !cfg.targetMace;
                    b.setMessage(Text.literal("Булава: " + onOff(cfg.targetMace)));
                }).dimensions(x, Y0 + STEP * 6, W, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Тяжёлое ядро: " + onOff(cfg.targetHeavyCore)), b -> {
                    cfg.targetHeavyCore = !cfg.targetHeavyCore;
                    b.setMessage(Text.literal("Тяжёлое ядро: " + onOff(cfg.targetHeavyCore)));
                }).dimensions(x, Y0 + STEP * 7, W, 20).build());

        TextFieldWidget field = new TextFieldWidget(textRenderer, x, Y0 + STEP * 8, W, 20, Text.literal("Свой предмет"));
        field.setMaxLength(64);
        field.setPlaceholder(Text.literal("Свой предмет, напр. minecraft:diamond"));
        field.setText(cfg.customItem);
        field.setChangedListener(s -> cfg.customItem = s);
        addDrawableChild(field);

        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(x, Y0 + STEP * 9 + 6, W, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Нажимать, только если в хранилище показан:"),
                width / 2, Y0 + STEP * 4 + 6, 0xFFD27F);
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(parent);
    }
}
