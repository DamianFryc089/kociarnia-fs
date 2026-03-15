import {Component} from '@angular/core';
import {RouterLink} from '@angular/router';

@Component({
  selector: 'mws-error',
  imports: [
    RouterLink
  ],
  templateUrl: './error.component.html',
  standalone: true,
  styleUrl: './error.component.scss'
})
export class ErrorComponent {

}
