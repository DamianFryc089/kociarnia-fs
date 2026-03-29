package damianfryc.chaoschess.server.lobbies.dto;

import java.util.List;

public record BoardsDataResponse(
        List<AvailableBoardsData> boards
) {
    public record AvailableBoardsData(
            int boardId,
            String name,
            String description,
            int requiredTeams,
            int width,
            int height,
            boolean supportsSeed,
            int minSeed,
            int maxSeed
    ) {
    }
}
