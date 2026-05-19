import {Routes} from '@angular/router';
import {LoginComponent} from './features/login/login.component';
import {HomeComponent} from './features/home/home.component';
import {ChaosChessMenuComponent} from './features/chess/chaos-chess-menu.component';
import {MainLayoutComponent} from './shared/layout/main-layout/main-layout.component';
import {CatReactionsComponent} from './features/cat-reactions/cat-reactions.component';
import {DailyCatComponent} from './features/daily-cat/daily-cat.component';
import {TodaysCatComponent} from './features/daily-cat/todays-cat/todays-cat.component';
import {ErrorComponent} from './features/error/error.component';
import {ChessLobbyComponent} from './features/chess/lobby/chess-lobby.component';
import {ChessGameComponent} from './features/chess/game/chess-game.component';
import {FreeplayComponent} from './features/chess/freeplay/freeplay.component';
import {LoginCallbackComponent} from './features/login/login-callback/login-callback.component';
import {FavouriteCatsComponent} from './features/daily-cat/favourite-cats/favourite-cats.component';
import {UploadCatComponent} from './features/daily-cat/upload-cat/upload-cat.component';
import {AuthGuard} from './core/guards/auth.guard';
import {UnauthGuard} from './core/guards/unauth.guard';

export const routes: Routes = [
  // No Header
  {path: '', component: HomeComponent, pathMatch: 'full', title: 'Kociarnia - Home'},

  // With Header
  {
    path: '',
    component: MainLayoutComponent,
    data: {headerTitle: "Kociarnia.fun", title: 'Kociarnia'},
    children: [
      {path: 'login', component: LoginComponent, title: 'Kociarnia - Login', canActivate: [UnauthGuard]},
      {
        path: 'login/callback',
        component: LoginCallbackComponent,
        title: 'Kociarnia - Login',
        canActivate: [UnauthGuard]
      },

      {
        path: 'cat-reactions',
        component: CatReactionsComponent,
        title: 'Kociarnia - Cat Reactions',
        data: {headerTitle: "Cat.Reactions"},
      },

      {
        path: 'daily-cat',
        component: DailyCatComponent,
        data: {headerTitle: "Daily.Cat"},
        children: [
          {path: '', redirectTo: 'todays-cat', pathMatch: 'full'},
          {path: 'todays-cat', component: TodaysCatComponent, title: 'DailyCat - Today\'s Cat'},
          {path: 'favourites', component: FavouriteCatsComponent, title: 'DailyCat - Favourite Cats', canActivate: [AuthGuard]},
          {path: 'upload-cat', component: UploadCatComponent, title: 'DailyCat - Upload Cat', canActivate: [AuthGuard]},
        ]
      },

      {
        path: 'chaos-chess',
        data: {headerTitle: "Chaos.Chess"},
        children: [
          {path: '', component: ChaosChessMenuComponent, title: 'ChaosChess'},
          {path: 'lobby/:id', component: ChessLobbyComponent, title: 'ChaosChess - Lobby', canActivate: [AuthGuard]},
          {path: 'lobby', redirectTo: '', pathMatch: 'full'},
          {path: 'game/:id', component: ChessGameComponent, title: 'ChaosChess - Playing'},
          {path: 'game', redirectTo: '', pathMatch: 'full'},
          {path: 'freeplay', component: FreeplayComponent, title: 'ChaosChess - Freeplay', canActivate: [AuthGuard]},
        ]
      },
    ]
  },

  {path: "**", component: ErrorComponent, title: 'Kociarnia - Not Found'},
];
