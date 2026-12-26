import { Component, DestroyRef, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize, switchMap, timeout } from 'rxjs';
import { AUTH_TIMEOUT_MS, authErrorMessage, prepareAuthServer } from '../../services/auth-request';
import {MatInputModule} from '@angular/material/input';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatButtonModule} from '@angular/material/button';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { UserService } from '../../services/user.service';
import Swal from 'sweetalert2';
import {MatCardModule} from '@angular/material/card';
import { NavbarComponent } from '../../components/navbar/navbar.component';

@Component({
  selector: 'app-signup',
  standalone: true,
  imports: [MatInputModule,MatFormFieldModule,MatIconModule,MatButtonModule,FormsModule,CommonModule,MatCardModule,NavbarComponent],
  templateUrl: './signup.component.html',
  styleUrl: './signup.component.css'
})
export class SignupComponent {
  private readonly destroyRef = inject(DestroyRef);
  private readonly ready$ = prepareAuthServer();
  pending = false;
  errorMessage = '';
  constructor(private usrService:UserService){}

  public user={
    username:'',
    firstName:'',
    lastName:'',
    password:'',
    email:'',
    phone:'',
    accountType:'STUDENT'
  };

  formSubmit(invalid: boolean | null = false){
    if (this.pending) return;
    if (!this.user.username?.trim()) {
      this.errorMessage = 'Username is required.';
      return;
    }
    if (invalid) {
      this.errorMessage = 'Please check the highlighted fields before creating your account.';
      return;
    }
    this.errorMessage = '';
    this.pending = true;
    const signup$ = this.usrService.addUser({ ...this.user }).pipe(timeout(AUTH_TIMEOUT_MS));
    this.ready$.pipe(
      switchMap(() => signup$),
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.pending = false)
    ).subscribe({
      next: () => Swal.fire('Account created', 'You can now sign in.', 'success'),
      error: error => {
        const conflictMessage = error instanceof HttpErrorResponse && error.status === 409
          && typeof error.error?.message === 'string' ? error.error.message : null;
        this.errorMessage = conflictMessage || authErrorMessage(error, 'Unable to create your account. Please check your details and try again.');
      }
    });
  }
}
