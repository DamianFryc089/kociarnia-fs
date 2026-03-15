import {TestBed} from '@angular/core/testing';

import {EnvDataService} from './env-data.service';

describe('EnvDataService', () => {
  let service: EnvDataService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(EnvDataService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
