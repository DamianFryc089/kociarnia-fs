package damianfryc.chaoschess.core.boards;

import damianfryc.chaoschess.core.models.Board;

public interface BoardDefinition {
    int getId();

    default String getName() {
        return "Board " + getId();
    }

    default String getDescription() {
        return "Description for board " + getId();
    }

    default int getRequiredTeams() {
        return 2;
    }

    default int getWidth() {
        return 8;
    }

    default int getHeight() {
        return 8;
    }

    default boolean testOnly() {
        return true;
    }

    default void validate(int teamCount) {
        if (teamCount != getRequiredTeams()) {
            throw new IllegalArgumentException(
                    "Board " + getId() + " requires " + getRequiredTeams() + " teams, but got " + teamCount
            );
        }
    }

    Board create();
}