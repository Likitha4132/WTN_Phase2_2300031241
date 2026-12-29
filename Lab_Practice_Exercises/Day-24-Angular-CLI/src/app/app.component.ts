import {Component,OnInit,Input,Output,EventEmitter,OnChanges,SimpleChanges,OnDestroy,DoCheck,AfterContentInit,AfterContentChecked,AfterViewInit,AfterViewChecked,Inject,ViewChild,inject} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule,ReactiveFormsModule,FormBuilder,Validators} from '@angular/forms';
import {RouterLink,RouterOutlet,ActivatedRoute,Router} from '@angular/router';
import {HeaderComponent,FooterComponent,HomeComponent,StudentComponent} from './components';
import {students,Student} from './data';

 @Component({selector:'app-root',standalone:true,imports:[HeaderComponent,FooterComponent,HomeComponent,StudentComponent],template:`<app-header/><main><h1>Angular project setup</h1><p class="sub">Header, Home, Student and Footer standalone components.</p><app-home/><app-student/><section><h2>Project structure</h2><p>src/app · angular.json · package.json · src/main.ts · public/assets</p></section></main><app-footer/>`})
 export class AppComponent{}
