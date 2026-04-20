package sk.fiit.ithelper.core;

import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.interfaces.Interactable;

import java.util.List;

public class InteractionSystem {

    private static final float DEFAULT_INTERACT_RADIUS = 80f;

    private final float interactRadius;

    public InteractionSystem() {
        this(DEFAULT_INTERACT_RADIUS);
    }

    public InteractionSystem(float interactRadius) {
        this.interactRadius = (interactRadius > 0f) ? interactRadius : DEFAULT_INTERACT_RADIUS;
    }

    public boolean tryInteract(Player player, List<RoomObject> objects, boolean interactPressed) {
        if (!interactPressed || player == null || objects == null || objects.isEmpty()) {
            return false;
        }

        Interactable target = findNearestInteractable(player, objects);
        if (target == null) {
            return false;
        }

        target.interact(player);
        return true;
    }

    public Interactable findNearestInteractable(Player player, List<RoomObject> objects) {
        if (player == null || objects == null || objects.isEmpty()) {
            return null;
        }

        Interactable nearest = null;
        float nearestDistance = Float.MAX_VALUE;

        for (RoomObject obj : objects) {
            if (!(obj instanceof Interactable interactable)) {
                continue;
            }
            if (!interactable.isAvailable()) {
                continue;
            }

            float dist = (float) Math.hypot(obj.getX() - player.getX(), obj.getY() - player.getY());
            if (dist <= interactRadius && dist < nearestDistance) {
                nearestDistance = dist;
                nearest = interactable;
            }
        }

        return nearest;
    }

    public float getInteractRadius() {
        return interactRadius;
    }
}

