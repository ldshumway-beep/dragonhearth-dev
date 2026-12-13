package dev.dragonhearth.tweaks;

import java.lang.reflect.Method;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import org.joml.Matrix4f;

/**
 * Client only. Draws name tags the vanilla way (same position, same rules for when they show), but
 * without the dark background box and at full brightness with a text shadow. Some shader packs (Bliss)
 * turn the see-through background solid black and darken the text with the scene's lighting, which
 * makes names unreadable. If anything here fails, the vanilla name tag is drawn instead.
 */
final class NameTagClarity {
    private static Method shouldShowName;
    private static boolean broken;

    private NameTagClarity() {}

    static void register() {
        NeoForge.EVENT_BUS.addListener(NameTagClarity::onNameTag);
    }

    private static void onNameTag(RenderNameTagEvent event) {
        if (broken || !FtbSidebarCentering.CLEAR_NAME_TAGS.get() || event.canRender().isFalse()) {
            return;
        }
        Entity entity = event.getEntity();
        EntityRenderer<?> renderer = event.getEntityRenderer();
        try {
            if (event.canRender().isDefault() && !shouldShow(renderer, entity)) {
                return;
            }
            event.setCanRender(TriState.FALSE);
            draw(entity, event.getContent(), renderer, event.getPoseStack(), event.getMultiBufferSource(), event.getPartialTick());
        } catch (Throwable t) {
            broken = true;
            event.setCanRender(TriState.DEFAULT);
            System.err.println("[Dragonhearth Tweaks] clear name tags disabled, using vanilla name tags: " + t);
        }
    }

    private static boolean shouldShow(EntityRenderer<?> renderer, Entity entity) throws ReflectiveOperationException {
        if (shouldShowName == null) {
            Method m = EntityRenderer.class.getDeclaredMethod("shouldShowName", Entity.class);
            m.setAccessible(true);
            shouldShowName = m;
        }
        return (Boolean) shouldShowName.invoke(renderer, entity);
    }

    private static void draw(Entity entity, Component text, EntityRenderer<?> renderer, PoseStack pose,
                             MultiBufferSource buffers, float partialTick) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        if (!ClientHooks.isNameplateInRenderDistance(entity, dispatcher.distanceToSqr(entity))) {
            return;
        }
        Vec3 at = entity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, entity.getViewYRot(partialTick));
        if (at == null) {
            return;
        }
        boolean visible = !entity.isDiscrete(); // sneaking players get the faint, wall-blocked tag like vanilla
        int y = "deadmau5".equals(text.getString()) ? -10 : 0;
        int light = LightTexture.FULL_BRIGHT;
        int background = ((int) (FtbSidebarCentering.NAME_TAG_BACKGROUND.get() * 255.0D) & 0xFF) << 24;

        pose.pushPose();
        pose.translate(at.x, at.y + 0.5D, at.z);
        pose.mulPose(dispatcher.cameraOrientation());
        pose.scale(0.025F, -0.025F, 0.025F);
        Matrix4f matrix = pose.last().pose();
        Font font = renderer.getFont();
        float x = -font.width(text) / 2.0F;
        // faint copy that shows through walls (or the only copy while sneaking)
        font.drawInBatch(text, x, y, 0x40FFFFFF, false, matrix, buffers,
                visible ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, background, light);
        if (visible) {
            font.drawInBatch(text, x, y, 0xFFFFFFFF, true, matrix, buffers, Font.DisplayMode.NORMAL, 0, light);
        }
        pose.popPose();
    }
}
