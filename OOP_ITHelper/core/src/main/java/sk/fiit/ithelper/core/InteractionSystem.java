package sk.fiit.ithelper.core;

import com.badlogic.gdx.math.Rectangle;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.interfaces.Interactable;
import sk.fiit.ithelper.station.InteractiveObject;

import java.util.List;

public class InteractionSystem {

    private static final float DEFAULT_INTERACT_RADIUS = 25f;

    private final float interactRadius;

    public InteractionSystem() {
        this(DEFAULT_INTERACT_RADIUS);
    }

    public InteractionSystem(float interactRadius) {
        this.interactRadius = (interactRadius > 0f) ? interactRadius : DEFAULT_INTERACT_RADIUS;
    }

    public boolean tryInteract(Player player, List<RoomObject> objects, boolean interactPressed, float delta) {
        if (!interactPressed || player == null || objects == null || objects.isEmpty()) {
            return false;
        }

        Interactable target = findNearestInteractable(player, objects);
        if (target == null) {
            return false;
        }

        target.interact(player, delta);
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

            if (!isWithinInteractionZone(player, obj)) {
                continue;
            }

            float dist = (float) Math.hypot(obj.getX() - player.getX(), obj.getY() - player.getY());
            if (dist < nearestDistance) {
                nearestDistance = dist;
                nearest = interactable;
            }
        }

        return nearest;
    }

    public float getInteractRadius() {
        return interactRadius;
    }

    public boolean isWithinInteractionZone(Player player, Interactable interactable) {
        if (!(interactable instanceof RoomObject roomObject)) {
            return false;
        }
        return isWithinInteractionZone(player, roomObject);
    }

    public boolean isWithinInteractionZone(Player player, RoomObject obj) {
        if (player == null || obj == null) {
            return false;
        }

        Rectangle playerBounds = player.getBounds();
        Rectangle expandedPlayer = new Rectangle(
            playerBounds.x - interactRadius,
            playerBounds.y - interactRadius,
            playerBounds.width + interactRadius * 2f,
            playerBounds.height + interactRadius * 2f
        );

        Rectangle targetBounds;
        if (obj instanceof InteractiveObject interactiveObject) {
            targetBounds = interactiveObject.getBounds();
        } else {
            // Fallback for generic interactables used in tests or future lightweight entities.
            targetBounds = new Rectangle(obj.getX(), obj.getY(), 1f, 1f);
        }

        return expandedPlayer.overlaps(targetBounds);
    }
}

