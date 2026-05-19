import {Component} from '@angular/core';
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'mws-cat-reactions',
  imports: [TranslocoPipe],
  templateUrl: './cat-reactions.component.html',
  standalone: true,
  styleUrl: './cat-reactions.component.scss'
})
export class CatReactionsComponent {

}
