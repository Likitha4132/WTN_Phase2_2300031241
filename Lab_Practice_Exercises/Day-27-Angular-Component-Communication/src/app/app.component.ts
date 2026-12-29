import {Component,OnInit,Input,Output,EventEmitter,OnChanges,SimpleChanges,OnDestroy,DoCheck,AfterContentInit,AfterContentChecked,AfterViewInit,AfterViewChecked,Inject,ViewChild,inject} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule,ReactiveFormsModule,FormBuilder,Validators} from '@angular/forms';
import {RouterLink,RouterOutlet,ActivatedRoute,Router} from '@angular/router';
import {HeaderComponent,FooterComponent,HomeComponent,StudentComponent} from './components';
import {students,Student} from './data';

 @Component({selector:'app-student-card',standalone:true,template:`<article class="card"><span class="badge">{{student.department}}</span><h3>{{student.studentName}}</h3><div class="score">{{student.marks}}</div><button (click)="selected.emit(student)">Select student</button></article>`})
 export class StudentCardComponent{@Input({required:true}) student!:Student;@Output() selected=new EventEmitter<Student>();}
 @Component({selector:'app-child',standalone:true,imports:[StudentCardComponent],template:`<app-student-card [student]="student" (selected)="studentSelected.emit($event)"/>`})
 export class ChildComponent{@Input({required:true}) student!:Student;@Output() studentSelected=new EventEmitter<Student>();}
 @Component({selector:'app-root',standalone:true,imports:[HeaderComponent,FooterComponent,ChildComponent],template:`<app-header/><main><h1>Parent–child communication</h1><p class="sub">Parent passes input; child emits selected student.</p><div class="grid">@for(s of list;track s.studentId){<app-child [student]="s" (studentSelected)="selected=$event"/>}</div><section><h2>Selected student</h2>@if(selected){<p>{{selected.studentName}} · {{selected.email}}</p>}@else{<p>Select a student card.</p>}</section></main><app-footer/>`})
 export class ParentComponent{list=students;selected:Student|null=null;}
 export {ParentComponent as AppComponent};
