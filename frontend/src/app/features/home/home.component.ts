import {Component, computed, inject} from '@angular/core';
import {RouterLink} from '@angular/router';
import {AuthService} from '../../core/services/auth.service';
import {FeatureCardComponent} from './components/feature-card/feature-card.component';
import {Cat, Github, LogIn, LogOut, LucideAngularModule, Mail, PawPrint, Swords} from 'lucide-angular';
import {ShoutDirective} from '../../shared/directives/shout.directive';
import {TranslocoPipe} from '@jsverse/transloco';
import {ContactItemComponent} from '../../shared/layout/contact-item/contact-item.component';

@Component({
  selector: 'mws-home',
  standalone: true,
  imports: [RouterLink, FeatureCardComponent, LucideAngularModule, ShoutDirective, TranslocoPipe, ContactItemComponent],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss'
})
export class HomeComponent {
  private readonly authService = inject(AuthService);

  username = computed(() => this.authService.currentUser()?.username);
  isAuthenticated = computed(() => this.authService.isAuthenticated());

  logout() {
    this.authService.logout();
  }

  readonly LogInIcon = LogIn;
  readonly LogOutIcon = LogOut;
  readonly CatIcon = Cat;
  readonly SwordsIcon = Swords;
  readonly PawPrintIcon = PawPrint;
  readonly mailIcon = Mail;
  readonly githubIcon = Github

  readonly chessWords: string[] = ["Check!", "Checkmate!", "En Passant!", "Castling!", "Promotion!", "Stalemate!", "Fork!", "Pin!", "Discovered Attack!"];
  readonly dailyCatWords: string[] = ["Meow!", "Purr!", "ᓚ₍⑅^..^₎♡", "≽^•⩊•^≼", ":333!", "Nya!", "Miaow!", ":3"];
  readonly catReactionsWords: string[] = ["Aww!", "So cute!", "Adorable!", "Fluffy!", "Cuddle time!", ";-;!", "!", "/ᐠ˵- ⩊ -˵マ"];
  readonly spawnChance = 0.15;

}
