import {Subject} from 'rxjs';
import {webSocket, WebSocketSubject} from 'rxjs/webSocket';
import {WsMessage} from '../models/chess/chess-lobby.models';
import {isPlatformBrowser} from '@angular/common';
import {inject, PLATFORM_ID} from '@angular/core';
import {AuthService} from './auth.service';

export abstract class BaseWsService {
  platformId = inject(PLATFORM_ID);
  authService = inject(AuthService);

  protected socket?: WebSocketSubject<WsMessage>;
  private reconnectTimer?: ReturnType<typeof setTimeout>;
  private heartbeatTimer?: ReturnType<typeof setTimeout>;
  private currentTargetId?: string;
  private manuallyClosed = false;
  private reconnectAttempts = 0;

  protected readonly maxReconnectAttempts = 5;
  protected readonly heartbeatIntervalMs = 25000;

  public readonly onError$ = new Subject<void>();

  public async connect(targetId: string): Promise<void> {
    if (!isPlatformBrowser(this.platformId)) return
    await this.authService.waitUntilReady();
    this.currentTargetId = targetId;
    this.manuallyClosed = false;
    this.clearReconnectTimer();
    this.openSocket(targetId);
  }

  public disconnect(): void {
    this.manuallyClosed = true;
    this.stopHeartbeat();
    this.clearReconnectTimer();
    this.socket?.complete();
    this.socket = undefined;
  }

  protected send(message: WsMessage): void {
    this.socket?.next(message);
    this.startHeartbeat();
  }

  protected abstract buildUrl(targetId: string): string;

  protected abstract requestInitialState(): void;

  protected abstract handleApplicationMessage(msg: WsMessage): void;

  protected getSocketLabel(): string {
    return this.constructor.name;
  }

  protected shouldReconnect(closeEvent: CloseEvent): boolean {
    return closeEvent.code !== 1008 && closeEvent.code !== 1007;
  }

  private openSocket(targetId: string): void {
    this.socket = webSocket<WsMessage>({
      url: this.buildUrl(targetId),
      openObserver: {
        next: () => {
          this.reconnectAttempts = 0;
          this.startHeartbeat();
          this.requestInitialState();
        }
      },
      closeObserver: {
        next: (closeEvent: CloseEvent) => {
          this.stopHeartbeat();
          console.warn(`${this.getSocketLabel()} closed`, {
            code: closeEvent.code,
            reason: closeEvent.reason,
            wasClean: closeEvent.wasClean
          });

          if (this.manuallyClosed || closeEvent.code === 1000) {
            return;
          }

          if (!this.shouldReconnect(closeEvent)) {
            this.onError$.next();
            return;
          }

          if (this.reconnectAttempts >= this.maxReconnectAttempts) {
            this.onError$.next();
            return;
          }

          this.scheduleReconnect();
        }
      }
    });

    this.socket.subscribe({
      next: (msg) => this.handleMessage(msg),
      error: (err) => console.error(`${this.getSocketLabel()} error`, err),
      complete: () => console.log(`${this.getSocketLabel()} complete`)
    });
  }

  private scheduleReconnect(): void {
    if (!this.currentTargetId || this.reconnectTimer) {
      return;
    }

    const delay = Math.min(1000 * 2 ** this.reconnectAttempts, 10000);
    this.reconnectAttempts += 1;

    this.reconnectTimer = setTimeout(() => {
      this.reconnectTimer = undefined;
      if (!this.manuallyClosed && this.currentTargetId) {
        this.openSocket(this.currentTargetId);
      }
    }, delay);
  }

  private startHeartbeat(): void {
    this.stopHeartbeat();
    this.heartbeatTimer = setTimeout(() => {
      this.socket?.next({type: 'PING'});
      this.startHeartbeat();
    }, this.heartbeatIntervalMs);
  }

  private stopHeartbeat(): void {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer);
      this.heartbeatTimer = undefined;
    }
  }

  private clearReconnectTimer(): void {
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer);
      this.reconnectTimer = undefined;
    }
  }

  private handleMessage(msg: WsMessage): void {
    this.startHeartbeat();

    if (msg.type === 'PONG') {
      return;
    }

    this.handleApplicationMessage(msg);
  }
}
