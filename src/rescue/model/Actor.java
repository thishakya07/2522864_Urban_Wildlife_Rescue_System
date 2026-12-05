package rescue.model;

import rescue.enums.Action;

import java.util.Set;

public interface Actor {
    String getName();
    String getRole();
    Set<Action> allowedActions();

    default boolean canPerform(Action action) { return allowedActions().contains(action); }
}