import {Component, inject, OnInit, signal} from '@angular/core';
import {FeatureCatImageInfo} from '../../../core/models/daily-cat/cat-image.models';
import {FeaturedCatImageService} from '../../../core/services/daily-cat/featured-cat-image-service';
import {ImageSwitchComponent} from '../../../shared/layout/image-switch.component';
import {lastValueFrom} from 'rxjs';
import {CatImageFileService} from '../../../core/services/daily-cat/cat-image-file-service';
import {TranslocoPipe} from '@jsverse/transloco';


@Component({
  selector: 'mws-favourite-cats',
  imports: [
    ImageSwitchComponent,
    TranslocoPipe
  ],
  templateUrl: './favourite-cats.component.html',
  styleUrl: './favourite-cats.component.scss',
})
export class FavouriteCatsComponent implements OnInit {

  catImageFileService = inject(CatImageFileService);
  featuredCatImageService = inject(FeaturedCatImageService);

  favouriteCatsFull = signal<(FeatureCatImageInfo & { thumbnailUrl: string, imageUrl: string | null })[]>([]);
  fullscreenCat = signal<(FeatureCatImageInfo & { thumbnailUrl: string, imageUrl: string | null }) | null>(null);

  ngOnInit(): void {
    this.featuredCatImageService.getFavoriteFeaturedCatImages().subscribe({
      next: (cats: FeatureCatImageInfo[]) => {
        cats.forEach(async (cat: FeatureCatImageInfo) => await this.loadImage(cat));
      },
      error: (error : any) => {
        console.error("Failed to load favourite cats: " + error.message);
      }
    });
  }

  private async loadImage(catInfo: FeatureCatImageInfo) {
    const url = await lastValueFrom(this.catImageFileService.getCatImageThumbnail(catInfo.imageId));
    this.favouriteCatsFull.update((cats) => [...cats, {...catInfo, thumbnailUrl: url, imageUrl: null}]);
  }

  protected makeFullscreen(cat: (FeatureCatImageInfo & { thumbnailUrl: string, imageUrl: string | null }) | null) {
    // Close fullscreen if the same cat is clicked again
    if (!cat) {
      this.fullscreenCat.set(null);
      return;
    }

    // If the image URL is already loaded, just set it to fullscreen
    if (cat.imageUrl) {
      this.fullscreenCat.set(cat);
      return;
    }

    // Otherwise, load the full image and then set it to fullscreen
    this.catImageFileService.getCatImage(cat.imageId).subscribe({
      next: (url) => {
        cat.imageUrl = url;
        this.favouriteCatsFull.update((cats) => cats.map(c => c.id === cat.id ? cat : c));
        this.fullscreenCat.set(cat);
      },
      error: (error) => {
        console.error("Failed to load cat image: " + error.message);
      }
    });
  }
}
