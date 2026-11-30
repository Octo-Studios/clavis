package it.hurts.shatterbyte.clavis.common.octolib.client.animation.easing;

@FunctionalInterface
public interface Interpolator<T> {
    T lerp(T from, T to, double t);
}