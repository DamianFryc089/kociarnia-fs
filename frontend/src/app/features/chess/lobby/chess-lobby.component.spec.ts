import {ComponentFixture, TestBed} from '@angular/core/testing';

import {ChessLobbyComponent} from './chess-lobby.component';

describe('LobbyComponent', () => {
  let component: ChessLobbyComponent;
  let fixture: ComponentFixture<ChessLobbyComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ChessLobbyComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ChessLobbyComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
