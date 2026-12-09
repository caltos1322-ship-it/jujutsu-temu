package com.example.jujutsumod;

import java.util.ArrayList;
import java.util.List;

/** Pequeño planificador de tareas por tick (animaciones de habilidades). */
public final class Scheduler {
    private Scheduler() {}

    public interface Task {
        /** @return true cuando la tarea terminó. */
        boolean tick();
    }

    private static final List<Task> TASKS = new ArrayList<>();
    private static final List<Task> PENDING = new ArrayList<>();

    public static void add(Task t) { PENDING.add(t); }

    public static void tick() {
        if (!PENDING.isEmpty()) {
            TASKS.addAll(PENDING);
            PENDING.clear();
        }
        TASKS.removeIf(t -> {
            try {
                return t.tick();
            } catch (Exception ex) {
                ex.printStackTrace();
                return true;
            }
        });
    }

    public static void clear() {
        TASKS.clear();
        PENDING.clear();
    }
}
