import {ComponentFixture, TestBed} from '@angular/core/testing';

import {DailyCatComponent} from './daily-cat.component';

describe('DailyCatComponent', () => {
  let component: DailyCatComponent;
  let fixture: ComponentFixture<DailyCatComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DailyCatComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DailyCatComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
