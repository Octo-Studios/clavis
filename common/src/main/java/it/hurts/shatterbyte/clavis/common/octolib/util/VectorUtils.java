package it.hurts.shatterbyte.clavis.common.octolib.util;

import org.joml.Vector2f;

/**
 * The 2D helpers from OctoLib 0.6.x VectorUtils that the 1.20.1 OctoLib (0.5.x) doesn't have.
 */
public class VectorUtils {
    public static Vector2f rotate(Vector2f vec, float rotDegrees) {
        float radians = (float) Math.toRadians(rotDegrees);

        float cos = (float) Math.cos(radians);
        float sin = (float) Math.sin(radians);

        float newX = vec.x * cos - vec.y * sin;
        float newY = vec.x * sin + vec.y * cos;

        return new Vector2f(newX, newY);
    }
}
