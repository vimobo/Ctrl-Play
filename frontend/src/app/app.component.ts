import { Component } from '@angular/core';
import { RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterModule, CommonModule],
  template: `
    <div class="app">
      <nav class="navbar">
        <div class="nav-content">
          <h2 class="logo">FloraTrack</h2>
          <ul class="nav-links">
            <li><a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">Plantas</a></li>
            <li><a routerLink="/ai" routerLinkActive="active">Asistente IA</a></li>
          </ul>
        </div>
      </nav>
      <main class="main-content">
        <router-outlet></router-outlet>
      </main>
      <footer class="footer">
        <p>&copy; 2026 GRUPO CTRL+PLAY - FloraTrack | Gestion de Plantas de Interior</p>
      </footer>
    </div>
  `,
  styles: [`
    .app { min-height: 100vh; display: flex; flex-direction: column; }
    .navbar { background: linear-gradient(135deg, #2d5016 0%, #558b2f 100%); color: white; padding: 0; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
    .nav-content { max-width: 1200px; margin: 0 auto; padding: 15px 20px; display: flex; justify-content: space-between; align-items: center; }
    .logo { margin: 0; font-size: 24px; font-weight: bold; }
    .nav-links { display: flex; list-style: none; gap: 20px; margin: 0; padding: 0; }
    .nav-links a { color: white; text-decoration: none; font-size: 16px; padding: 8px 12px; border-radius: 4px; transition: background 0.3s; }
    .nav-links a:hover { background: rgba(255,255,255,0.2); }
    .nav-links a.active { background: rgba(255,255,255,0.3); font-weight: bold; }
    .main-content { flex: 1; background: #f5f5f5; }
    .footer { background: #333; color: white; text-align: center; padding: 20px; margin-top: auto; }
    .footer p { margin: 0; }
  `]
})
export class AppComponent {}
