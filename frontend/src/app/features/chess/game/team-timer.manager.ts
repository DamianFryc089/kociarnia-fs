import {GameStateValue, Team} from '../../../core/models/chess/chess-game.models';

export class TeamTimerManager {
  private timerId?: ReturnType<typeof setInterval>;
  private lastTick = 0;
  private readonly tickIntervalMs = 100;

  private currentTeamId: number | null = null;
  private teams: Team[] = [];


  constructor(private readonly onUpdate: (teams: Team[]) => void) {}

  updateTimerData(gameState: GameStateValue | undefined) {
    if (gameState == undefined) {
      this.stop();
      return;
    }

    this.teams = gameState.teams;
    const turnEntry = gameState.turnOrder[gameState.turnPointer];
    this.currentTeamId = turnEntry ? turnEntry.teamId : null;

    this.lastTick = Date.now();

    if (gameState.gameState !== 'RUNNING') {
      this.stop();
      return;
    }

    if (!this.timerId) {
      this.lastTick = Date.now();
      this.timerId = setInterval(() => this.tick(), this.tickIntervalMs);
    }
  }

  private tick()
  {
    const currentTeam = this.teams.find(t => t.teamId === this.currentTeamId);
    if (currentTeam == null  || currentTeam.time === -1) {
      this.stop();
      return;
    }

    const now = Date.now();
    const delta = now - this.lastTick;
    this.lastTick = now;

    const newTime = Math.max(0, currentTeam.time - delta);

    this.teams = this.teams.map((t: Team) => {
      if (t.teamId !== currentTeam.teamId) return t;
      return { ...t, time: newTime };
    });

    try {
      this.onUpdate(this.teams);
    } catch (e) {
      console.error('TeamTimerManager onUpdate error', e);
    }
  }

  stop() {
    if (this.timerId) {
      clearInterval(this.timerId);
      this.timerId = undefined;
    }
  }

  dispose() {
    this.stop();
    this.teams = [];
  }
}


