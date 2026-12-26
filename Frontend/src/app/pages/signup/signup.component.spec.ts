import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { provideRouter } from '@angular/router';
import { AUTH_TIMEOUT_MS, STARTUP_TIMEOUT_MS, AuthReadinessService } from '../../services/auth-request';
import baseUrl from '../../services/helper';

import { SignupComponent } from './signup.component';

describe('SignupComponent', () => {
  let component: SignupComponent;
  let fixture: ComponentFixture<SignupComponent>;
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SignupComponent, HttpClientTestingModule, NoopAnimationsModule],
      providers: [provideRouter([])]
    })
    .compileComponents();
    
    http = TestBed.inject(HttpTestingController);
  });

  function openForm() {
    fixture = TestBed.createComponent(SignupComponent);
    component = fixture.componentInstance;
    component.user.username = 'student';
    fixture.detectChanges();
  }

  afterEach(() => http.verify());

  const probe = { method: 'OPTIONS', url: `${baseUrl}/auth/login` };

  it('shares the startup check begun when the site opened', fakeAsync(() => {
    TestBed.inject(AuthReadinessService).ready$.subscribe();
    const startup = http.expectOne(probe);
    openForm();
    component.formSubmit();
    http.expectNone(probe);
    startup.flush(null);
    http.expectOne({ method: 'POST', url: `${baseUrl}/user/` })
      .flush(null, { status: 409, statusText: 'Conflict' });
    tick(60_000);
    expect(component.pending).toBeFalse();
  }));

  it('reports connection failures and prevents duplicate submissions', () => {
    openForm();
    http.expectOne(probe).flush(null);
    component.formSubmit();
    component.formSubmit();
    http.expectOne(`${baseUrl}/user/`).error(new ProgressEvent('error'));
    expect(component.pending).toBeFalse();
    expect(component.errorMessage).toContain('server');
  });

  it('cancels signup if the server stops responding', fakeAsync(() => {
    openForm();
    http.expectOne(probe).flush(null);
    component.formSubmit();
    const request = http.expectOne(`${baseUrl}/user/`);
    tick(AUTH_TIMEOUT_MS);
    expect(request.cancelled).toBeTrue();
    expect(component.pending).toBeFalse();
    expect(component.errorMessage).toContain('too long');
    tick(60_000);
  }));

  it('retries only the readiness check during cold startup', fakeAsync(() => {
    openForm();
    component.formSubmit();
    http.expectOne(probe).flush(null, { status: 502, statusText: 'Bad Gateway' });
    http.expectNone(`${baseUrl}/user/`);
    tick(5_000);
    http.expectOne(probe).flush(null);
    http.expectOne({ method: 'POST', url: `${baseUrl}/user/` })
      .flush(null, { status: 502, statusText: 'Bad Gateway' });
    tick(60_000);
    expect(component.pending).toBeFalse();
    expect(component.errorMessage).toContain('server');
  }));

  it('stops waiting if the API never becomes ready', fakeAsync(() => {
    openForm();
    component.formSubmit();
    tick(STARTUP_TIMEOUT_MS);
    const probes = http.match(probe);
    expect(probes.length).toBeGreaterThan(1);
    expect(probes.every(request => request.cancelled)).toBeTrue();
    http.expectNone(`${baseUrl}/user/`);
    expect(component.pending).toBeFalse();
    expect(component.errorMessage).toContain('too long');
  }));
});
