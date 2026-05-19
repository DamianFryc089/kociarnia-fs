package damianfryc.chaoschess.core.boards;

import damianfryc.chaoschess.core.models.Board;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BoardFactory {
    private final Map<Integer, BoardDefinition> definitions;
    public static final BoardDefinition DEFAULT_BOARD = new NormalChess();

    @Autowired
    public BoardFactory(List<BoardDefinition> boardDefinitions) {
        this.definitions = boardDefinitions.stream()
                .collect(Collectors.toMap(BoardDefinition::getId, def -> def));
        log.info("Registered board definitions: {}", definitions.size());
    }

    public List<BoardDefinition> getAllDefinitions(boolean includeTest) {
        if (includeTest)
            return new ArrayList<>(definitions.values());
        else
            return this.definitions.values().stream().filter(def -> !def.testOnly()).toList();
    }


    public Board createFromId(int id, int teamCount, int seed) {
        BoardDefinition def = definitions.get(id);
        if (def == null) throw new IllegalArgumentException("Unknown board ID: " + id);

        def.validate(teamCount, seed);
        try{
            return def.create(seed);
        }catch (Exception e)
        {
            log.error("Error creating a new board: {}", e.getMessage());
            throw new RuntimeException("Server error creating a new board");
        }
    }
}
