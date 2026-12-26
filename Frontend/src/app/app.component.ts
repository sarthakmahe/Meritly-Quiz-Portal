import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import {MatButtonModule} from '@angular/material/button';
import {MatInputModule} from '@angular/material/input';
import {MatFormFieldModule} from '@angular/material/form-field';
import { FormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';
import { NgHttpLoaderModule } from 'ng-http-loader';
import { ThemeService } from './services/theme.service';
import { prepareAuthServer } from './services/auth-request';

@Component({
    selector: 'app-root',
    standalone: true,
    templateUrl: './app.component.html',
    styleUrl: './app.component.css',
    imports: [CommonModule, RouterOutlet, MatButtonModule, MatInputModule,
       MatFormFieldModule, FormsModule, HttpClientModule,NgHttpLoaderModule
      ],
})
export class AppComponent {
  private readonly ready$ = prepareAuthServer();
  title = 'frontend';
  themeService:ThemeService=inject(ThemeService);
}
