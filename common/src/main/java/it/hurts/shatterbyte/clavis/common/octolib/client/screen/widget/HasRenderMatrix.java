package it.hurts.shatterbyte.clavis.common.octolib.client.screen.widget;

import org.joml.Matrix4f;

public interface HasRenderMatrix {
    Matrix4f getMatrix();
    void setMatrix(Matrix4f matrix);
}
