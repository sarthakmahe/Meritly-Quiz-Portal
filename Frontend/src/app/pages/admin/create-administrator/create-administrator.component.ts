import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { UserService } from '../../../services/user.service';

@Component({
  selector: 'app-create-administrator',
  standalone: true,
  imports: [
    FormsModule,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSnackBarModule
  ],
  templateUrl: './create-administrator.component.html',
  styleUrl: './create-administrator.component.css'
})
export class CreateAdministratorComponent {
  administrator = {
    username: '',
    firstName: '',
    lastName: '',
    password: '',
    email: '',
    phone: ''
  };

  constructor(
    private userService: UserService,
    private snackBar: MatSnackBar
  ) {}

  create() {
    this.userService.addAdmin(this.administrator).subscribe({
      next: (created: any) => {
        this.snackBar.open(`Administrator ${created.username} created successfully`, 'OK', { duration: 4000 });
        this.administrator = {
          username: '',
          firstName: '',
          lastName: '',
          password: '',
          email: '',
          phone: ''
        };
      },
      error: () => {
        this.snackBar.open('Unable to create administrator', 'OK', { duration: 4000 });
      }
    });
  }

  clear() {
    this.administrator = {
      username: '',
      firstName: '',
      lastName: '',
      password: '',
      email: '',
      phone: ''
    };
  }
}
