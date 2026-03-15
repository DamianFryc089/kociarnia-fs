import {ComponentFixture, TestBed} from '@angular/core/testing';

import {CatTrailsComponent} from './cat-trails.component';

describe('CatTrailsComponent', () => {
  let component: CatTrailsComponent;
  let fixture: ComponentFixture<CatTrailsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CatTrailsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CatTrailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
