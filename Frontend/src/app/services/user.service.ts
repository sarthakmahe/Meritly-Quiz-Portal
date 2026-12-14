import { Injectable } from '@angular/core';
import baseUrl from './helper';
import { Observable } from 'rxjs';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { LoginService } from './login.service';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  constructor(private http:HttpClient, private login:LoginService) { }

  public addUser(user:any):Observable<any>{
    return this.http.post(`${baseUrl}/user/`,user);
  }

  public addAdmin(user:any):Observable<any>{
    return this.http.post(`${baseUrl}/user/admin`,user,{
      headers:{Authorization:`Bearer ${this.login.getToken()}`}
    });
  }
}
