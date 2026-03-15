package damianfryc.chaoschess.server.chats;

public record ChatMessageOut(
        Long from,
        String type,
        String message
)
{}
