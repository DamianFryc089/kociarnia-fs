import {ComponentFixture, TestBed} from '@angular/core/testing';

import {ChessPlayerNameComponent} from './chess-player-name.component';

describe('PlayerNameComponent', () => {
  let component: ChessPlayerNameComponent;
  let fixture: ComponentFixture<ChessPlayerNameComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ChessPlayerNameComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ChessPlayerNameComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
