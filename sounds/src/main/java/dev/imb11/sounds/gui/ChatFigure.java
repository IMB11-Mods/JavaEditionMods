package dev.imb11.sounds.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.imb11.mru.worldconfigs.ActorLevel;
import dev.imb11.mru.worldconfigs.EntityActor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//? if >=26 {
import net.minecraft.client.entity.ClientMannequin;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.level.Level;
//?} else {
/*import com.mojang.serialization.Dynamic;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
*///?}
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.function.Function;

public class ChatFigure extends EntityActor<LivingEntity> {
    private static final float CAMERA_YAW = 135;
    private static final float CAMERA_PITCH = 37;
    private static final int LINE_BACKGROUND = 0x73000000;

    private final float body;
    private final float turn;
    private final float lineHeight;
    private final @Nullable Component line;
    private float attention;

    public ChatFigure(Function<ActorLevel, LivingEntity> entity, float body, float turn, float lineHeight, @Nullable Component line) {
        super(entity);
        this.body = body;
        this.turn = turn;
        this.lineHeight = lineHeight;
        this.line = line;
    }

    //? if >=26 {
    public static LivingEntity player(ActorLevel level, String skin, PlayerModelType model, boolean seated) {
        PlayerSkin look = PlayerSkin.insecure(new ClientAsset.ResourceTexture(Identifier.withDefaultNamespace("entity/player/" + model.getSerializedName() + "/" + skin)), null, null, model);
        ClientMannequin player = new ClientMannequin(level, null) {
            @Override
            public PlayerSkin getSkin() {
                return look;
            }
        };
        if (seated) player.startRiding(new Minecart(EntityTypes.MINECART, level), true, false);
        return player;
    }
    //?}

    public static LivingEntity librarian(ActorLevel level) {
        //? if >=26 {
        Villager villager = new Villager(EntityTypes.VILLAGER, level) {
            @Override
            protected Brain<Villager> makeBrain(Brain.Packed packed) {
                return new Brain<>();
            }

            @Override
            protected PathNavigation createNavigation(Level level) {
                return super.createNavigation(null);
            }
        };
        villager.setVillagerData(new VillagerData(BuiltInRegistries.VILLAGER_TYPE.getOrThrow(VillagerType.TAIGA), BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(VillagerProfession.LIBRARIAN), 3));
        //?} else {
        /*Villager villager = new Villager(EntityType.VILLAGER, level) {
            @Override
            protected Brain<?> makeBrain(Dynamic<?> packed) {
                return brainProvider().makeBrain(packed);
            }
        };
        villager.setVillagerData(new VillagerData(VillagerType.TAIGA, VillagerProfession.LIBRARIAN, 3));
        villager.setPos(0, 1000, 0);
        *///?}
        return villager;
    }

    @Override
    protected void tick(Frame frame) {
        entity.tickCount++;
    }

    @Override
    //? if >=26 {
    public void draw(Frame frame, PoseStack poses, SubmitNodeCollector out) {
    //?} else {
    /*public void draw(Frame frame, PoseStack poses, MultiBufferSource out) {
        Minecraft.getInstance().getEntityRenderDispatcher().prepare(entity.level(), new Camera(), null);
    *///?}
        attention = Math.clamp(attention + frame.deltaSeconds() * (frame.hovered() ? 5 : -5), 0, 1);
        float eased = (float) Mth.smoothstep(attention);
        entity.yBodyRotO = entity.yBodyRot = body;
        entity.yHeadRotO = entity.yHeadRot = body + Mth.lerp(eased, Mth.sin(frame.seconds() * .6F + turn) * 12, turn);
        entity.setXRot(6 + Mth.sin(frame.seconds() * .9F + turn) * 4);
        entity.xRotO = entity.getXRot();
        super.draw(frame, poses, out);
        if (line == null || attention == 0) return;

        Font font = Minecraft.getInstance().font;
        poses.translate(0, lineHeight, 0);
        poses.mulPose(new Matrix4f().rotationYXZ((180 - CAMERA_YAW) * Mth.DEG_TO_RAD, -CAMERA_PITCH * Mth.DEG_TO_RAD, 0).translate(0, 0, .5F));
        //? if >=26 {
        poses.scale(.05F * eased, -.05F * eased, 1);
        out.submitText(poses, -font.width(line) / 2F, -9, line.getVisualOrderText(), false, Font.DisplayMode.NORMAL, frame.packedLight(), -1, LINE_BACKGROUND, 0);
        //?} else {
        /*poses.scale(.05F * eased, -.05F * eased, -1);
        font.drawInBatch(line, -font.width(line) / 2F, -9, -1, false, poses.last().pose(), out, Font.DisplayMode.NORMAL, LINE_BACKGROUND, frame.packedLight());
        *///?}
    }
}
