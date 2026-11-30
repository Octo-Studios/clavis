package it.hurts.shatterbyte.clavis.common.octolib.util;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec2;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * Backport of OctoLib 0.6.x RenderUtils (only what Clavis uses) to the 1.20.1 vertex API.
 */
public class RenderUtils {
    public static Vec2 toScreenCoords(Matrix4f matrix, double x, double y) {
        Matrix4f inverse = new Matrix4f(matrix);
        inverse.invert();
        return toViewportCoords(inverse, x, y);
    }

    public static Vec2 toViewportCoords(Matrix4f matrix, double x, double y) {
        Vector4f vec = new Vector4f((float) x, (float) y, 0.0f, 1.0f);
        vec = matrix.transform(vec);
        return new Vec2(vec.x(), vec.y());
    }

    public static void renderTextureFromCenter(PoseStack matrix, float centerX, float centerY, float width, float height, float scale, float zOffset) {
        renderTextureFromCenter(matrix, centerX, centerY, 0, 0, width, height, width, height, scale, zOffset);
    }

    public static void renderTextureFromCenter(PoseStack matrix, float centerX, float centerY, float texOffX, float texOffY, float texWidth, float texHeight, float width,
                                               float height, float scale, float zOffset) {
        BufferBuilder builder = Tesselator.getInstance().getBuilder();

        RenderSystem.setShader(GameRenderer::getPositionTexShader);

        matrix.pushPose();

        matrix.translate(centerX, centerY, 0);
        matrix.scale(scale, scale, scale);

        Matrix4f m = matrix.last().pose();

        float u1 = texOffX / texWidth;
        float u2 = (texOffX + width) / texWidth;
        float v1 = texOffY / texHeight;
        float v2 = (texOffY + height) / texHeight;

        float w2 = width / 2F;
        float h2 = height / 2F;

        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.vertex(m, -w2, +h2, zOffset).uv(u1, v2).endVertex();
        builder.vertex(m, +w2, +h2, zOffset).uv(u2, v2).endVertex();
        builder.vertex(m, +w2, -h2, zOffset).uv(u2, v1).endVertex();
        builder.vertex(m, -w2, -h2, zOffset).uv(u1, v1).endVertex();

        matrix.popPose();

        BufferUploader.drawWithShader(builder.end());
    }

    public static void renderTilingTexture(PoseStack matrix, float x, float y, float texOffX, float texOffY,
                                           float texWidth, float texHeight, float width, float height,
                                           float zOffset, boolean tileHorizontally, boolean tileVertically) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);

        float uStart = texOffX / texWidth;
        float vStart = texOffY / texHeight;
        float uRange = tileHorizontally ? (width / texWidth) : 1.0f;
        float vRange = tileVertically ? (height / texHeight) : 1.0f;
        float uEnd = uStart + uRange;
        float vEnd = vStart + vRange;

        BufferBuilder builder = Tesselator.getInstance().getBuilder();

        matrix.pushPose();
        matrix.translate(x, y, 0);
        Matrix4f m = matrix.last().pose();

        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.vertex(m, 0f, height, zOffset).uv(uStart, vEnd).endVertex();
        builder.vertex(m, width, height, zOffset).uv(uEnd, vEnd).endVertex();
        builder.vertex(m, width, 0f, zOffset).uv(uEnd, vStart).endVertex();
        builder.vertex(m, 0f, 0f, zOffset).uv(uStart, vStart).endVertex();

        matrix.popPose();
        BufferUploader.drawWithShader(builder.end());
    }
}
