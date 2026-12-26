import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ReplaySubject, TimeoutError, retry, share, throwError, timeout, timer } from 'rxjs';
import baseUrl from './helper';

export const AUTH_TIMEOUT_MS = 30_000;
export const STARTUP_TIMEOUT_MS = 165_000;

// A cold Render instance can take almost two minutes to start. Only retry
// OPTIONS. Replaying a signup POST after a lost response could create duplicates.
@Injectable({ providedIn: 'root' })
export class AuthReadinessService {
  private readonly http = inject(HttpClient);
  readonly ready$ = this.http.options(`${baseUrl}/auth/login`).pipe(
    timeout(15_000),
    retry({
      delay: error => error instanceof TimeoutError || error.status === 0 || error.status >= 500
        ? timer(5_000)
        : throwError(() => error)
    }),
    timeout(STARTUP_TIMEOUT_MS),
    share({
      connector: () => new ReplaySubject(1),
      resetOnComplete: () => timer(60_000)
    })
  );

}

export function prepareAuthServer() {
  const ready$ = inject(AuthReadinessService).ready$;
  // Begin at site load and share the check with login and signup.
  ready$.pipe(takeUntilDestroyed()).subscribe({ error: () => {} });
  return ready$;
}

export function authErrorMessage(error: unknown, fallback: string): string {
  if (error instanceof TimeoutError) {
    return 'The server took too long to respond. Please try again in a moment.';
  }
  if (error instanceof HttpErrorResponse && (error.status === 0 || error.status >= 500)) {
    return 'Meritly is having trouble connecting to the server. Please try again in a moment.';
  }
  return fallback;
}
