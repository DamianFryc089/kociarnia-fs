import {Routes} from '@angular/router';
import {LoginComponent} from './features/login/login.component';
import {HomeComponent} from './features/home/home.component';
import {ChaosChessMenuComponent} from './features/chess/chaos-chess-menu.component';
import {MainLayoutComponent} from './shared/layout/main-layout/main-layout.component';
import {CatReactionsComponent} from './features/cat-reactions/cat-reactions.component';
import {DailyCatComponent} from './features/daily-cat/daily-cat.component';
import {ErrorComponent} from './features/error/error.component';
import {ChessLobbyComponent} from './features/chess/lobby/chess-lobby.component';
import {ChessGameComponent} from './features/chess/game/chess-game.component';
import {FreeplayComponent} from './features/chess/freeplay/freeplay.component';
import {LoginCallbackComponent} from './features/login/login-callback/login-callback.component';

export const routes: Routes = [
  // No Header
  {path: '', component: HomeComponent, pathMatch: 'full', title: 'Kociarnia - Home'},

  // With Header
  {
    path: '',
    component: MainLayoutComponent,
    data: {headerTitle: "Kociarnia", title: 'Kociarnia'},
    children: [
      {path: 'login', component: LoginComponent, title: 'Kociarnia - Login'},
      {path: 'login/callback', component: LoginCallbackComponent, title: 'Kociarnia - Login'},

      {
        path: 'cat-reactions',
        component: CatReactionsComponent,
        title: 'Kociarnia - Cat Reactions',
        data: {headerTitle: "CatReactions"},
      },

      {
        path: 'daily-cat',
        component: DailyCatComponent,
        title: 'Kociarnia - Daily Cat',
        data: {headerTitle: "DailyCat"},
      },

      {
        path: 'chaos-chess',
        data: {headerTitle: "ChaosChess"},
        children: [
          {path: '', component: ChaosChessMenuComponent, title: 'ChaosChess'},
          {path: 'lobby/:id', component: ChessLobbyComponent, title: 'ChaosChess - Lobby'},
          {path: 'lobby', redirectTo: '', pathMatch: 'full'},
          {path: 'game/:id', component: ChessGameComponent, title: 'ChaosChess - Playing'},
          {path: 'game', redirectTo: '', pathMatch: 'full'},
          {path: 'freeplay', component: FreeplayComponent, title: 'ChaosChess - Freeplay'},
        ]
      },
    ]
  },

  {path: "**", component: ErrorComponent, title: 'Kociarnia - Not Found'},
];
