import {Component, input} from '@angular/core';
import {NgOptimizedImage} from '@angular/common';

@Component({
  selector: 'mws-image-switch',
  standalone: true,
  imports: [NgOptimizedImage],
  template: `
    @if (isBlobUrl(src())) {
      <img src="{{ src() }}" alt="{{ alt() }}"  class="{{ imgClass() }}"/>
    } @else {
      @if (useFill()) {
        <img ngSrc="{{ src() }}" alt="{{ alt() }}" class="{{ imgClass() }}" fill/>
      } @else {
        <img src="{{ src() }}" alt="{{ alt() }}" class="{{ imgClass() }}"/>
      }
    }
  `,
  styles: `
    img {
      object-fit: contain;
      position: relative !important;
    }
  `
})
export class ImageSwitchComponent {
  src = input.required<string>();
  alt = input<string>('');
  imgClass = input<string>('');
  useFill = input<boolean>(true);

  isBlobUrl(url?: string): boolean {
    return !!url && url.startsWith('blob:');
  }
}

