import { Component, OnInit, Output, EventEmitter } from '@angular/core';
import {MatIconModule} from '@angular/material/icon';
import {MatButtonModule} from '@angular/material/button';
import {MatToolbarModule} from '@angular/material/toolbar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Router, RouterLink } from '@angular/router';
import { LoginService } from '../../services/login.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [MatToolbarModule,MatIconModule,MatButtonModule,MatTooltipModule,RouterLink,CommonModule],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css'
})
export class NavbarComponent implements OnInit{
  
  constructor(public login:LoginService,private route:Router){
  }

  @Output() toggleSidebarEvent = new EventEmitter<void>();
  showMenu = true;
  isLoggedIn=false;
  user=null;
  dashboardLink = '/';
  profileLink = '';

  ngOnInit():void{
      this.showMenu = this.route.url.startsWith('/adminDashboard') || this.route.url.startsWith('/userDashboard');
      this.isLoggedIn=this.login.isUserLoggedIn();
      this.user=this.login.getUser();
      const isAdmin = this.route.url.startsWith('/adminDashboard');
      this.dashboardLink = isAdmin ? '/adminDashboard' : '/userDashboard/0';
      this.profileLink = isAdmin ? '/adminDashboard/profile' : '';
     
  }


  public logout(){
    this.login.logout();
    this.isLoggedIn=false;
    this.user=null;
    this.route.navigate(['login']);
  }
  toggleSidebar() {
    this.toggleSidebarEvent.emit();
  }
}
