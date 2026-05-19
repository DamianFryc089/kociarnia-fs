package damianfryc.chaoschess.server.utils;

public record WsMessage<T>(
        String type,
        T payload
) {}
