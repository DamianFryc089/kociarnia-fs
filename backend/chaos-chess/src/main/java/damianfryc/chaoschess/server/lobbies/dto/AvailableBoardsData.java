package damianfryc.chaoschess.server.lobbies.dto;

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
