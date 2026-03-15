import {ComponentFixture, TestBed} from '@angular/core/testing';

import {CatReactionsComponent} from './cat-reactions.component';

describe('CatReactionsComponent', () => {
  let component: CatReactionsComponent;
  let fixture: ComponentFixture<CatReactionsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CatReactionsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CatReactionsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
