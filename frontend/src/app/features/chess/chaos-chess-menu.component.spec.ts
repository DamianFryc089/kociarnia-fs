import {ComponentFixture, TestBed} from '@angular/core/testing';

import {ChaosChessMenuComponent} from './chaos-chess-menu.component';

describe('ChessComponent', () => {
  let component: ChaosChessMenuComponent;
  let fixture: ComponentFixture<ChaosChessMenuComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ChaosChessMenuComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ChaosChessMenuComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
