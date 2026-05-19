import {Component, effect, input, output, signal} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {TranslocoPipe} from '@jsverse/transloco';
import {AvailableBoard} from '../../../../core/models/chess/chess-board.models';

@Component({
  selector: 'mws-lobby-board-config',
  standalone: true,
  imports: [FormsModule, TranslocoPipe],
  templateUrl: './lobby-board-config.component.html',
  styleUrl: './lobby-board-config.component.scss'
})
export class LobbyBoardConfigComponent {
  availableBoards = input.required<AvailableBoard[]>();
  selectedBoardId = input.required<number>();
  boardSeed = input.required<number>();
  disabled = input(false);

  boardChanged = output<AvailableBoard>();
  seedChanged = output<number>();

  localBoardId = signal(1);
  seedInput = signal('');
  selectedBoard = signal<AvailableBoard | undefined>(undefined);

  constructor() {
    effect(() => {
      const boardId = this.selectedBoardId();
      const boards = this.availableBoards();
      const board = boards.find(candidate => candidate.boardId === Number(boardId));

      this.localBoardId.set(boardId);
      this.selectedBoard.set(board);
      this.seedInput.set(this.boardSeed() === 0 ? '' : String(this.boardSeed()));
    });
  }

  handleBoardChange() {
    const boardId = Number(this.localBoardId());
    const board = this.availableBoards().find(candidate => candidate.boardId === boardId);
    if (board == null) return;

    this.selectedBoard.set(board);
    this.seedInput.set('');
    this.boardChanged.emit(board);
  }

  onSeedInput(event: Event) {
    const value = (event.target as HTMLInputElement).value;
    this.seedInput.set(value);
  }

  applySeedChange() {
    const parsedSeed = this.parseSeedInput(this.seedInput());
    this.seedInput.set(parsedSeed === 0 ? '' : String(parsedSeed));
    if (parsedSeed === this.boardSeed()) return;
    this.seedChanged.emit(parsedSeed);
  }

  private parseSeedInput(value: string): number {
    const board = this.selectedBoard();
    if (!board?.supportsSeed) return 0;

    const trimmed = value.trim();
    if (trimmed === '') return 0;

    const seed = Number(trimmed);
    if (!Number.isInteger(seed)) return 0;
    if (seed < board.minSeed || seed > board.maxSeed) return 0;
    return seed;
  }
}
