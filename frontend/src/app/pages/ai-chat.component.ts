import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AIService } from '../services/ai.service';

interface ChatMessage {
  type: 'user' | 'bot';
  content: string;
}

@Component({
  selector: 'app-ai-chat',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="container">
      <h1>💬 Asistente Botánico IA</h1>
      
      <div class="chat-container">
        <div class="chat-messages">
          <div *ngFor="let message of messages" [ngClass]="'message message-' + message.type">
            <div class="message-content">
              {{ message.content }}
            </div>
          </div>
          <div *ngIf="loading" class="message message-bot">
            <div class="message-content">
              <div class="typing-indicator">
                <span></span><span></span><span></span>
              </div>
            </div>
          </div>
        </div>

        <div class="chat-input-area">
          <input 
            type="text" 
            [(ngModel)]="question" 
            (keyup.enter)="sendQuestion()"
            placeholder="Pregunta sobre cuidado de plantas..."
            class="chat-input"
            [disabled]="loading"
          >
          <button 
            (click)="sendQuestion()" 
            class="btn btn-send"
            [disabled]="!question.trim() || loading"
          >
            Enviar
          </button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .container { max-width: 800px; margin: 0 auto; padding: 20px; }
    h1 { color: #2d5016; margin-bottom: 20px; text-align: center; }
    .chat-container { background: white; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 4px rgba(0,0,0,0.1); display: flex; flex-direction: column; height: 600px; }
    .chat-messages { flex: 1; overflow-y: auto; padding: 20px; display: flex; flex-direction: column; gap: 10px; }
    .message { display: flex; padding: 10px; }
    .message-user { justify-content: flex-end; }
    .message-user .message-content { background: #7cb342; color: white; }
    .message-bot { justify-content: flex-start; }
    .message-bot .message-content { background: #f0f0f0; color: #333; }
    .message-content { padding: 10px 15px; border-radius: 8px; max-width: 70%; word-wrap: break-word; line-height: 1.4; }
    .typing-indicator { display: flex; gap: 4px; }
    .typing-indicator span { width: 8px; height: 8px; border-radius: 50%; background: #999; animation: typing 1.4s infinite; }
    .typing-indicator span:nth-child(2) { animation-delay: 0.2s; }
    .typing-indicator span:nth-child(3) { animation-delay: 0.4s; }
    @keyframes typing { 0%, 60%, 100% { opacity: 0.3; } 30% { opacity: 1; } }
    .chat-input-area { display: flex; gap: 10px; padding: 15px; border-top: 1px solid #ddd; background: #f9f9f9; }
    .chat-input { flex: 1; padding: 10px 15px; border: 1px solid #ddd; border-radius: 4px; font-size: 14px; }
    .chat-input:focus { outline: none; border-color: #7cb342; }
    .btn-send { padding: 10px 20px; background: #7cb342; color: white; border: none; border-radius: 4px; cursor: pointer; font-size: 14px; }
    .btn-send:hover:not(:disabled) { background: #689f38; }
    .btn-send:disabled { background: #ccc; cursor: not-allowed; }
  `]
})
export class AIChatComponent {
  messages: ChatMessage[] = [
    {
      type: 'bot',
      content: 'Hola 👋 Soy tu Asistente Botánico. Puedo ayudarte con preguntas sobre el cuidado de plantas de interior. ¿Qué quieres saber?'
    }
  ];
  question = '';
  loading = false;

  constructor(private aiService: AIService) {}

  sendQuestion() {
    if (!this.question.trim()) return;

    this.messages.push({
      type: 'user',
      content: this.question
    });

    const userQuestion = this.question;
    this.question = '';
    this.loading = true;

    this.aiService.askQuestion(userQuestion).subscribe({
      next: (response) => {
        this.messages.push({
          type: 'bot',
          content: response.answer
        });
        this.loading = false;
      },
      error: (error) => {
        console.error('Error getting AI response:', error);
        this.messages.push({
          type: 'bot',
          content: 'Disculpa, hubo un error al procesar tu pregunta. Por favor intenta de nuevo.'
        });
        this.loading = false;
      }
    });
  }
}
