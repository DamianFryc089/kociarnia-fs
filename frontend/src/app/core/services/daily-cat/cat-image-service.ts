import {inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiConfigService} from '../api-config.service';
import {Observable} from 'rxjs';
import {CatImageInfo} from '../../models/daily-cat/cat-image.models';

@Injectable({
  providedIn: 'root'
})
export class CatImageService {
  private readonly http = inject(HttpClient);

  private readonly apiConf = inject(ApiConfigService);
  private readonly API_URL = this.apiConf.baseUrl + '/daily-cat/images';

  // ----- Admin endpoints -----

  getAllCatImagesInfo(): Observable<CatImageInfo[]> {
    return this.http.get<CatImageInfo[]>(this.API_URL);
  }

  getCatImageInfo(id: string): Observable<CatImageInfo> {
    return this.http.get<CatImageInfo>(`${this.API_URL}/${id}/info`);
  }

  getCatImagesToApproveInfo(): Observable<CatImageInfo[]> {
    return this.http.get<CatImageInfo[]>(`${this.API_URL}/to-approve`);
  }

  approveCatImage(id: string): Observable<CatImageInfo> {
    return this.http.post<CatImageInfo>(`${this.API_URL}/to-approve/${id}/approve`, null);
  }

  rejectCatImage(id: string): Observable<CatImageInfo> {
    return this.http.post<CatImageInfo>(`${this.API_URL}/to-approve/${id}/reject`, null);
  }

  deleteCatImage(id: string): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/${id}`);
  }
}
