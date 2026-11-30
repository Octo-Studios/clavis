package it.hurts.shatterbyte.clavis.common.octolib.client.animation;

import com.mojang.blaze3d.systems.RenderSystem;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.LockSupport;

public class TweenSystem {
    private static final List<Tween> TWEENS = new ArrayList<>();
    private static final Queue<Tween> PENDING = new ConcurrentLinkedQueue<>();

    private static boolean running = false;

    public static void init() {
        if (running) return; // prevent multiple threads
        running = true;

        Thread tweenThread = new Thread(() -> {
            while (running) {
                if (TWEENS.isEmpty() && PENDING.isEmpty()) {
                    LockSupport.parkNanos(2000000L);
                    continue;
                }

                Tween tween;
                while ((tween = PENDING.poll()) != null) {
                    if (!TWEENS.contains(tween)) {
                        TWEENS.add(tween);
                    }
                }

                updateAll();

                LockSupport.parkNanos(2000000L);
            }
        }, "Tween thread");

        tweenThread.setDaemon(true); // dies when the app dies
        tweenThread.start();
    }

    protected static void addTween(Tween tween) {
        PENDING.add(tween);
    }

    public static void updateAll() {
        List<Tween> toRemove = new ArrayList<>();

        TWEENS.forEach(tween -> {
            if (!tween.step()) {
                tween.clear();
                toRemove.add(tween);
            }
        });
        TWEENS.removeAll(toRemove);
    }

    public static class RenderThreadExecutor {
        private static final Queue<Runnable> renderQueue = new ConcurrentLinkedQueue<>();

        public static void runOnRenderThread(Runnable task) {
            renderQueue.add(task);
        }

        public static void executeAll() {
            Runnable task;
            while ((task = renderQueue.poll()) != null) {
                task.run();
            }
        }
    }

    public static class ServerThreadExecutor {
        private static final Queue<Runnable> serverQueue = new ConcurrentLinkedQueue<>();

        public static void runOnServerThread(Runnable task) {
            serverQueue.add(task);
        }

        public static void executeAll() {
            Runnable task;
            while ((task = serverQueue.poll()) != null) {
                task.run();
            }
        }
    }
}
