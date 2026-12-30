package dev.imb11.sounds.gui.preview.render;

import com.mojang.blaze3d.platform.Window;
import dev.imb11.sounds.SoundsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

//? if >=26 {
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.util.ARGB;
import org.joml.Quaternionf;
import org.joml.Vector3f;
//?} else {
/*import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
*///?}

public class PreviewGraphics {
    private final Minecraft minecraft = Minecraft.getInstance();
    private final GuiGraphicsExtractor graphics;
    public final int x;
    public final int y;
    public final int width;
    public final int height;
    private final float levelScale;

    public PreviewGraphics(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        this(graphics, x, y, width, height, Math.min(width * 3 / 8f / height, 1));
    }

    private PreviewGraphics(GuiGraphicsExtractor graphics, int x, int y, int width, int height, float levelScale) {
        this.graphics = graphics;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.levelScale = levelScale;
    }

    public PreviewGraphics region(int x, int y, int width, int height) {
        return new PreviewGraphics(graphics, this.x + x, this.y + y, width, height, levelScale);
    }

    public void level(FakeCamera camera, Consumer<FakeLevelRenderer> content) {
        float scale = height * levelScale / camera.viewHeight();
        //? if >=26 {
        graphics.entity(new FakeLevelRenderState(camera, content), scale, new Vector3f(), new Quaternionf(), null, x, y, x + width, y + height);
        //?} else {
        /*graphics.enableScissor(x, y, x + width, y + height);
        graphics.pose().pushPose();
        graphics.pose().translate(x + width / 2f, y + height / 2f, 40);
        graphics.pose().scale(scale, scale, -scale);
        graphics.pose().last().pose().scale(1, 1, 0.1f);
        Lighting.setupForEntityInInventory();
        RenderSystem.runAsFancy(() -> {
            content.accept(new FakeLevelRenderer(graphics.pose(), graphics.bufferSource(), camera));
            graphics.flush();
        });
        Lighting.setupFor3DItems();
        graphics.pose().popPose();
        graphics.disableScissor();
        *///?}
    }

    public void cover(int color) {
        push();
        above();
        graphics.fill(x, y, x + width, y + height, color);
        pop();
    }

    public void above() {
        //? if >=26 {
        graphics.nextStratum();
        //?} else {
        /*graphics.pose().translate(0, 0, 250);
        *///?}
    }

    public void fit(int contentWidth, int contentHeight, Runnable content) {
        fit(contentWidth, contentHeight, 0.92f, content);
    }

    public void fit(int contentWidth, int contentHeight, float fill, Runnable content) {
        float guiScale = (float) minecraft.getWindow().getGuiScale();
        float available = Math.min(width * fill / contentWidth, height * fill / contentHeight);
        float scale = Math.max((float) Math.floor(available * guiScale), 1) / guiScale;
        float contentX = Math.round((x + (width - contentWidth * scale) / 2) * guiScale) / guiScale;
        float contentY = Math.round((y + (height - contentHeight * scale) / 2) * guiScale) / guiScale;
        push();
        move(contentX, contentY);
        scale(scale, scale);
        content.run();
        pop();
    }

    public void cursor(float x, float y) {
        push();
        above();
        above();
        move(x, y);
        scale(0.5f, 0.5f);
        graphics.blit(
                //? if >=26
                GuiPipeline.TEXTURED,
                SoundsClient.id("textures/gui/cursor.png"), 0, 0, 0f, 0f, 12, 19, 12, 19);
        pop();
    }

    public static boolean overMuteButton(int x, int y, double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16;
    }

    public void muteButton(int x, int y, boolean muted) {
        Window window = minecraft.getWindow();
        //? if >=26 {
        double mouseX = minecraft.mouseHandler.getScaledXPos(window);
        double mouseY = minecraft.mouseHandler.getScaledYPos(window);
        //?} else {
        /*double mouseX = minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth();
        double mouseY = minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight();
        *///?}
        push();
        above();
        above();
        sprite(overMuteButton(x, y, mouseX, mouseY) ? "widget/button_highlighted" : "widget/button", x, y, 16, 16);
        graphics.blit(
                //? if >=26
                GuiPipeline.TEXTURED,
                SoundsClient.id("textures/gui/" + (muted ? "sound_off" : "sound_on") + ".png"), x + 3, y + 3, 0f, 0f, 10, 10, 10, 10);
        pop();
    }

    public void push() {
        //~ if >=26 'pushPose' -> 'pushMatrix'
        graphics.pose().pushMatrix();
    }

    public void pop() {
        //~ if >=26 'popPose' -> 'popMatrix'
        graphics.pose().popMatrix();
    }

    public void move(float dx, float dy) {
        //~ if >=26 'dx, dy, 0' -> 'dx, dy'
        graphics.pose().translate(dx, dy);
    }

    public void scale(float sx, float sy) {
        //~ if >=26 'sx, sy, 1' -> 'sx, sy'
        graphics.pose().scale(sx, sy);
    }

    public void fill(int x0, int y0, int x1, int y1, int color) {
        graphics.fill(x0, y0, x1, y1, color);
    }

    public void sprite(String sprite, int x, int y, int width, int height) {
        sprite(sprite, x, y, width, height, 1);
    }

    public void sprite(String sprite, int x, int y, int width, int height, float alpha) {
        Identifier id = Identifier.withDefaultNamespace(sprite);
        //? if >=26 {
        graphics.blitSprite(GuiPipeline.TEXTURED, id, x, y, width, height, ARGB.white(alpha));
        //?} else {
        /*tinted(alpha, () -> graphics.blitSprite(id, x, y, width, height));
        *///?}
    }

    public void spriteRegion(String sprite, int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) {
        Identifier id = Identifier.withDefaultNamespace(sprite);
        //? if >=26 {
        graphics.blitSprite(GuiPipeline.TEXTURED, id, spriteWidth, spriteHeight, u, v, x, y, width, height);
        //?} else {
        /*tinted(1, () -> graphics.blitSprite(id, spriteWidth, spriteHeight, u, v, x, y, width, height));
        *///?}
    }

    public void texture(String texture, int u, int v, int x, int y, int width, int height) {
        graphics.blit(
                //? if >=26
                GuiPipeline.TEXTURED,
                Identifier.withDefaultNamespace("textures/" + texture + ".png"), x, y, (float) u, (float) v, width, height, 256, 256);
    }

    public void effect(String effect, int x, int y, float alpha) {
        Identifier texture = Identifier.withDefaultNamespace("textures/mob_effect/" + effect + ".png");
        //? if >=26 {
        graphics.blit(GuiPipeline.TEXTURED, texture, x, y, 0, 0, 18, 18, 18, 18, ARGB.white(alpha));
        //?} else {
        /*tinted(alpha, () -> graphics.blit(texture, x, y, 0, 0, 18, 18, 18, 18));
        *///?}
    }

    public void item(ItemStack stack, int x, int y) {
        if (!stack.isEmpty()) {
            //~ if >=26 'renderFakeItem' -> 'fakeItem'
            graphics.fakeItem(stack, x, y);
        }
    }

    public void count(int count, int x, int y) {
        if (count > 1) {
            String label = String.valueOf(count);
            push();
            above();
            label(Component.literal(label), x + 17 - minecraft.font.width(label), y + 9, 0xFFFFFFFF);
            pop();
        }
    }

    public void slotHighlight(int x, int y, Runnable item) {
        //? if >=26 {
        sprite("container/slot_highlight_back", x - 4, y - 4, 24, 24);
        item.run();
        sprite("container/slot_highlight_front", x - 4, y - 4, 24, 24);
        //?} else {
        /*item.run();
        push();
        above();
        fill(x, y, x + 16, y + 16, 0x80FFFFFF);
        pop();
        *///?}
    }

    public void label(Component text, int x, int y, int color) {
        graphics.text(minecraft.font, text, x, y, color);
    }

    public int textWidth(Component text) {
        return minecraft.font.width(text);
    }

    //? if <26 {
    /*private void tinted(float alpha, Runnable draw) {
        RenderSystem.enableBlend();
        graphics.setColor(1, 1, 1, alpha);
        draw.run();
        graphics.setColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }
    *///?}
}
