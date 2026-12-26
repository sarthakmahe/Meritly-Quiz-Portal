import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { Router, provideRouter } from '@angular/router';
import { AUTH_TIMEOUT_MS } from '../../services/auth-request';
import baseUrl from '../../services/helper';
import { LoginService } from '../../services/login.service';

import { LoginComponent } from './login.component';

describe('LoginComponent', () => {
  let component: LoginComponent;
  let fixture: ComponentFixture<LoginComponent>;
  let http: HttpTestingController;
  let login: LoginService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoginComponent, HttpClientTestingModule, NoopAnimationsModule],
      providers: [provideRouter([])]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
    http.expectOne({ method: 'OPTIONS', url: `${baseUrl}/auth/login` }).flush(null);
    login = TestBed.inject(LoginService);
    login.logout();
    component.loginDetails = { username: 'student', password: 'example', loginAs: 'STUDENT' };
    fixture.detectChanges();
  });

  afterEach(() => {
    login.logout();
    http.verify();
  });

  it('stores a session only after the authenticated profile arrives', () => {
    const navigate = spyOn(TestBed.inject(Router), 'navigate');
    component.submit();
    component.submit();
    http.expectOne(`${baseUrl}/auth/login`).flush({ token: 'test-token' });
    const profile = http.expectOne(`${baseUrl}/auth/currentUser`);
    expect(profile.request.headers.get('Authorization')).toBe('Bearer test-token');
    expect(login.isUserLoggedIn()).toBeFalse();
    profile.flush({ authorities: [{ authority: 'NORMAL' }] });
    expect(login.getToken()).toBe('test-token');
    expect(navigate).toHaveBeenCalledWith(['/userDashboard/0']);
    expect(component.pending).toBeFalse();
  });

  it('handles a failed profile request without leaving a token', () => {
    component.submit();
    http.expectOne(`${baseUrl}/auth/login`).flush({ token: 'test-token' });
    http.expectOne(`${baseUrl}/auth/currentUser`).flush(null, { status: 502, statusText: 'Bad Gateway' });
    expect(login.isUserLoggedIn()).toBeFalse();
    expect(component.pending).toBeFalse();
    expect(component.errorMessage).toContain('server');
  });

  it('reports a rejected login separately from connection failures', () => {
    component.submit();
    http.expectOne(`${baseUrl}/auth/login`).flush(null, { status: 401, statusText: 'Unauthorized' });
    expect(component.errorMessage).toContain('Invalid username or password');
  });

  it('cancels a stalled request and allows retry', fakeAsync(() => {
    component.submit();
    const request = http.expectOne(`${baseUrl}/auth/login`);
    tick(AUTH_TIMEOUT_MS);
    expect(request.cancelled).toBeTrue();
    expect(component.pending).toBeFalse();
    expect(component.errorMessage).toContain('too long');
  }));
});
