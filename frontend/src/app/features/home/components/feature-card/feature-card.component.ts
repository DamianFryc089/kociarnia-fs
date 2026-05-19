import {Component, computed, HostListener, input, signal} from '@angular/core';
import {RouterLink} from '@angular/router';
import {LucideAngularModule, LucideIconData} from 'lucide-angular';

@Component({
  selector: 'app-feature-card',
  standalone: true,
  imports: [RouterLink, LucideAngularModule],
  templateUrl: './feature-card.component.html',
  styleUrl: './feature-card.component.scss'
})
export class FeatureCardComponent {
  icon = input.required<LucideIconData>();
  parallaxIcon = input.required<string>();
  title = input.required<string>();
  link = input.required<string>();
  footerText = input<string>('View Module');

  scrollY = signal(0);
  scrollTransform = computed(() => {
    const shift = this.scrollY() * 0.15;
    return `translateY(${shift}px)`;
  });

  @HostListener('window:scroll', [])
  onWindowScroll() {
    this.scrollY.set(window.scrollY);
  }

}
