import {TestBed} from '@angular/core/testing';

import {ChessLobbyService} from './chess-lobby.service';

describe('ChessLobbyService', () => {
  let service: ChessLobbyService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ChessLobbyService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
