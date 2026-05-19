package damianfryc.chaoschess.core.handlers;

import damianfryc.chaoschess.core.Game;
import damianfryc.chaoschess.core.GameContext;
import damianfryc.chaoschess.core.models.OfferRequest;
import damianfryc.chaoschess.core.models.Team;
import damianfryc.chaoschess.core.models.enums.OfferResult;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class OfferHandler {

    private final GameContext ctx;
    private final Set<Long> playersDraw = new HashSet<>();
    private final Set<Long> playersUndo = new HashSet<>();
    private final List<Set<Long>> resignVotersPerTeam;

    public OfferHandler(GameContext ctx, int teamsCount) {
        this.ctx = ctx;
        this.resignVotersPerTeam = new ArrayList<>();
        for (int i = 0; i < teamsCount; i++)
            this.resignVotersPerTeam.add(new HashSet<>());
    }

    public OfferResult handleOffer(long playerId, OfferRequest offer) {
        // Only currently active players can interact with offers.
        List<Long> playingPlayers = ctx.getPlayingPlayers();
        if (cannotHandleOffer(playerId, playingPlayers, offer.teamId()))
            return OfferResult.NOT_ALLOWED;

        // Each offer type has its own voter set (draw vs undo).
        Set<Long> voters = getOfferVoters(offer.type(), offer.teamId());

        if (offer.isRejection()) {
            // You can reject only when an offer is currently active.
            if (voters.isEmpty())
                return OfferResult.NOT_ALLOWED;
            voters.clear();
            return OfferResult.REJECTED;
        }

        // Add current player's vote; duplicate vote is not allowed.
        boolean added = voters.add(playerId);
        if (!added) return OfferResult.DUPLICATE;

        List<Long> requiredPlayers = offer.type() == OfferRequest.Type.RESIGN
                ? ctx.getTeamPlayers(offer.teamId())
                : playingPlayers;

        // If all required players have voted, apply the offer and clear voters.
        if (voters.containsAll(requiredPlayers)) {
            applyAcceptedOffer(offer);
            voters.clear();
            return OfferResult.ACCEPTED;
        }

        // First vote starts offer, later votes only extend support.
        return voters.size() == 1 ? OfferResult.STARTED : OfferResult.ADDED;
    }

    public void clearVotes() {
        playersDraw.clear();
        playersUndo.clear();
        resignVotersPerTeam.forEach(Set::clear);
    }

    private boolean cannotHandleOffer(long playerId, List<Long> playingPlayers, int teamId) {
        return ctx.getState() == Game.State.OVER ||
                ctx.getTurn() == 0 ||
                !playingPlayers.contains(playerId) ||
                ctx.getTeams().get(teamId) == null ||
                !ctx.getTeams().get(teamId).getPlayers().contains(playerId);
    }

    private Set<Long> getOfferVoters(OfferRequest.Type type, int teamId) {
        return switch (type) {
            case DRAW -> playersDraw;
            case UNDO -> playersUndo;
            case RESIGN -> resignVotersPerTeam.get(teamId);
        };
    }

    private void applyAcceptedOffer(OfferRequest offer) {
        if (offer.type() == OfferRequest.Type.DRAW) {
            List<Team> teams = ctx.getTeams();
            for (int i = 0; i < teams.size(); i++) {
                if (teams.get(i).getStatus() == Team.Status.PLAYING) {
                    ctx.applyTeamStatusChange(i, Team.Status.DREW);
                }
            }
        } else if (offer.type() == OfferRequest.Type.UNDO) {
            ctx.rewindTurn(ctx.getTurn() - 1);

        } else if (offer.type() == OfferRequest.Type.RESIGN) {
            boolean ended = ctx.applyTeamStatusChange(offer.teamId(), Team.Status.LOST);
            if (!ended) {
                ctx.incrementTurnAndAdvance();
            }
        }
    }
}

