import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Plant } from '../models/plant.model';

/**
 * Servicio para operaciones CRUD de plantas
 * Comunica con backend: GET/POST/PUT/DELETE /api/plants
 * Soporta búsqueda y filtrado avanzado
 */
@Injectable({
  providedIn: 'root'
})
export class PlantService {
  private apiUrl = 'http://localhost:8080/api/plants';

  constructor(private http: HttpClient) {}

  // Obtener todas las plantas
  getPlants(): Observable<Plant[]> {
    return this.http.get<Plant[]>(this.apiUrl);
  }

  // Obtener planta por ID (incluye sus CareTips)
  getPlant(id: number): Observable<Plant> {
    return this.http.get<Plant>(`${this.apiUrl}/${id}`);
  }

  // Crear nueva planta
  createPlant(plant: Plant): Observable<Plant> {
    return this.http.post<Plant>(this.apiUrl, plant);
  }

  // Actualizar planta existente
  updatePlant(id: number, plant: Plant): Observable<Plant> {
    return this.http.put<Plant>(`${this.apiUrl}/${id}`, plant);
  }

  // Eliminar planta
  deletePlant(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // Buscar plantas por nombre (simple)
  searchPlants(name: string): Observable<Plant[]> {
    return this.http.get<Plant[]>(`${this.apiUrl}/search?name=${name}`);
  }

  // Filtrar plantas por nombre y/o categoría (avanzado)
  // Relación 1:N: retorna plantas con sus CareTips
  // Parámetros opcionales: si alguno es null, se ignora en el filtrado
  filterPlants(name?: string, category?: string): Observable<Plant[]> {
    let url = `${this.apiUrl}/filter`;
    const params: string[] = [];

    if (name && name.trim()) {
      params.push(`name=${encodeURIComponent(name)}`);
    }
    if (category && category.trim()) {
      params.push(`category=${encodeURIComponent(category)}`);
    }

    if (params.length > 0) {
      url += '?' + params.join('&');
    }

    return this.http.get<Plant[]>(url);
  }
}
