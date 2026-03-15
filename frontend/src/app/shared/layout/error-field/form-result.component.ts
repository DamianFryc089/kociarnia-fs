import {Component, HostBinding, input} from '@angular/core';
import {ErrorResponse} from '../../../core/models/error.models';

@Component({
  selector: 'mws-form-result',
  imports: [],
  templateUrl: './form-result.component.html',
  styleUrl: './form-result.component.scss'
})
export class FormResultComponent {
  error = input<ErrorResponse | undefined>()
  success = input<string | undefined>()
  protected readonly Array = Array;

  @HostBinding('style.display') get hostDisplay() {
    return (this.error() || this.success()) ? 'block' : 'none';
  }

  @HostBinding('class.success') get isSuccess() {
    return !!this.success() && !this.error();
  }
}
