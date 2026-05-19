import {Component, inject, OnInit} from '@angular/core';
import {RouterOutlet} from '@angular/router';
import {OptionsComponent} from './shared/layout/options/options.component';
import {CatTrailsComponent} from './shared/layout/cat-trails/cat-trails.component';
import {AuthService} from './core/services/auth.service';

@Component({
  selector: 'mws-root',
  imports: [RouterOutlet, OptionsComponent, CatTrailsComponent],
  templateUrl: './mws-root.component.html',
  standalone: true,
  styleUrl: './root.component.scss'
})
export class RootComponent implements OnInit {
  private readonly auth = inject(AuthService);

  ngOnInit(): void {
    this.auth.initialize().then();
  }
}
