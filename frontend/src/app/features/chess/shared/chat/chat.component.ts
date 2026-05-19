import {Component, computed, input, output, signal} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from "@angular/forms";
import {ChatChannel, ChatMessageIn, ChatMessageOut} from '../../../../core/models/chess/chess-chat.models';
import {ChessPlayerNameComponent} from '../player-name/chess-player-name.component';
import {TranslocoPipe} from '@jsverse/transloco';

@Component({
  selector: 'mws-chat',
  imports: [
    ReactiveFormsModule,
    FormsModule,
    ChessPlayerNameComponent,
    TranslocoPipe
  ],
  templateUrl: './chat.component.html',
  styleUrl: './chat.component.scss',
  host: {'class': 'card-dark'}
})
export class ChatComponent {
  availableChannels = input<ChatChannel[]>(['GLOBAL']);
  messages = input.required<ChatMessageOut[]>();
  disabled = input<boolean>(false);
  sendMessage = output<ChatMessageIn>();

  selectedChannelIndex = signal(0);
  selectedChannel = computed(() => {
    const channels = this.availableChannels();
    return channels[this.selectedChannelIndex()] ?? this.availableChannels().at(0);
  });

  chatInput = '';

  onSend() {
    const text = this.chatInput.trim();
    if (text) {
      this.sendMessage.emit({
        type: this.selectedChannel(),
        message: text
      });
      this.chatInput = '';
    }
  }

  setNextChannel() {
    if (this.disabled()) return;
    const totalChannels = this.availableChannels().length;
    if (totalChannels <= 1) return;
    this.selectedChannelIndex.update(idx => (idx + 1) % totalChannels);
  }
}
