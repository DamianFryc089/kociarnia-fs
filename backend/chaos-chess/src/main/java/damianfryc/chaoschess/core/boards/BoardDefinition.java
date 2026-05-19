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

    default boolean supportsSeed() {
        return false;
    }

    default int getMinSeed() {
        return 1;
    }

    default int getMaxSeed() {
        return 1;
    }

    default void validate(int teamCount, int seed) {
        if (teamCount != getRequiredTeams()) {
            throw new IllegalArgumentException(
                    "Board " + getId() + " requires " + getRequiredTeams() + " teams, but got " + teamCount
            );
        }

        if (!supportsSeed()) {
            if (seed != 0)
                throw new IllegalArgumentException("Board " + getId() + " does not support seed, got " + seed);
            return;
        }

        if (seed != 0 && (seed < getMinSeed() || seed > getMaxSeed())) {
            throw new IllegalArgumentException(
                    "Board " + getId() + " allows seed 0 or " + getMinSeed() + "-" + getMaxSeed() +
                            ", got " + seed
            );
        }
    }

    default Board create(int seed) {
        return create();
    }

    Board create();
}
