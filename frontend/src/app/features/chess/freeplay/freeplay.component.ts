import {Component} from '@angular/core';
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'mws-freeplay',
  imports: [TranslocoPipe],
  templateUrl: './freeplay.component.html',
  standalone: true,
  styleUrl: './freeplay.component.scss'
})
export class FreeplayComponent {

}
