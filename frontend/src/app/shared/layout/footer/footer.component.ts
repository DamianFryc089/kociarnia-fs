import {Component} from '@angular/core';
import {Heart, LucideAngularModule} from "lucide-angular";
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'app-footer',
    imports: [
        LucideAngularModule,
        TranslocoPipe
    ],
  templateUrl: './footer.component.html',
  standalone: true
})
export class FooterComponent {

  protected readonly HeartIcon = Heart;
}
