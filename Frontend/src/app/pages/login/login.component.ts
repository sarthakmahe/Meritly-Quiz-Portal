import { Component, DestroyRef, inject } from '@angular/core';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatButtonModule} from '@angular/material/button';
import { FormsModule } from '@angular/forms';
import {MatInputModule} from '@angular/material/input';
import {MatCardModule} from '@angular/material/card';
import { NavbarComponent } from '../../components/navbar/navbar.component';
import { CommonModule } from '@angular/common';
import { LoginService } from '../../services/login.service';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize, map, switchMap, timeout } from 'rxjs';
import { AUTH_TIMEOUT_MS, authErrorMessage, prepareAuthServer } from '../../services/auth-request';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [MatButtonModule,MatFormFieldModule,MatIconModule,FormsModule,MatInputModule,MatCardModule,NavbarComponent,CommonModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {

  public loginDetails={
    username:'',
    password:'',
    loginAs:'STUDENT'
  }
  private readonly destroyRef = inject(DestroyRef);
  private readonly ready$ = prepareAuthServer();
  pending = false;
  errorMessage = '';


  constructor(private loginService: LoginService, private router: Router) {}

  public submit(){
    if (this.pending) return;
    this.errorMessage = '';
    if (!this.loginDetails.username?.trim()) {
      this.errorMessage = 'Username is required.';
      return;
    }
    if (!this.loginDetails.password?.trim()) {
      this.errorMessage = 'Password is required.';
      return;
    }

    const selectedRole = this.loginDetails.loginAs;
    this.pending = true;
    const login$ = this.loginService.tokenGeneration(this.loginDetails).pipe(
      switchMap(({ token }) => this.loginService.getCurrentUser(token).pipe(
        map(user => ({ token, user }))
      )),
      timeout(AUTH_TIMEOUT_MS)
    );
    this.ready$.pipe(
      switchMap(() => login$),
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.pending = false)
    ).subscribe({
      next: ({ token, user }) => {
        const role = user?.authorities?.[0]?.authority;
        if (!role) {
          this.errorMessage = 'Unable to load your account. Please sign in again.';
          return;
        }
        const student = selectedRole === 'STUDENT';
        if (role !== (student ? 'NORMAL' : 'ADMIN')) {
          this.errorMessage = `This account does not have ${selectedRole.toLowerCase()} access.`;
          return;
        }
        this.loginService.setUser(user);
        this.loginService.tokenInLocalStorage(token);
        this.router.navigate([student ? '/userDashboard/0' : '/adminDashboard']);
      },
      error: error => {
        const badCredentials = error instanceof HttpErrorResponse && error.status === 401
          && error.url?.endsWith('/auth/login');
        this.errorMessage = authErrorMessage(error, badCredentials
          ? 'Invalid username or password.'
          : 'Unable to sign in right now. Please try again.');
      }
    });
  }

  public clear(){
    this.errorMessage = '';
    this.loginDetails.username='';
    this.loginDetails.password='';
    this.loginDetails.loginAs='STUDENT';
  }
}
