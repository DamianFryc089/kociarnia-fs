import {
  Component,
  computed,
  DestroyRef,
  effect,
  ElementRef,
  inject,
  input,
  model,
  OnDestroy,
  output,
  PLATFORM_ID,
  signal
} from '@angular/core';
import {ActionRequest, StateChange} from '../../../../core/models/chess/chess-game.models';
import {isPlatformBrowser, NgOptimizedImage} from '@angular/common';
import {ChessSoundService} from '../../../../core/services/chess/chess-sound.service';

@Component({
  selector: 'mws-chess-board',
  imports: [
    NgOptimizedImage
  ],
  templateUrl: './chess-board.component.html',
  styleUrl: './chess-board.component.scss'
})
export class ChessBoardComponent implements OnDestroy {
  private readonly elementRef = inject(ElementRef<HTMLElement>);
  private readonly platformId = inject(PLATFORM_ID);
  private readonly chessSoundService = inject(ChessSoundService);
  boardInput = model.required<string[][]>();
  boardRotation = input(0);
  actionRequest = output<ActionRequest>();
  displayBoard = signal<string[][]>([]);
  selectedSquare = signal<number[] | null>(null);
  lastMove = signal<{ from: number[]; to: number[] } | null>(null);
  private actionQueue: Promise<void> = Promise.resolve();
  private readonly brokenImages = new Set<string>();

  animationDuration = 200;

  private readonly destroyRef = inject(DestroyRef);
  private isDestroyed = false;

  promotionInfo = signal<{ x: number, y: number, pieceTypes: string[], wasYourTurn: boolean } | null>(null)
  promoSize = signal("32px");
  private readonly resizeObserver: ResizeObserver | null;

  constructor() {
    this.resizeObserver = isPlatformBrowser(this.platformId) && typeof ResizeObserver !== 'undefined'
      ? new ResizeObserver(() => {
        const info = this.promotionInfo();
        if (info != null) this.needPromotionAnimation(info.x, info.y);
      })
      : null;

    this.resizeObserver?.observe(this.elementRef.nativeElement);
    this.destroyRef.onDestroy(() => {
      this.isDestroyed = true;
    });
    effect(() => {
      const newBoard = this.boardInput();
      this.promotionInfo.set(null);
      this.lastMove.set(null);
      this.displayBoard.set(newBoard);
    });
  }


  async setChanges(changes: StateChange[], wasYourTurn: boolean) {
    this.actionQueue = this.actionQueue.then(async () => {
      await this.update(changes, wasYourTurn);
    });
    return this.actionQueue;
  }

  async update(changes: StateChange[], wasYourTurn: boolean) {
    this.promotionInfo.set(null);
    const firstMove = changes.find(change => change.type === 'MOVE');
    if (firstMove) {
      this.lastMove.set({
        from: [...firstMove.positionFrom],
        to: [...firstMove.positionTo]
      });
    }

    for (let i = 0; i < changes.length; i++) {
      if (this.isDestroyed) return;

      if (changes[i].type === 'MOVE') {
        if (changes[i + 1]?.type !== 'REMOVE') {
          this.chessSoundService.playMove();
        }
        await this.moveAnimation(changes[i]);
        if (changes[i + 1]?.type != "REMOVE")
          this.applyChangeToBoard(changes[i]);

      } else if (changes[i].type === 'REMOVE') {
        this.chessSoundService.playCapture();
        await this.removeAnimation(changes[i]);
        this.applyChangeToBoard(changes[i]);
        if (changes[i - 1]?.type == "MOVE")
          this.applyChangeToBoard(changes[i - 1]);

      } else if (changes[i].type === 'PROMOTION') {
        this.chessSoundService.playPromotion();
        await this.promoteAnimation(changes[i]);
        this.applyChangeToBoard(changes[i]);

      } else if (changes[i].type === 'NEED_PROMOTION') {
        const promX = changes[i].positionFrom.at(0);
        const promY = changes[i].positionFrom.at(1);
        const types = changes[i].promotionTo.split("+");
        if (promX == null || promY == null || types.length == 0) continue;

        this.promotionInfo.set({x: promX, y: promY, pieceTypes: types, wasYourTurn: wasYourTurn})
        this.needPromotionAnimation(promX, promY);
      }
    }

    if (this.isDestroyed) return;

    await new Promise(resolve => setTimeout(resolve, 0));
    const pieces = document.querySelectorAll('.piece');
    pieces.forEach(el => {
      el.getAnimations().forEach(anim => anim.cancel());
    });
  }

  private applyChangeToBoard(change: StateChange) {
    this.displayBoard.update(current => {
      const next = current.map(column => [...column]);

      if (change.type === 'MOVE') {
        const [fx, fy] = change.positionFrom;
        const [tx, ty] = change.positionTo;
        next[tx][ty] = next[fx][fy];
        next[fx][fy] = null as any;
      } else if (change.type === 'REMOVE') {
        const [fx, fy] = change.positionFrom;
        next[fx][fy] = null as any;
      } else if (change.type === 'PROMOTION') {
        const [fx, fy] = change.positionFrom;
        next[fx][fy] = change.promotionTo + "_" + this.getPieceData(next[fx][fy])?.teamId;
      }
      return next;
    });
  }


  handleSquareClick(x: number, y: number) {
    const currentFrom = this.selectedSquare();

    if (!currentFrom) {
      // First select
      this.selectedSquare.set([x, y]);
    } else {
      // Second select
      const move: ActionRequest = {
        moveFrom: currentFrom,
        moveTo: [x, y],
        piecePromotion: ""
      };

      this.actionRequest.emit(move);
      this.selectedSquare.set(null);
    }
  }

  handlePromotionSelected(pieceType: string) {
    if (!this.promotionInfo()?.wasYourTurn)
      return;
    const move: ActionRequest = {
      moveFrom: [],
      moveTo: [],
      piecePromotion: pieceType
    };

    this.actionRequest.emit(move);
    this.promotionInfo.set(null);
  }

  getPieceData(pieceStr: string | null) {
    if (!pieceStr) return null;
    const [type, teamId] = pieceStr.split('_');
    return {type, teamId};
  }

  getPieceImage(type: string): string | null {
    const path = `/images/chess-pieces/chess_${type.toLowerCase()}.png`;
    if (this.brokenImages.has(path)) return null;
    return path;
  }

  handleImageError(type: string) {
    const path = `/images/chess-pieces/chess_${type.toLowerCase()}.png`;
    this.brokenImages.add(path);
  }

  isLastMoveSquare(x: number, y: number) {
    const lastMove = this.lastMove();
    if (!lastMove) return false;

    return (lastMove.from[0] === x && lastMove.from[1] === y)
      || (lastMove.to[0] === x && lastMove.to[1] === y);
  }


  private async moveAnimation(change: StateChange): Promise<void> {
    const [fx, fy] = change.positionFrom;
    const [tx, ty] = change.positionTo;

    const pieceEl = document.querySelector(`[data-pos="${fx}-${fy}"] .piece`);
    const targetSquareEl = document.querySelector(`[data-pos="${tx}-${ty}"]`);

    if (!pieceEl || !targetSquareEl)
      return;

    const fromRect = pieceEl.getBoundingClientRect();
    const toRect = targetSquareEl.getBoundingClientRect()

    const fromCenterX = fromRect.left + fromRect.width / 2;
    const fromCenterY = fromRect.top + fromRect.height / 2;
    const toCenterX = toRect.left + toRect.width / 2;
    const toCenterY = toRect.top + toRect.height / 2;

    const deltaX = toCenterX - fromCenterX;
    const deltaY = toCenterY - fromCenterY;

    const anim = pieceEl.animate([
      {transform: 'translate(0, 0)', zIndex: 100},
      {transform: `translate(${deltaX}px, ${deltaY}px)`, zIndex: 100}
    ], {
      duration: this.animationDuration,
      easing: 'ease-in-out',
      fill: 'forwards'
    });
    return anim.finished as any;
  }

  private async removeAnimation(change: StateChange) {
    const [fx, fy] = change.positionFrom;

    const pieceEl = document.querySelector(`[data-pos="${fx}-${fy}"] .piece`);

    if (!pieceEl) return;

    const squareSize = (pieceEl.parentElement as HTMLElement).offsetWidth;
    const offset = squareSize * 1.5;

    const anim = pieceEl.animate([
      {transform: 'translate(0, 0) scale(1)', opacity: 1, zIndex: 100},
      {transform: `translate(${-offset}px, ${-offset}px) scale(0.3)`, opacity: 0, zIndex: 100}
    ], {
      duration: this.animationDuration,
      easing: 'ease-in-out',
      // fill: 'forwards'
    });

    return anim.finished as any;
  }


  ngOnDestroy() {
    this.resizeObserver?.disconnect();
  }

  private needPromotionAnimation(fx: number, fy: number) {

    const square = document.querySelector(`[data-pos="${fx}-${fy}"]`);
    if (!square) return;

    const promWindow = document.querySelector<HTMLElement>('.promotion-window');
    if (!promWindow) return;

    const rect = square.getBoundingClientRect();
    const hostRect = (this.elementRef.nativeElement as HTMLElement).getBoundingClientRect();

    const info = this.promotionInfo()?.pieceTypes;
    if (info == null) return;

    const rows = Math.ceil(info.length / 4);
    const sizeMult = 0.75;
    this.promoSize.set(`${rect.width * sizeMult}px`);
    const newWindowWidth = (rect.width * sizeMult + 6) * 4;
    const newWindowHeight = (rect.height * sizeMult + 6) * rows;

    promWindow.style.width = `${newWindowWidth}px`;
    promWindow.style.height = `${newWindowHeight}px`;

    promWindow.style.left = `${rect.left - hostRect.left - newWindowWidth / 2 + rect.width / 2}px`;
    promWindow.style.top = `${rect.top - hostRect.top - newWindowHeight}px`;

  }

  private async promoteAnimation(change: StateChange) {
    const [fx, fy] = change.positionFrom;

    const pieceEl = document.querySelector(`[data-pos="${fx}-${fy}"] .piece`);

    if (!pieceEl || !change.promotionTo) return;

    const anim = pieceEl.animate([
      {transform: 'translate(0, 0)', zIndex: 100},
      {transform: `translate(0, -25px)`, zIndex: 100},
      {transform: `translate(0, 0)`, zIndex: 100}
    ], {
      duration: this.animationDuration,
      easing: 'ease-in-out',
      fill: 'forwards'
    });

    return anim.finished as any;
  }

  mapDisplayToBoard = computed(() => {
    const board = this.displayBoard();
    const width = board.length;
    const height = board[0].length;
    const rot = this.boardRotation();

    return (x: number, y: number) => {
      const visualX = x;
      const visualY = height - 1 - y;

      switch (rot) {
        case 1:
          return {x: width - 1 - visualX, y: height - 1 - visualY};
        case 2:
          return {x: visualY, y: width - 1 - visualX};
        case 3:
          return {x: height - 1 - visualY, y: visualX};
        default:
          return {x: visualX, y: visualY};
      }
    };
  });

}
