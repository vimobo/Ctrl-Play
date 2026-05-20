import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { Plant } from '../models/plant.model';
import { PlantService } from '../services/plant.service';

/**
 * Componente listado de plantas con filtros por nombre y categoría
 * Relación 1:N: cada planta incluye sus CareTips (consejos de cuidado)
 */
@Component({
  selector: 'app-plant-list',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  template: `
    <div class="container">
      <h1>Mis Plantas</h1>

      <!-- Filtros -->
      <div class="filters-section">
        <div class="filter-group">
          <input
            type="text"
            placeholder="Buscar por nombre..."
            [(ngModel)]="filterName"
            (input)="applyFilters()"
            class="filter-input">
        </div>
        <div class="filter-group">
          <input
            type="text"
            placeholder="Filtrar por categoría..."
            [(ngModel)]="filterCategory"
            (input)="applyFilters()"
            class="filter-input">
        </div>
        <button (click)="resetFilters()" class="btn btn-secondary">Limpiar Filtros</button>
      </div>

      <!-- Acciones -->
      <div class="actions">
        <button class="btn btn-primary" [routerLink]="'/create'">Agregar Planta</button>
        <span class="results-count">{{ filteredPlants.length }} planta(s)</span>
      </div>

      <!-- Grid de plantas -->
      <div *ngIf="filteredPlants.length > 0; else noResults" class="plants-grid">
        <div *ngFor="let plant of filteredPlants" class="plant-card">
          <div class="plant-image-container" [class.no-image]="!plant.imageUrl">
            <img *ngIf="plant.imageUrl" [src]="plant.imageUrl" [alt]="plant.name" class="plant-image" (error)="onImageError($event)">
            <div *ngIf="!plant.imageUrl" class="plant-image-placeholder">
              <span class="placeholder-icon">🌿</span>
              <p>Sin imagen</p>
            </div>
          </div>
          <div class="plant-info">
            <h3>{{ plant.name }}</h3>
            <p class="scientific-name"><em>{{ plant.scientificName }}</em></p>
            <p class="category" *ngIf="plant.category">
              <span class="category-icon" *ngIf="plant.category.icon">{{ plant.category.icon }}</span>
              {{ plant.category.name }}
            </p>
            <p class="caretips-count" *ngIf="plant.careTips">
              {{ plant.careTips.length }} consejos de cuidado
            </p>
            <button class="btn btn-secondary" [routerLink]="'/plants/' + plant.id">Ver Detalles</button>
          </div>
        </div>
      </div>

      <!-- Sin resultados -->
      <ng-template #noResults>
        <div class="no-results">
          <p>No se encontraron plantas con los filtros seleccionados.</p>
          <button (click)="resetFilters()" class="btn btn-primary">Ver todas</button>
        </div>
      </ng-template>
    </div>
  `,
  styles: [`
    .container { max-width: 1200px; margin: 0 auto; padding: 20px; }
    h1 { color: #2d5016; margin-bottom: 20px; }

    .filters-section {
      background: #f5f5f5;
      padding: 20px;
      border-radius: 8px;
      margin-bottom: 20px;
      display: flex;
      gap: 10px;
      flex-wrap: wrap;
      align-items: center;
    }

    .filter-group { flex: 1; min-width: 200px; }
    .filter-input {
      width: 100%;
      padding: 10px;
      border: 1px solid #ddd;
      border-radius: 4px;
      font-size: 14px;
    }
    .filter-input:focus { outline: none; border-color: #2d5016; }

    .actions {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 30px;
    }
    .results-count { color: #666; font-size: 14px; }

    .btn { padding: 10px 20px; border: none; border-radius: 4px; cursor: pointer; font-size: 14px; }
    .btn-primary { background-color: #2d5016; color: white; }
    .btn-secondary { background-color: #7cb342; color: white; }
    .btn:hover { opacity: 0.9; }

    .plants-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(250px, 1fr)); gap: 20px; }
    .plant-card { background: white; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 4px rgba(0,0,0,0.1); transition: transform 0.2s, box-shadow 0.2s; }
    .plant-card:hover { transform: translateY(-4px); box-shadow: 0 4px 8px rgba(0,0,0,0.15); }
    .plant-image-container { width: 100%; height: 200px; background: #f0f0f0; display: flex; align-items: center; justify-content: center; overflow: hidden; }
    .plant-image { width: 100%; height: 100%; object-fit: cover; }
    .plant-image-container.no-image { background: linear-gradient(135deg, #e8f5e9 0%, #f1f8e9 100%); }
    .plant-image-placeholder { display: flex; flex-direction: column; align-items: center; justify-content: center; width: 100%; height: 100%; color: #999; }
    .placeholder-icon { font-size: 48px; margin-bottom: 8px; }
    .plant-image-placeholder p { margin: 0; font-size: 12px; color: #999; }
    .plant-info { padding: 15px; }
    .plant-info h3 { margin: 0 0 5px 0; color: #2d5016; font-size: 16px; }
    .scientific-name { margin: 5px 0; color: #666; font-size: 12px; }
    .category { margin: 8px 0; color: #999; font-size: 13px; font-weight: bold; background: #f5f5f5; padding: 6px 10px; border-radius: 4px; display: inline-block; }
    .category-icon { margin-right: 5px; }
    .caretips-count { margin: 8px 0; color: #7cb342; font-size: 12px; }
    .plant-info .btn { width: 100%; margin-top: 10px; }

    .no-results {
      text-align: center;
      padding: 40px;
      color: #666;
      background: #f9f9f9;
      border-radius: 8px;
    }
  `]
})
export class PlantListComponent implements OnInit {
  plants: Plant[] = [];
  filteredPlants: Plant[] = [];
  filterName: string = '';
  filterCategory: string = '';
  loading = true;

  constructor(private plantService: PlantService) {}

  ngOnInit() {
    this.loadPlants();
  }

  // Carga todas las plantas al iniciar
  loadPlants() {
    this.plantService.getPlants().subscribe({
      next: (data) => {
        this.plants = data;
        this.filteredPlants = data;
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading plants:', error);
        this.loading = false;
      }
    });
  }

  // Aplica filtros por nombre y categoría
  applyFilters() {
    this.plantService.filterPlants(this.filterName, this.filterCategory).subscribe({
      next: (data) => {
        this.filteredPlants = data;
      },
      error: (error) => {
        console.error('Error filtering plants:', error);
        this.filteredPlants = [];
      }
    });
  }

  // Limpia los filtros y muestra todas las plantas
  resetFilters() {
    this.filterName = '';
    this.filterCategory = '';
    this.filteredPlants = this.plants;
  }

  // Maneja errores de carga de imagen
  onImageError(event: any) {
    event.target.style.display = 'none';
    const container = event.target.parentElement;
    if (container) {
      const placeholder = document.createElement('div');
      placeholder.className = 'plant-image-placeholder';
      placeholder.innerHTML = '<span class="placeholder-icon">🌿</span><p>Imagen no disponible</p>';
      container.appendChild(placeholder);
    }
  }
}
