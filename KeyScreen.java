package uz.qirollik;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class KeyScreen extends Screen {
    private EditBox key;
    private EditBox model;
    private EditBox url;
    private String status = "";

    public KeyScreen() {
        super(Component.literal("AI Kitobi"));
    }

    @Override
    protected void init() {
        Config c = Config.get();
        key = box(50, "AI kalit", c.key);
        model = box(90, "Model", c.model);
        url = box(130, "URL", c.url);
        addRenderableWidget(Button.builder(Component.literal("Saqlash"), b ->
                status = Config.save(key.getValue(), model.getValue(), url.getValue())
                        ? "Saqlandi!" : "Saqlab bo'lmadi"
        ).bounds(width / 2 - 60, 160, 120, 20).build());
    }

    private EditBox box(int y, String label, String value) {
        EditBox box = new EditBox(font, width / 2 - 140, y, 280, 20, Component.literal(label));
        box.setMaxLength(300);
        box.setValue(value);
        addRenderableWidget(box);
        return box;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "AI Kitobi", width / 2, 20, 0xFFFFD700);
        g.drawString(font, "AI kalit:", width / 2 - 140, 40, 0xFFFFFFFF);
        g.drawString(font, "Model (bo'sh qoldirsa ham bo'ladi):", width / 2 - 140, 80, 0xFFFFFFFF);
        g.drawString(font, "URL (faqat boshqa xizmatlar uchun):", width / 2 - 140, 120, 0xFFFFFFFF);
        g.drawCenteredString(font, status, width / 2, 190, 0xFF55FF55);
    }
}
