import {Component} from '@angular/core';
import {RouterOutlet} from '@angular/router';
import {OptionsComponent} from './shared/layout/options/options.component';
import {CatTrailsComponent} from './shared/layout/cat-trails/cat-trails.component';

@Component({
  selector: 'mws-root',
  imports: [RouterOutlet, OptionsComponent, CatTrailsComponent],
  templateUrl: './mws-root.component.html',
  standalone: true,
  styleUrl: './root.component.scss'
})
export class RootComponent {
}
