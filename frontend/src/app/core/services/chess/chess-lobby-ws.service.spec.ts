import {TestBed} from '@angular/core/testing';

import {ChessLobbyWsService} from './chess-lobby-ws.service';

describe('ChessLobbyWSService', () => {
  let service: ChessLobbyWsService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ChessLobbyWsService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
