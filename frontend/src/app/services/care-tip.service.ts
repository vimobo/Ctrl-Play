import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CareTip } from '../models/care-tip.model';

@Injectable({
  providedIn: 'root'
})
export class CareTipService {
  private apiUrl = 'http://localhost:8080/api/caretips';

  constructor(private http: HttpClient) {}

  getCareTips(): Observable<CareTip[]> {
    return this.http.get<CareTip[]>(this.apiUrl);
  }

  getCareTip(id: number): Observable<CareTip> {
    return this.http.get<CareTip>(`${this.apiUrl}/${id}`);
  }

  createCareTip(careTip: CareTip): Observable<CareTip> {
    return this.http.post<CareTip>(this.apiUrl, careTip);
  }

  updateCareTip(id: number, careTip: CareTip): Observable<CareTip> {
    return this.http.put<CareTip>(`${this.apiUrl}/${id}`, careTip);
  }

  deleteCareTip(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
