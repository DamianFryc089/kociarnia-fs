import {Component} from '@angular/core';
import {RouterLink} from '@angular/router';
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'mws-error',
  imports: [
    RouterLink,
    TranslocoPipe
  ],
  templateUrl: './error.component.html',
  standalone: true,
  styleUrl: './error.component.scss'
})
export class ErrorComponent {

}
