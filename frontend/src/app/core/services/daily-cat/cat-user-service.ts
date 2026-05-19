import {inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiConfigService} from '../api-config.service';
import {Observable} from 'rxjs';
import {CatUserInfo} from '../../models/daily-cat/cat-image.models';

@Injectable({
  providedIn: 'root'
})
export class CatUSerService {
  private readonly http = inject(HttpClient);

  private readonly apiConf = inject(ApiConfigService);
  private readonly API_URL = this.apiConf.baseUrl + '/daily-cat/users';

  getUserName(): Observable<CatUserInfo> {
    return this.http.get<CatUserInfo>(`${this.API_URL}/me`);
  }

}
