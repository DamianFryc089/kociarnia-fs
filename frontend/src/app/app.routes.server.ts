import {RenderMode, ServerRoute} from '@angular/ssr';

export const serverRoutes: ServerRoute[] = [
  {
    path: 'chaos-chess/lobby/:id',
    renderMode: RenderMode.Server
  },
  {
    path: 'chaos-chess/game/:id',
    renderMode: RenderMode.Server
  },
  {
    path: '**',
    renderMode: RenderMode.Prerender
  }
];
