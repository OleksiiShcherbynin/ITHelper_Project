package sk.fiit.ithelper.core;

import com.badlogic.gdx.math.Rectangle;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.interfaces.Interactable;
import sk.fiit.ithelper.station.InteractiveObject;

import java.util.List;

import java.util.HashMap;
import java.util.Map;

/**
 * The type Interaction system.
 */
public class InteractionSystem {

    private static final float DEFAULT_INTERACT_RADIUS = 25f;

    private final float interactRadius;
    private final Map<String, Rectangle> interactionZones;

    /**
     * Instantiates a new Interaction system.
     */
    public InteractionSystem() {
        this(DEFAULT_INTERACT_RADIUS, new HashMap<>());
    }

    /**
     * Instantiates a new Interaction system.
     *
     * @param interactRadius the interact radius
     */
    public InteractionSystem(float interactRadius) {
        this(interactRadius, new HashMap<>());
    }

    /**
     * Instantiates a new Interaction system.
     *
     * @param interactRadius   the interact radius
     * @param interactionZones the interaction zones
     */
    public InteractionSystem(float interactRadius, Map<String, Rectangle> interactionZones) {
        this.interactRadius = (interactRadius > 0f) ? interactRadius : DEFAULT_INTERACT_RADIUS;
        this.interactionZones = interactionZones != null ? interactionZones : new HashMap<>();
    }

    /**
     * Try interact boolean.
     *
     * @param player          the player
     * @param objects         the objects
     * @param interactPressed the interact pressed
     * @param delta           the delta
     * @return the boolean
     */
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

    /**
     * Find nearest interactable interactable.
     *
     * @param player  the player
     * @param objects the objects
     * @return the interactable
     */
    public Interactable findNearestInteractable(Player player, List<RoomObject> objects) {
        if (player == null || objects == null || objects.isEmpty()) {
            return null;
        }

        return objects.stream()
            .filter(obj -> obj instanceof Interactable)
            .map(obj -> (Interactable) obj)
            .filter(interactable -> interactable.isAvailable() || (interactable instanceof InteractiveObject io && io.getState() == sk.fiit.ithelper.station.StationState.BUSY))
            .filter(interactable -> isWithinInteractionZone(player, (RoomObject) interactable))
            .min((o1, o2) -> {
                float d1 = (float) Math.hypot(((RoomObject) o1).getX() - player.getX(), ((RoomObject) o1).getY() - player.getY());
                float d2 = (float) Math.hypot(((RoomObject) o2).getX() - player.getX(), ((RoomObject) o2).getY() - player.getY());
                return Float.compare(d1, d2);
            })
            .orElse(null);
    }

    /**
     * Gets interact radius.
     *
     * @return the interact radius
     */
    public float getInteractRadius() {
        return interactRadius;
    }

    /**
     * Is within interaction zone boolean.
     *
     * @param player       the player
     * @param interactable the interactable
     * @return the boolean
     */
    public boolean isWithinInteractionZone(Player player, Interactable interactable) {
        if (!(interactable instanceof RoomObject roomObject)) {
            return false;
        }
        return isWithinInteractionZone(player, roomObject);
    }

    /**
     * Is within interaction zone boolean.
     *
     * @param player the player
     * @param obj    the obj
     * @return the boolean
     */
    public boolean isWithinInteractionZone(Player player, RoomObject obj) {
        if (player == null || obj == null) {
            return false;
        }

        if (obj instanceof InteractiveObject interactiveObject) {
            String stationId = interactiveObject.getStationId();
            if (interactionZones.containsKey(stationId)) {
                Rectangle zone = interactionZones.get(stationId);
                return player.getBounds().overlaps(zone);
            }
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
            targetBounds = new Rectangle(obj.getX(), obj.getY(), 1f, 1f);
        }

        return expandedPlayer.overlaps(targetBounds);
    }
}
