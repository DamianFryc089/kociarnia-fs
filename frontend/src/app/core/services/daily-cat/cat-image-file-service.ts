import {inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiConfigService} from '../api-config.service';
import {map, Observable, of} from 'rxjs';
import {CatImageInfo} from '../../models/daily-cat/cat-image.models';
import {environment} from '../../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CatImageFileService {
  private readonly http = inject(HttpClient);

  private readonly apiConf = inject(ApiConfigService);
  private readonly API_URL = this.apiConf.baseUrl + '/daily-cat/images';
  private readonly CAT_IMAGE_STORAGE_URL = environment.catImageStorageUrl;

  // ----- Public endpoints -----

  /**
   * Fetches the cat image as a Blob and converts it to an object URL for display.
   * @param id
   */
  getCatImage(id: string): Observable<string> {
    return of(`${this.CAT_IMAGE_STORAGE_URL}/${id}`);
  }

  /**
   * Fetches the cat image thumbnail as a Blob and converts it to an object URL for display.
   * @param id
   */
  getCatImageThumbnail(id: string): Observable<string> {
    return of(`${this.CAT_IMAGE_STORAGE_URL}/${id}_thumb`);
  }

  // ----- Authenticated endpoints -----

  /**
   * Uploads a cat image file to the server to approve.
   * @param catImage The image file to upload.
   * @returns An Observable of the uploaded CatImageInfo, which include an ID and status.
   */
  uploadCatImage(catImage: File): Observable<CatImageInfo> {
    const formData = new FormData();
    formData.append('cat-image', catImage);
    return this.http.post<CatImageInfo>(`${this.API_URL}/files`, formData);
  }

  // ----- Admin endpoints -----

  /**
   * Fetches the cat image as a Blob and converts it to an object URL for display.
   * @param id The ID of the cat image to fetch for approval.
   * @returns An Observable of the object URL for the cat image to approve.
   */
  getCatImageToApprove(id: string): Observable<string> {
    return this.http.get(`${this.API_URL}/files/to-approve/${id}`, {responseType: 'blob'})
      .pipe(
        map(blob => URL.createObjectURL(blob))
      );
  }

}
