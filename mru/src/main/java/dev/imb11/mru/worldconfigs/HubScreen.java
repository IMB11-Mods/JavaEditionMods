package dev.imb11.mru.worldconfigs;

import com.mojang.blaze3d.platform.InputConstants;
//? if <26.4 {
/*import net.minecraft.client.InputType;
*///?}
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
//? if >=26 {
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

class HubScreen extends Screen {
    private static final int FOOTER_HEIGHT = 33;
    private static final int LABEL_HEIGHT = 15;
    private static final int LABEL_PADDING = 4;
    private static final int LABEL_GAP = 2;
    private static final int LABEL_BACKGROUND = 0x6B000000;
    private static final int SCREEN_MARGIN = 4;
    private static final long GRACE_NANOS = 120_000_000;

    private final WorldConfig config;
    private final @Nullable Screen parent;
    private final List<ZoneButton> labels = new ArrayList<>();
    private SceneSession session;
    private long lastTarget;

    HubScreen(WorldConfig config, @Nullable Screen parent) {
        super(config.title);
        this.config = config;
        this.parent = parent;
    }

    @Nullable Screen parent() {
        return parent;
    }

    @Override
    public void added() {
        session = SceneSession.open(this, config);
        session.opened(null);
    }

    @Override
    protected void init() {
        labels.clear();
        for (WorldConfig.Zone zone : config.zones) {
            labels.add(addRenderableWidget(new ZoneButton(zone)));
        }
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).bounds(width / 2 - 100, height - 27, 200, 20).build());
    }

    @Override
    public void tick() {
        if (session.failed()) {
            WorldConfig.show(config.fallback.apply(parent));
        }
    }

    @Override
    public void onClose() {
        WorldConfig.show(parent);
    }

    //? if >=26.4 {
    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics) {
        drawScene(guiGraphics, guiGraphics.mouseX(), guiGraphics.mouseY());
        minecraft.gui.hud.extractDeferredSubtitles();
    }
    //?} else if >=26 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        drawScene(guiGraphics, mouseX, mouseY);
        minecraft.gui.hud.extractDeferredSubtitles();
    }
    *///?} else {
    /*@Override
    public void renderBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        drawScene(guiGraphics, mouseX, mouseY);
    }
    *///?}

    //? if >=26 {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return super.mouseClicked(event, doubleClick) || clickScene(event.x(), event.y(), event.button());
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return super.mouseClicked(mouseX, mouseY, button) || clickScene(mouseX, mouseY, button);
    }
    *///?}

    //? if <26.4 {
    /*@Override
    public void mouseMoved(double mouseX, double mouseY) {
        minecraft.setLastInputType(InputType.MOUSE);
    }
    *///?}

    private void drawScene(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        guiGraphics.fill(0, 0, width, height, 0xFF000000);
        session.draw(guiGraphics, width, height);
        if (session.ready()) {
            placeLabels();
            highlight(mouseX, mouseY);
        }
    }

    private void placeLabels() {
        for (ZoneButton label : labels) {
            Vector3f anchor = session.project(session.scene().definition().zones().get(label.zone.id()).labelPos(), width, height);
            label.place(
                Math.max(SCREEN_MARGIN, Math.min(Math.round(anchor.x - label.getWidth() / 2F), width - SCREEN_MARGIN - label.getWidth())),
                Math.max(SCREEN_MARGIN, Math.round(anchor.y) - label.getHeight())
            );
        }
        labels.sort(Comparator.comparingInt(ZoneButton::getY));
        for (int i = 1; i < labels.size(); i++) {
            ZoneButton label = labels.get(i);
            for (ZoneButton above : labels.subList(0, i)) {
                if (label.sharesColumn(above)) {
                    label.setY(Math.max(label.getY(), above.getBottom() + LABEL_GAP));
                }
            }
        }
        for (int i = labels.size() - 1; i >= 0; i--) {
            ZoneButton label = labels.get(i);
            int bottom = height - FOOTER_HEIGHT;
            for (ZoneButton below : labels.subList(i + 1, labels.size())) {
                if (label.sharesColumn(below)) {
                    bottom = Math.min(bottom, below.getY() - LABEL_GAP);
                }
            }
            label.setY(Math.min(label.getY(), bottom - label.getHeight()));
        }
    }

    private void highlight(int mouseX, int mouseY) {
        String target = labels.stream().filter(ZoneButton::isHighlighted).map(label -> label.zone.id()).findFirst().orElse(null);
        if (target == null && !minecraft.getLastInputType().isKeyboard() && getChildAt(mouseX, mouseY).isEmpty()) {
            target = session.pick(mouseX, mouseY, width, height);
        }
        long now = System.nanoTime();
        if (target != null) {
            lastTarget = now;
            session.highlight(target);
        } else if (now - lastTarget > GRACE_NANOS) {
            session.highlight(null);
        }
    }

    private boolean clickScene(double mouseX, double mouseY, int button) {
        if (button != InputConstants.MOUSE_BUTTON_LEFT || !session.ready()) {
            return false;
        }
        String picked = session.pick(mouseX, mouseY, width, height);
        for (ZoneButton label : labels) {
            if (label.zone.id().equals(picked)) {
                label.playDownSound(minecraft.getSoundManager());
                open(label.zone);
                return true;
            }
        }
        return false;
    }

    private float labelScale() {
        int guiScale = (int) minecraft.getWindow().getGuiScale();
        return (float) Math.ceilDiv(guiScale * 2, 3) / guiScale;
    }

    private void open(WorldConfig.Zone zone) {
        session.opened(zone.id());
        zone.open().accept(this);
        if (WorldConfig.shown() == this) {
            session.opened(null);
        }
    }

    private final class ZoneButton extends AbstractButton {
        private final WorldConfig.Zone zone;
        private final Component highlightedLabel;

        private ZoneButton(WorldConfig.Zone zone) {
            super(0, 0, Mth.ceil((font.width(zone.label()) + 2 * LABEL_PADDING) * labelScale()), Mth.ceil(LABEL_HEIGHT * labelScale()), zone.label());
            this.zone = zone;
            this.highlightedLabel = zone.label().copy().withColor(SceneView.OUTLINE);
            this.visible = session.ready();
        }

        private void place(int x, int y) {
            setPosition(x, y);
            visible = true;
        }

        private boolean sharesColumn(ZoneButton other) {
            return getX() < other.getRight() && other.getX() < getRight();
        }

        //? if <26.4 {
        /*boolean isHighlighted() {
            return minecraft.getLastInputType().isKeyboard() ? isFocused() : isHovered();
        }
        *///?}

        //? if >=26 {
        @Override
        public void onPress(InputWithModifiers input) {
            open(zone);
        }
        //?} else {
        /*@Override
        public void onPress() {
            open(zone);
        }
        *///?}

        //? if >=26.4 {
        @Override
        protected void extractContents(GuiGraphicsExtractor guiGraphics) {
        //?} else if >=26 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        *///?} else {
        /*@Override
        protected void renderWidget(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        *///?}
            guiGraphics.fill(getX(), getY(), getRight(), getBottom(), LABEL_BACKGROUND);
            //? if >=26 {
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate(getX(), getY());
            guiGraphics.pose().scale(labelScale());
            //?} else {
            /*guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(getX(), getY(), 0);
            guiGraphics.pose().scale(labelScale(), labelScale(), 1);
            *///?}
            guiGraphics.text(font, zone.id().equals(session.highlighted()) ? highlightedLabel : getMessage(), LABEL_PADDING, LABEL_PADDING, -1);
            //? if >=26 {
            guiGraphics.pose().popMatrix();
            //?} else {
            /*guiGraphics.pose().popPose();
            *///?}
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
