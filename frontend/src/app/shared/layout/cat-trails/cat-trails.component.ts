import {AfterViewInit, Component, inject, PLATFORM_ID, signal} from '@angular/core';
import {CommonModule, isPlatformBrowser} from '@angular/common';
import {fromEvent, throttleTime} from 'rxjs';
import {Paw} from './Paw';
import {LucideAngularModule, PawPrint} from 'lucide-angular';
import {OptionsService} from '../../../core/services/options.service';

@Component({
  selector: 'mws-cat-trails',
  standalone: true,
  imports: [CommonModule, LucideAngularModule],
  templateUrl: './cat-trails.component.html',
  styleUrls: ['./cat-trails.component.scss']
})
export class CatTrailsComponent implements AfterViewInit {
  private readonly optionsService = inject(OptionsService)
  private readonly platformId = inject(PLATFORM_ID);
  paws = signal<Paw[]>([]);
  private lastX = 0;
  private lastY = 0;
  private side = -1;

  ngAfterViewInit() {
    if (isPlatformBrowser(this.platformId)) {
      fromEvent<MouseEvent>(globalThis, 'mousemove')
        .pipe(throttleTime(50))
        .subscribe(event => this.addPaw(event.clientX, event.clientY));
    }
  }

  addPaw(x: number, y: number) {
    if (!this.optionsService.isPawsMode()) return;

    const distX = x - this.lastX;
    const distY = y - this.lastY;
    const distance = Math.sqrt(distX * distX + distY * distY);

    if (distance < 50) {
      return;
    }

    const id = Date.now();

    const angle = Math.atan2(y - this.lastY, x - this.lastX) * (180 / Math.PI) + 90;
    let offx = this.side * 10 * Math.cos(angle * (Math.PI / 180)) + x;
    let offy = this.side * 10 * Math.sin(angle * (Math.PI / 180)) + y;

    const newPaw: Paw = {x: offx, y: offy, id, angle};

    this.paws.update(current => [...current, newPaw]);

    setTimeout(() => {
      this.paws.update(current => current.filter(p => p.id !== id));
    }, 1000);

    this.lastX = x;
    this.lastY = y;
    this.side *= -1;
  }

  protected readonly pawIcon = PawPrint;
}
