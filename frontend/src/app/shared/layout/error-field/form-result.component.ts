import {Component, HostBinding, input} from '@angular/core';
import {ErrorResponse} from '../../../core/models/error.models';
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'mws-form-result',
  imports: [TranslocoPipe],
  templateUrl: './form-result.component.html',
  styleUrl: './form-result.component.scss'
})
export class FormResultComponent {
  error = input<ErrorResponse | undefined>()
  success = input<string | undefined>()
  protected get errorDetails(): string | String[] {
    const details = this.error()?.details;

    if (typeof details !== 'string') {
      return [];
    }

    const trimmedDetails = details.trim();

    if (!trimmedDetails.startsWith('[') || !trimmedDetails.endsWith(']')) {
      return details;
    }

    try {
      const parsedDetails = JSON.parse(trimmedDetails);
      return Array.isArray(parsedDetails) ? parsedDetails : details;
    } catch {
      const content = trimmedDetails.slice(1, -1).trim();
      return content ? content.split(',').map(detail => detail.trim()) : [];
    }
  }

  @HostBinding('style.display') get hostDisplay() {
    return (this.error() || this.success()) ? 'block' : 'none';
  }

  @HostBinding('class.success') get isSuccess() {
    return !!this.success() && !this.error();
  }

  protected readonly Array = Array;
}
