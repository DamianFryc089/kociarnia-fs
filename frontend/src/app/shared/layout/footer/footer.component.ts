import {Component} from '@angular/core';
import {Heart, LucideAngularModule} from "lucide-angular";

@Component({
  selector: 'app-footer',
    imports: [
        LucideAngularModule
    ],
  templateUrl: './footer.component.html',
  standalone: true,
  styleUrl: './footer.component.scss'
})
export class FooterComponent {

  protected readonly HeartIcon = Heart;
}
