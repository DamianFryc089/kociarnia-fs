import {Component, inject, signal} from '@angular/core';
import {CatImageFileService} from '../../../core/services/daily-cat/cat-image-file-service';
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'mws-upload-cat',
  imports: [
    TranslocoPipe
  ],
  templateUrl: './upload-cat.component.html',
  styleUrl: './upload-cat.component.scss',
})
export class UploadCatComponent {
  catImageFileService = inject(CatImageFileService);
  selectedImage = signal<File | null>(null);

  protected onFileSelected($event: Event) {
    const input = $event.target as HTMLInputElement;
    if (input.files?.[0]) {
      this.selectedImage.set(input.files[0]);
    }

  }

  protected submitImage() {
    const image = this.selectedImage();
    if (image) {
      this.catImageFileService.uploadCatImage(image).subscribe({
        next: (response) => {
          alert("Image uploaded successfully!" + JSON.stringify(response));
          this.selectedImage.set(null);
        },
        error: (error) => {
          alert("Failed to upload image: " + error.message);
          this.selectedImage.set(null);
        }
      });
    }
  }
}
