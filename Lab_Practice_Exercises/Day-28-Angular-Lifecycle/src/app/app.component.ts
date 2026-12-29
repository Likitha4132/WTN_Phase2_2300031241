import {Component,OnInit,Input,Output,EventEmitter,OnChanges,SimpleChanges,OnDestroy,DoCheck,AfterContentInit,AfterContentChecked,AfterViewInit,AfterViewChecked,Inject,ViewChild,inject} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule,ReactiveFormsModule,FormBuilder,Validators} from '@angular/forms';
import {RouterLink,RouterOutlet,ActivatedRoute,Router} from '@angular/router';
import {HeaderComponent,FooterComponent,HomeComponent,StudentComponent} from './components';
import {students,Student} from './data';

 @Component({selector:'app-lifecycle-child',standalone:true,template:`<section><h2>Lifecycle child</h2><p>Input: {{name}}</p><p>Records loaded: {{recordCount}}</p><p>Ticks: {{ticks}}</p><ng-content/></section>`})
 export class LifecycleChild implements OnChanges,OnInit,DoCheck,AfterContentInit,AfterContentChecked,AfterViewInit,AfterViewChecked,OnDestroy{
 @Input() name='';recordCount=0;ticks=0;private timer:ReturnType<typeof setInterval>|undefined;
 ngOnChanges(changes:SimpleChanges){console.log('ngOnChanges',changes);}
 ngOnInit(){this.recordCount=students.length;this.timer=setInterval(()=>this.ticks++,1000);console.log('ngOnInit: loaded '+this.recordCount);}
 ngDoCheck(){console.log('ngDoCheck');}
 ngAfterContentInit(){console.log('ngAfterContentInit');}
 ngAfterContentChecked(){console.log('ngAfterContentChecked');}
 ngAfterViewInit(){console.log('ngAfterViewInit');}
 ngAfterViewChecked(){console.log('ngAfterViewChecked');}
 ngOnDestroy(){if(this.timer!==undefined)clearInterval(this.timer);console.log('ngOnDestroy: timer cleaned up');}}
 @Component({selector:'app-root',standalone:true,imports:[FormsModule,HeaderComponent,FooterComponent,LifecycleChild],template:`<app-header/><main><h1>Angular lifecycle</h1><p class="sub">Open browser developer tools Console to observe actual lifecycle hooks.</p><section><label>Input name<input [(ngModel)]="name"/></label><button (click)="show=!show">{{show?'Destroy':'Create'}} child</button></section>@if(show){<app-lifecycle-child [name]="name"><p>Projected content</p></app-lifecycle-child>}@else{<section>Child removed. Its interval was cleared in ngOnDestroy.</section>}</main><app-footer/>`})
 export class AppComponent{name='Ananya';show=true;}
