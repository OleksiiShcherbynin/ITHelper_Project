package sk.fiit.ithelper.interfaces;

import sk.fiit.ithelper.entity.Player;

public interface Interactable {

    String getName();

    boolean isAvailable();

    void interact(Player player);

    String getInteractionHint();
}
