package damianfryc.chaoschess.server.games.dto;


import damianfryc.chaoschess.core.models.OfferRequest;
import damianfryc.chaoschess.core.models.enums.OfferResult;

public record OfferResponse(OfferRequest.Type type, long playerId, OfferResult offerResult, Integer teamId) {
}
