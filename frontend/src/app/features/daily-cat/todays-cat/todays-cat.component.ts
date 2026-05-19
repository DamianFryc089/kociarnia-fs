import {Component, inject, OnInit, PLATFORM_ID, signal} from '@angular/core';
import {CatImageFileService} from '../../../core/services/daily-cat/cat-image-file-service';
import {FeaturedCatImageService} from '../../../core/services/daily-cat/featured-cat-image-service';
import {FeatureCatImageInfo, FeaturedCatLikeReport} from '../../../core/models/daily-cat/cat-image.models';
import {ImageSwitchComponent} from '../../../shared/layout/image-switch.component';
import {Eye, Flag, Heart, LucideAngularModule} from 'lucide-angular';
import {AuthService} from '../../../core/services/auth.service';
import {Observable} from 'rxjs';
import {isPlatformBrowser} from '@angular/common';
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'mws-todays-cat',
  imports: [
    ImageSwitchComponent,
    LucideAngularModule,
    TranslocoPipe
  ],
  templateUrl: './todays-cat.component.html',
  styleUrl: './todays-cat.component.scss',
})
export class TodaysCatComponent implements OnInit {

  protected readonly Flag = Flag;
  protected readonly Heart = Heart;
  protected readonly Eye = Eye;

  private readonly platformId = inject(PLATFORM_ID);
  authService = inject(AuthService);
  catImageFileService = inject(CatImageFileService);
  featuredCatImageService = inject(FeaturedCatImageService);

  featuredCat = signal<(FeatureCatImageInfo) | null>(null);
  likeReport = signal<FeaturedCatLikeReport | null>(null);
  imageUrl = signal<string | undefined>(undefined);
  isError = signal(false);

  ngOnInit() {
    if (!isPlatformBrowser(this.platformId)) return;
    this.featuredCatImageService.getFeaturedCatImage().subscribe({
      next: (catInfo) => {
        this.featuredCat.set(catInfo);
        this.loadImageLikeAndReport(catInfo.id);
        this.loadImage(catInfo.imageId);
      },
      error: (error) => {
        console.error(error);
        this.isError.set(true);
        this.loadPlaceholderCat()
      }
    });
  }

  private loadImageLikeAndReport(catId: number) {
    if(!this.authService.isAuthenticated()) {
      this.likeReport.set({isLiked: false, isReported: false});
      return;
    }

    this.featuredCatImageService.getFeaturedCatImageLikeReport(catId).subscribe({
      next: (likeReport) => this.likeReport.set(likeReport),
      error: (error) => {
        console.error("Failed to load like/report status for today's cat: " + error.message);
        this.likeReport.set({isLiked: false, isReported: false});
      }
    });
  }

  private loadImage(imageId: string) {
    this.catImageFileService.getCatImage(imageId)
      .subscribe(
        {
          next: (url) => this.imageUrl.set(url),
          error: (error) => {
            console.error("Failed to load today's cat image: " + error.message);
          }
        }
      );
  }

  protected toggleFeaturedCatStatus(action: 'like' | 'report') {
    {
      const currentCat = this.featuredCat();
      const likeReport = this.likeReport();
      if (!this.authService.isAuthenticated() || !currentCat || this.isError() || !likeReport)
        return

      let obs: Observable<any> | null = null
      let service = this.featuredCatImageService;


      if (action === 'like') {
        obs = likeReport.isLiked
          ? service.dislikeFeaturedCatImage(currentCat.id)
          : service.likeFeaturedCatImage(currentCat.id);
        likeReport.isLiked = !likeReport.isLiked;
      } else if (action === 'report') {
        obs = likeReport.isReported
          ? service.removeReportFeaturedCatImage(currentCat.id)
          : service.reportFeaturedCatImage(currentCat.id);
        likeReport.isReported = !likeReport.isReported;
      }

      obs?.subscribe({
        next: (updatedCat) => {
          this.likeReport.set(likeReport);
          this.featuredCat.set(updatedCat);
        },
        error: (error) => {
          console.error(`Failed to ${action} the featured cat image: ` + error.message);
        }
      });
    }
  }

  protected loadPlaceholderCat() {
    this.featuredCat.set({
      id: 0,
      imageId: '',
      likeCount: 99999999,
      drawDate: "---",
      viewCount: 99999999
    });
    this.likeReport.set({isLiked: true, isReported: true});
    this.imageUrl.set('/images/daily-cat/placeholder_cat.jpg');
  }
}
