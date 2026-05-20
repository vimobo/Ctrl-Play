import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { PlantService } from '../services/plant.service';
import { CategoryService } from '../services/category.service';
import { Category } from '../models/category.model';

@Component({
  selector: 'app-create-plant',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="container">
      <h1>Crear Nueva Planta</h1>
      <form [formGroup]="form" (ngSubmit)="onSubmit()" class="plant-form">
        <div class="form-group">
          <label>Nombre *</label>
          <input type="text" formControlName="name" class="form-control" placeholder="Ej: Monstera Deliciosa">
          <div *ngIf="form.get('name')?.invalid && form.get('name')?.touched" class="error">
            El nombre es obligatorio y debe tener al menos 3 caracteres
          </div>
        </div>

        <div class="form-group">
          <label>Nombre Científico *</label>
          <input type="text" formControlName="scientificName" class="form-control" placeholder="Ej: Epipremnum pinnatum">
          <div *ngIf="form.get('scientificName')?.invalid && form.get('scientificName')?.touched" class="error">
            El nombre científico es obligatorio
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>Categoría</label>
            <select formControlName="category" class="form-control">
              <option [ngValue]="null">Selecciona una categoría</option>
              <option *ngFor="let cat of categories" [ngValue]="cat">{{ cat.icon }} {{ cat.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>Nivel de Toxicidad</label>
            <input type="text" formControlName="toxicityLevel" class="form-control" placeholder="Ej: Levemente tóxica">
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>Requerimiento de Luz</label>
            <input type="text" formControlName="lightRequirement" class="form-control" placeholder="Ej: Luz indirecta">
          </div>
          <div class="form-group">
            <label>Frecuencia de Riego</label>
            <input type="text" formControlName="wateringFrequency" class="form-control" placeholder="Ej: Una vez por semana">
          </div>
        </div>

        <div class="form-group">
          <label>Requerimiento de Humedad</label>
          <input type="text" formControlName="humidityRequirement" class="form-control" placeholder="Ej: Media">
        </div>

        <div class="form-group">
          <label>Descripción *</label>
          <textarea formControlName="description" class="form-control" rows="4" placeholder="Describe la planta..."></textarea>
          <div *ngIf="form.get('description')?.invalid && form.get('description')?.touched" class="error">
            La descripción es obligatoria
          </div>
        </div>

        <div class="form-group">
          <label>URL de Imagen</label>
          <input type="text" formControlName="imageUrl" class="form-control" placeholder="https://...">
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary" [disabled]="!form.valid">Crear Planta</button>
          <button type="button" class="btn btn-secondary" (click)="onCancel()">Cancelar</button>
        </div>
      </form>
    </div>
  `,
  styles: [`
    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
    h1 { color: #2d5016; margin-bottom: 20px; }
    .plant-form { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
    .form-group { margin-bottom: 15px; }
    .form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 15px; }
    label { display: block; margin-bottom: 5px; color: #2d5016; font-weight: bold; }
    .form-control { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; font-size: 14px; box-sizing: border-box; }
    .form-control:focus { outline: none; border-color: #7cb342; box-shadow: 0 0 0 2px rgba(124,179,66,0.2); }
    .error { color: #c62828; font-size: 12px; margin-top: 5px; }
    .form-actions { display: flex; gap: 10px; margin-top: 20px; }
    .btn { padding: 10px 20px; border: none; border-radius: 4px; cursor: pointer; font-size: 14px; flex: 1; }
    .btn-primary { background-color: #2d5016; color: white; }
    .btn-secondary { background-color: #ddd; color: #333; }
    .btn:hover:not(:disabled) { opacity: 0.9; }
    .btn:disabled { opacity: 0.5; cursor: not-allowed; }
    @media (max-width: 600px) {
      .form-row { grid-template-columns: 1fr; }
    }
  `]
})
export class CreatePlantComponent implements OnInit {
  form: FormGroup;
  categories: Category[] = [];

  constructor(
    private fb: FormBuilder,
    private plantService: PlantService,
    private categoryService: CategoryService,
    private router: Router
  ) {
    this.form = this.fb.group({
      name: ['', [Validators.required, Validators.minLength(3)]],
      scientificName: ['', Validators.required],
      category: [null],
      lightRequirement: [''],
      wateringFrequency: [''],
      humidityRequirement: [''],
      description: ['', Validators.required],
      toxicityLevel: [''],
      imageUrl: ['']
    });
  }

  ngOnInit() {
    this.loadCategories();
  }

  loadCategories() {
    this.categoryService.getCategories().subscribe({
      next: (data) => {
        this.categories = data;
      },
      error: (error) => {
        console.error('Error loading categories:', error);
      }
    });
  }

  onSubmit() {
    if (this.form.valid) {
      this.plantService.createPlant(this.form.value).subscribe({
        next: () => {
          alert('Planta creada exitosamente');
          this.router.navigate(['/']);
        },
        error: (error) => {
          console.error('Error creating plant:', error);
          alert('Error al crear la planta');
        }
      });
    }
  }

  onCancel() {
    this.router.navigate(['/']);
  }
}
