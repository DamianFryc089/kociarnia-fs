import {Component, inject} from '@angular/core';
import {Router, RouterLink} from '@angular/router';
import {AuthService} from '../../../core/services/auth.service';
import {HeaderService} from '../../../core/services/header.service';
import {LogIn, LogOut, LucideAngularModule, MoveLeft} from 'lucide-angular';

@Component({
  selector: 'app-header',
  imports: [
    RouterLink,
    LucideAngularModule
  ],
  templateUrl: './header.component.html',
  standalone: true,
  styleUrl: './header.component.scss'
})
export class HeaderComponent {
  protected readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  headerService = inject(HeaderService);

  get currentUrl() {
    return this.router.url.split('?')[0];
  }

  routeBack() {
    const params = this.router.parseUrl(this.router.url).queryParams;
    const returnUrl = params['returnUrl'];

    if (returnUrl) {
      this.router.navigateByUrl(returnUrl).then(r => r);
      return;
    }

    const currentUrlSegments = this.router.url.split('?')[0].split('/');

    if (currentUrlSegments.length > 2) {
      currentUrlSegments.pop();
      const parentUrl = currentUrlSegments.join('/');
      this.router.navigateByUrl(parentUrl).then(r => r);
    } else {
      this.router.navigateByUrl('/').then(r => r);
    }
  }

  protected readonly backArrow = MoveLeft;
  protected readonly LogOutIcon = LogOut;
  protected readonly LogInIcon = LogIn;
}
