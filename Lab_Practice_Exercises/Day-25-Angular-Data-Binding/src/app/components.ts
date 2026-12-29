import {Component,Input} from '@angular/core';
 @Component({selector:'app-header',standalone:true,template:`<header><div><strong>Student Management</strong><div><small>WTN Phase 2 · 2300031241</small></div></div><small>Angular Lab</small></header>`}) export class HeaderComponent{}
 @Component({selector:'app-footer',standalone:true,template:'<footer>Wipro TalentNext · Angular Lab Practice</footer>'}) export class FooterComponent{}
 @Component({selector:'app-home',standalone:true,template:'<section><h2>Home</h2><p>Welcome to the Angular Student Management application.</p></section>'}) export class HomeComponent{}
 @Component({selector:'app-student',standalone:true,template:'<section><h2>Student</h2><p>Ananya Rao · ECE · 85 marks</p></section>'}) export class StudentComponent{}
