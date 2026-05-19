import {afterNextRender, Component, inject, PLATFORM_ID, signal} from '@angular/core';
import {ActivatedRoute, NavigationEnd, Router, RouterLink} from '@angular/router';
import {AuthService} from '../../../core/services/auth.service';
import {Cat, LogIn, LogOut, LucideAngularModule} from 'lucide-angular';
import {TranslocoPipe} from '@jsverse/transloco';
import {filter, map} from 'rxjs';
import {isPlatformServer} from '@angular/common';

@Component({
  selector: 'app-header',
  imports: [
    RouterLink,
    LucideAngularModule,
    TranslocoPipe
  ],
  templateUrl: './header.component.html',
  standalone: true
})
export class HeaderComponent {
  private readonly platformId = inject(PLATFORM_ID);
  protected readonly authService = inject(AuthService);
  private readonly activatedRoute = inject(ActivatedRoute);
  private readonly router = inject(Router);

  randomColor = signal<string |null >(null);
  projectUrl = signal('/');
  titleLeft = signal('Kociarnia');
  titleRight = signal('fun');

  get currentUrl() {
    return this.router.url.split('?')[0];
  }

  protected readonly LogOutIcon = LogOut;
  protected readonly LogInIcon = LogIn;
  protected readonly Cat = Cat;


  constructor() {
    afterNextRender(() => {
      this.randomColor.set(this.randomCatColor());
    });

    this.router.events.pipe(
      filter(event => event instanceof NavigationEnd),
      map(() => {
        let r: ActivatedRoute = this.activatedRoute;
        let firstChildUrl = "";
        let lastRouteTitle: string = "";
        while (r.firstChild) {
          r = r.firstChild;
          if (firstChildUrl == "" && r.snapshot.url.length > 0) {
            firstChildUrl = r.snapshot.url[0].path;
          }
          lastRouteTitle = r.snapshot?.data["headerTitle"] || lastRouteTitle;
        }
        return {firstChildUrl, lastRouteTitle};
      }),
    ).subscribe(data => {
      const title: string = data.lastRouteTitle;
      if (!title) return;

      const header = title.split('.');
      this.projectUrl.set('/' + data.firstChildUrl);
      this.titleLeft.set(header[0] || '');
      this.titleRight.set(header[1] || '');
    });
  }

  private randomCatColor() {
    if (isPlatformServer(this.platformId)) return null;
    const colors = [
      "#d2b48c",
      "#a0522d",
      "#deb887",
      "#808080",
      "#2f4f4f",
      "#f5f5dc",
      "#c0c0c0"
    ];
    return colors[Math.floor(Math.random() * colors.length)];
  }
}
