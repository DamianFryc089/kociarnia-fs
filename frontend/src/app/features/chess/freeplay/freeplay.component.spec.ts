import {ComponentFixture, TestBed} from '@angular/core/testing';

import {FreeplayComponent} from './freeplay.component';

describe('FreeplayComponent', () => {
  let component: FreeplayComponent;
  let fixture: ComponentFixture<FreeplayComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FreeplayComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(FreeplayComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
