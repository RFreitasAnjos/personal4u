import { Component, inject, OnInit } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { UserService } from '../../core/services/user.service';
import { UserProfile } from '../../core/models/user.model';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [
    ReactiveFormsModule, RouterLink,
    MatCardModule, MatFormFieldModule, MatInputModule,
    MatButtonModule, MatProgressSpinnerModule, MatSnackBarModule,
  ],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.scss',
})
export class ProfileComponent implements OnInit {
  private readonly userService = inject(UserService);
  private readonly fb = inject(FormBuilder);
  private readonly snack = inject(MatSnackBar);

  user: UserProfile | null = null;
  loading = true;
  saving = false;

  form = this.fb.group({
    name: ['', Validators.required],
    phone: [''],
    bio: ['', Validators.maxLength(300)],
  });

  ngOnInit(): void {
    this.userService.getMe().subscribe({
      next: user => {
        this.user = user;
        this.loading = false;
        this.form.patchValue({ name: user.name, phone: user.phone ?? '', bio: user.bio ?? '' });
      },
      error: () => { this.loading = false; },
    });
  }

  submit(): void {
    if (this.form.invalid) return;
    this.saving = true;
    const value = this.form.getRawValue();

    this.userService.updateMe({ name: value.name!, phone: value.phone || undefined, bio: value.bio || undefined }).subscribe({
      next: updated => {
        this.user = updated;
        this.saving = false;
        this.snack.open('Perfil atualizado!', '', { duration: 3000 });
      },
      error: () => {
        this.saving = false;
        this.snack.open('Erro ao salvar.', 'Fechar', { duration: 4000 });
      },
    });
  }
}
