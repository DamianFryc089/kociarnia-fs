import {Directive, ElementRef, HostListener, input, Renderer2} from '@angular/core';

@Directive({
  selector: '[mwsShout]',
  standalone: true
})
export class ShoutDirective {
  phrases = input.required<string[]>({alias: 'mwsShout'});
  cooldown = input<number>(1000);
  chance = input<number>(1);

  private lastShoutTime = 0;

  constructor(private readonly el: ElementRef, private readonly renderer: Renderer2) {
    this.renderer.setStyle(this.el.nativeElement, 'position', 'relative');
  }

  @HostListener('mouseenter') onMouseEnter() {

    if (Math.random() > this.chance()) return;

    const now = Date.now();
    if (now - this.lastShoutTime < this.cooldown()) return;

    this.createPhrase();
    this.lastShoutTime = now;
  }

  private createPhrase() {

    const pool = this.phrases();
    const phrase = pool[Math.floor(Math.random() * pool.length)];


    const startX = Math.floor(Math.random() * 80) + 10;
    const startY = Math.floor(Math.random() * 80) + 10;

    let baseAngle: number;

    if (startX >= 50 && startY >= 50) {
      baseAngle = Math.PI * 0.25;  // right bottom
    } else if (startX < 50 && startY >= 50) {
      baseAngle = Math.PI * 0.75;  // left bottom
    } else if (startX < 50 && startY < 50) {
      baseAngle = Math.PI * 1.25;  // left top
    } else {
      baseAngle = Math.PI * 1.75;  // right top
    }

    const finalAngle = baseAngle + (Math.random() * 0.6 - 0.3);
    const dist = 180;

    const moveX = Math.cos(finalAngle) * dist + 'px';
    const moveY = Math.sin(finalAngle) * dist + 'px';
    const rot = Math.floor(Math.random() * 60 - 30) + 'deg';

    const span = this.createShoutElement(phrase, startX, startY);
    this.applyAnimation(span, moveX, moveY, rot);
  }

  private createShoutElement(phrase: string, startX: number, startY: number): HTMLElement {
    const span = this.renderer.createElement('span');
    const textNode = this.renderer.createText(phrase);
    this.renderer.appendChild(span, textNode);
    this.renderer.addClass(span, 'cat-shout');
    this.renderer.setStyle(span, 'position', 'absolute');
    this.renderer.setStyle(span, 'top', startY + '%');
    this.renderer.setStyle(span, 'left', startX + '%');
    this.renderer.setStyle(span, 'transform', 'translate(-50%, -50%) scale(0.2)');
    this.renderer.setStyle(span, 'opacity', '0');
    this.renderer.appendChild(this.el.nativeElement, span);
    return span;
  }

  private applyAnimation(span: HTMLElement, moveX: string, moveY: string, rot: string) {
    requestAnimationFrame(() => {
      this.renderer.setStyle(span, 'transform', `translate(calc(-50% + ${moveX}), calc(-50% + ${moveY})) scale(1.2) rotate(${rot})`);
      this.renderer.setStyle(span, 'opacity', '1');
    });

    setTimeout(() => {
      this.renderer.setStyle(span, 'opacity', '0');
      this.renderer.setStyle(span, 'filter', 'blur(4px)');
    }, 1000);

    setTimeout(() => {
      this.renderer.removeChild(this.el.nativeElement, span);
    }, 1600);
  }
}
