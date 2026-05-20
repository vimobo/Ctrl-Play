import { Routes } from '@angular/router';
import { PlantListComponent } from './pages/plant-list.component';
import { PlantDetailComponent } from './pages/plant-detail.component';
import { CreatePlantComponent } from './pages/create-plant.component';
import { CreateCareTipComponent } from './pages/create-care-tip.component';
import { AIChatComponent } from './pages/ai-chat.component';

export const routes: Routes = [
  { path: '', component: PlantListComponent },
  { path: 'plants/:id', component: PlantDetailComponent },
  { path: 'plants/:id/care-tip', component: CreateCareTipComponent },
  { path: 'create', component: CreatePlantComponent },
  { path: 'ai', component: AIChatComponent },
  { path: '**', redirectTo: '' }
];
