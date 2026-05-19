import {inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiConfigService} from '../api-config.service';
import {FeatureCatImageInfo, FeaturedCatLikeReport} from '../../models/daily-cat/cat-image.models';
import {map, Observable} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class FeaturedCatImageService {
  private readonly http = inject(HttpClient);

  private readonly apiConf = inject(ApiConfigService);
  private readonly API_URL = this.apiConf.baseUrl + '/daily-cat/featured';


  getFeaturedCatImage(): Observable<FeatureCatImageInfo> {
    return this.getFeaturedCatImages(1).pipe(
      map(catInfos => catInfos[0])
    );
  }

  getFeaturedCatImages(amount: number): Observable<FeatureCatImageInfo[]> {
    return this.http.get<FeatureCatImageInfo[]>(this.API_URL, {params: {amount: amount.toString()}});
  }

  getFavoriteFeaturedCatImages(): Observable<FeatureCatImageInfo[]> {
    return this.http.get<FeatureCatImageInfo[]>(`${this.API_URL}/favorites`);
  }

  getFeaturedCatImageLikeReport(id: number): Observable<FeaturedCatLikeReport> {
    return this.http.get<FeaturedCatLikeReport>(`${this.API_URL}/${id}/likes-reports`);
  }

  reportFeaturedCatImage(id: number): Observable<FeatureCatImageInfo> {
    return this.http.post<FeatureCatImageInfo>(`${this.API_URL}/report/${id}`, {});
  }

  removeReportFeaturedCatImage(id: number): Observable<FeatureCatImageInfo> {
    return this.http.delete<FeatureCatImageInfo>(`${this.API_URL}/report/${id}`);
  }

  likeFeaturedCatImage(id: number): Observable<FeatureCatImageInfo> {
    return this.http.post<FeatureCatImageInfo>(`${this.API_URL}/like/${id}`, {});
  }

  dislikeFeaturedCatImage(id: number): Observable<FeatureCatImageInfo> {
    return this.http.delete<FeatureCatImageInfo>(`${this.API_URL}/like/${id}`);
  }
}
