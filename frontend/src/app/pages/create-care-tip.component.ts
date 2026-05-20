import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { CareTipService } from '../services/care-tip.service';

@Component({
  selector: 'app-create-care-tip',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="container">
      <h1>Agregar Consejo de Cuidado</h1>
      <form [formGroup]="form" (ngSubmit)="onSubmit()" class="form">
        <div class="form-group">
          <label>Título *</label>
          <input type="text" formControlName="title" class="form-control" placeholder="Ej: Riego regular">
          <div *ngIf="form.get('title')?.invalid && form.get('title')?.touched" class="error">
            El título es obligatorio
          </div>
        </div>

        <div class="form-group">
          <label>Descripción *</label>
          <textarea formControlName="description" class="form-control" rows="4" placeholder="Describe el consejo..."></textarea>
          <div *ngIf="form.get('description')?.invalid && form.get('description')?.touched" class="error">
            La descripción es obligatoria
          </div>
        </div>

        <div class="form-group">
          <label>Estación</label>
          <select formControlName="season" class="form-control">
            <option value="">Seleccionar...</option>
            <option value="Primavera">Primavera</option>
            <option value="Verano">Verano</option>
            <option value="Otoño">Otoño</option>
            <option value="Invierno">Invierno</option>
            <option value="Todo el año">Todo el año</option>
          </select>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary" [disabled]="!form.valid">Agregar Consejo</button>
          <button type="button" class="btn btn-secondary" (click)="onCancel()">Cancelar</button>
        </div>
      </form>
    </div>
  `,
  styles: [`
    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
    h1 { color: #2d5016; margin-bottom: 20px; }
    .form { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
    .form-group { margin-bottom: 15px; }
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
  `]
})
export class CreateCareTipComponent implements OnInit {
  form: FormGroup;
  plantId: number | null = null;

  constructor(
    private fb: FormBuilder,
    private careTipService: CareTipService,
    private route: ActivatedRoute,
    private router: Router
  ) {
    this.form = this.fb.group({
      title: ['', Validators.required],
      description: ['', Validators.required],
      season: ['']
    });
  }

  ngOnInit() {
    this.route.params.subscribe(params => {
      this.plantId = params['id'];
    });
  }

  onSubmit() {
    if (this.form.valid && this.plantId) {
      const careTip = {
        ...this.form.value,
        plantId: this.plantId
      };
      this.careTipService.createCareTip(careTip).subscribe({
        next: () => {
          alert('Consejo agregado exitosamente');
          this.router.navigate(['/plants', this.plantId]);
        },
        error: (error) => {
          console.error('Error creating care tip:', error);
          alert('Error al agregar el consejo');
        }
      });
    }
  }

  onCancel() {
    this.router.navigate(['/plants', this.plantId]);
  }
}
