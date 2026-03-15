import {TestBed} from '@angular/core/testing';

import {ChessGameWsService} from './chess-game-ws.service';

describe('ChessGameWsService', () => {
  let service: ChessGameWsService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ChessGameWsService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
