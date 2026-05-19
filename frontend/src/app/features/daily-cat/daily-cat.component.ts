import {Component, inject, OnDestroy, OnInit, PLATFORM_ID, signal} from '@angular/core';
import {RouterLink, RouterLinkActive, RouterOutlet} from '@angular/router';
import {CatImageFileService} from '../../core/services/daily-cat/cat-image-file-service';
import {FeaturedCatImageService} from '../../core/services/daily-cat/featured-cat-image-service';
import {FeatureCatImageInfo} from '../../core/models/daily-cat/cat-image.models';
import {ImageSwitchComponent} from '../../shared/layout/image-switch.component';
import {AuthService} from '../../core/services/auth.service';
import {lastValueFrom, map, Observable, shareReplay, Subject, takeUntil} from 'rxjs';
import {BreakpointObserver} from '@angular/cdk/layout';
import {Cat, Heart, LucideAngularModule, Menu, Upload} from 'lucide-angular';
import {isPlatformBrowser} from '@angular/common';
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'mws-daily-cat',
  imports: [RouterLink, ImageSwitchComponent, RouterOutlet, LucideAngularModule, RouterLinkActive, TranslocoPipe],
  templateUrl: './daily-cat.component.html',
  standalone: true,
  styleUrl: './daily-cat.component.scss'
})
export class DailyCatComponent implements OnInit, OnDestroy {
  platform = inject(PLATFORM_ID);
  authService = inject(AuthService);
  catImageFileService = inject(CatImageFileService);
  featuredCatImageService = inject(FeaturedCatImageService);

  isSmall$: Observable<boolean>;
  screenSmall = signal(false);
  showSidebar = signal(true);
  private destroy$ = new Subject<void>();


  sidebarCats = signal<FeatureCatImageInfo[]>([]);
  sidebarCatsUrls = signal<string[]>([]);

  protected readonly Cat = Cat;
  protected readonly Heart = Heart;
  protected readonly Upload = Upload;

  constructor(private bo: BreakpointObserver) {
    this.isSmall$ = this.bo.observe('(max-width: 767.98px)').pipe(
      map(s => s.matches),
      shareReplay({bufferSize: 1, refCount: true})
    );
  }

  async ngOnInit() {
    if (!isPlatformBrowser(this.platform)) return;
    await this.authService.waitUntilReady();

    // Subscribe to the observable to update the sidebar visibility
    this.isSmall$.pipe(takeUntil(this.destroy$)).subscribe(isSmall => {
      this.screenSmall.set(isSmall);
      this.showSidebar.set(!isSmall);
    });

    let getCatFunction: null | (() => Observable<FeatureCatImageInfo[]>);
    if (!this.authService.isAuthenticated())
      getCatFunction = () => this.featuredCatImageService.getFeaturedCatImages(3);
    else
      getCatFunction = () => this.featuredCatImageService.getFavoriteFeaturedCatImages();

    this.loadSidebarCats(getCatFunction);
  }

  toggleSidebar(): void {
    this.showSidebar.update((value) => !value);
  }

  private loadSidebarCats(fetchObservable: () => Observable<FeatureCatImageInfo[]>) {
    fetchObservable().subscribe({
      next: (catInfo) => {
        this.sidebarCats.set(catInfo);
        catInfo.map((cat) => cat.imageId)
          .slice(0, 3)
          .forEach(async (imageId) => await this.loadSidebarImage(imageId));
      },
      error: (error) => {
        console.error(error);
      }
    });
  }

  private async loadSidebarImage(imageId: string) {
    const url = await lastValueFrom(this.catImageFileService.getCatImage(imageId));
    this.sidebarCatsUrls.update((urls) => [...urls, url]);
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  protected readonly Menu = Menu;
}
