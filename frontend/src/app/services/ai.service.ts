import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AIRequest {
  question: string;
}

export interface AIResponse {
  answer: string;
}

@Injectable({
  providedIn: 'root'
})
export class AIService {
  private apiUrl = 'http://localhost:8080/api/ai';

  constructor(private http: HttpClient) {}

  askQuestion(question: string): Observable<AIResponse> {
    const request: AIRequest = { question };
    return this.http.post<AIResponse>(`${this.apiUrl}/ask`, request);
  }
}
