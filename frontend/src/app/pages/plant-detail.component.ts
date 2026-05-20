import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Plant } from '../models/plant.model';
import { PlantService } from '../services/plant.service';

@Component({
  selector: 'app-plant-detail',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="container">
      <button class="btn btn-back" [routerLink]="'/'">← Volver</button>
      <div *ngIf="plant" class="detail-content">
        <div class="plant-header">
          <img [src]="plant.imageUrl" [alt]="plant.name" class="plant-detail-image">
          <div class="plant-header-info">
            <h1>{{ plant.name }}</h1>
            <p class="scientific"><em>{{ plant.scientificName }}</em></p>
            <div class="category-detail" *ngIf="plant.category">
              <span class="category-icon" *ngIf="plant.category.icon">{{ plant.category.icon }}</span>
              <div>
                <p class="category-name">{{ plant.category.name }}</p>
                <p class="category-description" *ngIf="plant.category.description">{{ plant.category.description }}</p>
              </div>
            </div>
            <p class="toxicity" [ngClass]="'toxicity-' + getToxicityClass(plant.toxicityLevel)">
              {{ plant.toxicityLevel }}
            </p>
          </div>
        </div>

        <div class="care-info">
          <div class="care-section">
            <h3>Luz</h3>
            <p>{{ plant.lightRequirement }}</p>
          </div>
          <div class="care-section">
            <h3>Riego</h3>
            <p>{{ plant.wateringFrequency }}</p>
          </div>
          <div class="care-section">
            <h3>Humedad</h3>
            <p>{{ plant.humidityRequirement }}</p>
          </div>
        </div>

        <div class="description">
          <h3>Descripción</h3>
          <p>{{ plant.description }}</p>
        </div>

        <div class="care-tips">
          <h3>Consejos de Cuidado</h3>
          <div *ngIf="plant.careTips && plant.careTips.length > 0" class="tips-list">
            <div *ngFor="let tip of plant.careTips" class="tip-card">
              <h4>{{ tip.title }}</h4>
              <p>{{ tip.description }}</p>
              <span class="season">{{ tip.season }}</span>
            </div>
          </div>
          <p *ngIf="!plant.careTips || plant.careTips.length === 0" class="no-tips">No hay consejos disponibles</p>
        </div>

        <div class="actions">
          <button class="btn btn-secondary" [routerLink]="'/plants/' + plant.id + '/care-tip'">
            Agregar Consejo
          </button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .container { max-width: 900px; margin: 0 auto; padding: 20px; }
    .btn-back { padding: 8px 16px; margin-bottom: 20px; background: #666; color: white; border: none; border-radius: 4px; cursor: pointer; }
    .btn-back:hover { background: #555; }
    .detail-content { background: white; border-radius: 8px; padding: 20px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
    .plant-header { display: flex; gap: 30px; margin-bottom: 30px; }
    .plant-detail-image { width: 300px; height: 300px; object-fit: cover; border-radius: 8px; }
    .plant-header-info { flex: 1; }
    .plant-header-info h1 { color: #2d5016; margin: 0 0 10px 0; }
    .scientific { color: #666; margin: 5px 0; }
    .category-detail { display: flex; align-items: flex-start; gap: 10px; margin: 10px 0; background: #f5f5f5; padding: 10px; border-radius: 4px; }
    .category-icon { font-size: 24px; min-width: 30px; text-align: center; }
    .category-name { color: #2d5016; font-weight: bold; margin: 0 0 3px 0; }
    .category-description { color: #999; font-size: 12px; margin: 0; }
    .toxicity { margin: 10px 0; padding: 10px; border-radius: 4px; font-weight: bold; }
    .toxicity-safe { background: #c8e6c9; color: #2e7d32; }
    .toxicity-moderate { background: #fff9c4; color: #f57f17; }
    .toxicity-toxic { background: #ffcdd2; color: #c62828; }
    .care-info { display: grid; grid-template-columns: repeat(3, 1fr); gap: 15px; margin: 20px 0; }
    .care-section { background: #f5f5f5; padding: 15px; border-radius: 4px; }
    .care-section h3 { margin: 0 0 10px 0; color: #2d5016; }
    .care-section p { margin: 0; color: #666; }
    .description { margin: 20px 0; }
    .description h3 { color: #2d5016; }
    .description p { color: #666; line-height: 1.6; }
    .care-tips { margin: 20px 0; }
    .care-tips h3 { color: #2d5016; }
    .tips-list { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 15px; }
    .tip-card { background: #f5f5f5; padding: 15px; border-radius: 4px; border-left: 4px solid #7cb342; }
    .tip-card h4 { margin: 0 0 10px 0; color: #2d5016; }
    .tip-card p { margin: 0 0 10px 0; color: #666; }
    .season { display: inline-block; background: #7cb342; color: white; padding: 4px 8px; border-radius: 3px; font-size: 12px; }
    .no-tips { color: #999; font-style: italic; }
    .actions { margin-top: 20px; display: flex; gap: 10px; }
    .btn { padding: 10px 20px; border: none; border-radius: 4px; cursor: pointer; }
    .btn-secondary { background-color: #7cb342; color: white; }
    .btn:hover { opacity: 0.9; }
    @media (max-width: 768px) {
      .plant-header { flex-direction: column; }
      .plant-detail-image { width: 100%; }
      .care-info { grid-template-columns: 1fr; }
    }
  `]
})
export class PlantDetailComponent implements OnInit {
  plant: Plant | null = null;

  constructor(
    private plantService: PlantService,
    private route: ActivatedRoute
  ) {}

  ngOnInit() {
    this.route.params.subscribe(params => {
      const id = params['id'];
      this.plantService.getPlant(id).subscribe({
        next: (data) => {
          this.plant = data;
        },
        error: (error) => {
          console.error('Error loading plant:', error);
        }
      });
    });
  }

  getToxicityClass(toxicity: string): string {
    if (toxicity.toLowerCase().includes('no')) return 'safe';
    if (toxicity.toLowerCase().includes('leve') || toxicity.toLowerCase().includes('baja')) return 'moderate';
    return 'toxic';
  }
}
