import { AfterViewInit, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize, of, switchMap } from 'rxjs';
import { InputText } from 'primeng/inputtext';
import { Password } from 'primeng/password';
import { Button } from 'primeng/button';
import { AuthService } from '../../service/AuthService';
import { serverErrorMessage } from '../../service/error.service';
import { showYandexButton } from './yandex';

@Component({
  selector: 'app-auth-page',
  imports: [FormsModule, InputText, Password, Button],
  templateUrl: './auth-page.html',
  styleUrl: './auth-page.scss',
})
export class AuthPage implements AfterViewInit {
  private authService = inject(AuthService);
  private router = inject(Router);
  private destroyRef = inject(DestroyRef);

  username = '';
  password = '';
  error = signal('');
  loading = signal(false);
  yandexError = signal('');

  ngAfterViewInit() {
    if (this.authService.isAuthenticated()) {
      sessionStorage.removeItem('yandex-callback');
      this.router.navigate(['/lab-work'], { replaceUrl: true });
      return;
    }

    this.authService.loginFromAnotherTab$.pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.openLabWorks());
    this.yandexLogin();
  }

  canSubmit() {
    return this.username.trim() !== '' && this.password !== '' && !this.loading();
  }

  submit(action: 'login' | 'register') {
    this.error.set('');
    this.loading.set(true);
    this.authService.authenticate(action, { username: this.username.trim(), password: this.password }).pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.loading.set(false)),
    ).subscribe({
      next: () => this.openLabWorks(),
      error: e => this.error.set(serverErrorMessage(e)),
    });
  }

  yandexLogin() {
    this.yandexError.set('');
    const callback = sessionStorage.getItem('yandex-callback');
    sessionStorage.removeItem('yandex-callback');

    const token$ = callback
      ? of(JSON.parse(callback) as { accessToken: string; state: string })
      : this.authService.startYandexLogin().pipe(switchMap(showYandexButton));

    token$.pipe(
      switchMap(({ accessToken, state }) => {
        if (!accessToken || !state) throw new Error('Yandex sign-in was cancelled');
        return this.authService.exchangeYandexToken(accessToken, state);
      }),
      takeUntilDestroyed(this.destroyRef),
    ).subscribe({
      next: () => {
        if (callback && window.opener) window.close();
        if (!window.closed) this.openLabWorks();
      },
      error: e => this.yandexError.set(serverErrorMessage(e)),
    });
  }

  private openLabWorks() {
    this.authService.loadName();
    this.router.navigate(['/lab-work'], { replaceUrl: true });
  }
}
