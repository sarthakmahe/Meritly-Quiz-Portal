import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { LoginService } from './login.service';
import baseUrl from './helper';

describe('LoginService', () => {
  let service: LoginService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(LoginService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('sends only the trimmed username and password to the login endpoint', () => {
    const loginDetails = {
      username: '  student ',
      password: 'secret',
      loginAs: 'STUDENT'
    };
    service.tokenGeneration(loginDetails).subscribe();

    const request = httpTestingController.expectOne(`${baseUrl}/auth/login`);
    expect(request.request.body).toEqual({ username: 'student', password: 'secret' });
    request.flush({ token: 'test-token' });
  });
});
