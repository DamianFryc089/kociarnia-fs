import {Component, ElementRef, HostListener, inject, signal} from '@angular/core';
import {LucideAngularModule, Moon, PawPrint, Sun, Volume1, Volume2, VolumeX, Wrench, X} from 'lucide-angular';
import {OptionsService} from '../../../core/services/options.service';
import {CdkDrag, CdkDragEnd, CdkDragStart} from '@angular/cdk/drag-drop';
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'mws-options',
  standalone: true,
  templateUrl: './options.component.html',
  imports: [
    LucideAngularModule,
    CdkDrag,
    TranslocoPipe
  ],
  styleUrl: './options.component.scss'
})
export class OptionsComponent {
  public optionsService = inject(OptionsService);
  private readonly elementRef = inject(ElementRef);

  isDragging = signal<boolean>(false);
  isOpen = signal(false);

  onDragStarted(event: CdkDragStart) {
    this.isDragging.set(true);
    event.source.getRootElement().getBoundingClientRect();
  }

  onDragEnded(event: CdkDragEnd) {
    const rect = event.source.getRootElement().getBoundingClientRect();
    const windowWidth = window.innerWidth;

    const edge: 'left' | 'right' = (rect.left + rect.width / 2) < windowWidth / 2 ? 'left' : 'right';
    this.optionsService.updatePosition(rect.top, edge);

    setTimeout(() => {
      this.isDragging.set(false);
    }, 50);

    event.source.reset();
  }

  toggleTheme() {
    if (!this.isDragging()) {
      this.optionsService.toggleTheme();
    }
  }

  togglePaws() {
    if (!this.isDragging()) {
      this.optionsService.togglePaws();
    }
  }

  toggleSound() {
    if (!this.isDragging()) {
      this.optionsService.toggleSound();
    }
  }

  toggleLanguage() {
    if (!this.isDragging()) {
      this.optionsService.toggleLanguage();
    }
  }

  openOptions() {
    if (!this.isDragging()) {
      this.isOpen.update(v => !v);
    }
  }

  get soundIcon() {
    switch (this.optionsService.soundLevel()) {
      case 0:
        return this.volumeOffIcon;
      case 0.5:
        return this.volumeHalfIcon;
      default:
        return this.volumeIcon;
    }
  }

  protected readonly moonIcon = Moon
  protected readonly sunIcon = Sun;
  protected readonly xIcon = X;
  protected readonly wrenchIcon = Wrench;
  protected readonly pawsIcon = PawPrint;
  protected readonly volumeHalfIcon = Volume1;
  protected readonly volumeIcon = Volume2;
  protected readonly volumeOffIcon = VolumeX;

  @HostListener('document:click', ['$event'])
  protected onDocumentClick(event: Event) {
    const mouseEvent = event as MouseEvent;

    if (this.isOpen() && !this.elementRef.nativeElement.contains(mouseEvent.target)) {
      this.isOpen.set(false);
    }
  }

}
