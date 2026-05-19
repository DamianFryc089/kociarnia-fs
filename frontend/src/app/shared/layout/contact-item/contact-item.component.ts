import {Component, input} from '@angular/core';
import {LucideAngularModule, LucideIconData} from 'lucide-angular';
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'mws-contact-item',
  imports: [
    LucideAngularModule,
    TranslocoPipe
  ],
  templateUrl: './contact-item.component.html',
  styleUrl: './contact-item.component.scss',
})
export class ContactItemComponent {
  link = input.required<string>();
  icon = input.required<LucideIconData>();
  translationKey = input.required<string>();
}
