import {Component, ElementRef, HostListener, inject, signal} from '@angular/core';
import {LucideAngularModule, Moon, PawPrint, Sun, Wrench, X} from 'lucide-angular';
import {OptionsService} from '../../../core/services/options.service';
import {CdkDrag, CdkDragEnd, CdkDragStart} from '@angular/cdk/drag-drop';

@Component({
  selector: 'mws-options',
  standalone: true,
  templateUrl: './options.component.html',
  imports: [
    LucideAngularModule,
    CdkDrag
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

  toggleLanguage() {
    // if (!this.isDragging()) {
    //   this.optionsService.toggleLanguage();
    // }
  }

  openOptions() {
    if (!this.isDragging()) {
      this.isOpen.update(v => !v);
    }
  }

  protected readonly moonIcon = Moon
  protected readonly sunIcon = Sun;
  protected readonly xIcon = X;
  protected readonly wrenchIcon = Wrench;
  protected readonly pawsIcon = PawPrint;

  @HostListener('document:click', ['$event'])
  protected onDocumentClick(event: Event) {
    const mouseEvent = event as MouseEvent;

    if (this.isOpen() && !this.elementRef.nativeElement.contains(mouseEvent.target)) {
      this.isOpen.set(false);
    }
  }

}
