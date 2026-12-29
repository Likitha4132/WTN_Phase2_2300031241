import {Component,OnInit,Input,Output,EventEmitter,OnChanges,SimpleChanges,OnDestroy,DoCheck,AfterContentInit,AfterContentChecked,AfterViewInit,AfterViewChecked,Inject,ViewChild,inject} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule,ReactiveFormsModule,FormBuilder,Validators} from '@angular/forms';
import {RouterLink,RouterOutlet,ActivatedRoute,Router} from '@angular/router';
import {HeaderComponent,FooterComponent,HomeComponent,StudentComponent} from './components';
import {students,Student} from './data';

 @Component({selector:'app-root',standalone:true,imports:[CommonModule,FormsModule,HeaderComponent,FooterComponent],template:`<app-header/><main><h1>Student profile</h1><p class="sub">Interpolation, property binding, event binding and ngModel.</p><section><h2>Student profile</h2><p>Student: {{student.studentName}} (interpolation)</p><p>Department: {{student.department}}</p><p class="score">{{student.marks}} / 100</p><label>Name (two-way)<input [(ngModel)]="student.studentName" [placeholder]="namePlaceholder"/></label><label>Marks<input type="number" [min]="0" [max]="100" [(ngModel)]="student.marks"/></label><div class="row"><button (click)="toggle()">Toggle details</button><button class="secondary" (click)="reset()">Reset profile</button></div>@if(showDetails){<p>Student ID: {{student.studentId}} · {{student.email}}</p>}<p class="muted" [title]="student.email">Property-bound email tooltip</p></section></main><app-footer/>`})
 export class AppComponent{student={...students[0]};showDetails=true;namePlaceholder="Enter student name";toggle(){this.showDetails=!this.showDetails;}reset(){this.student={...students[0]};}}
