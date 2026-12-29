import {Injectable,signal} from '@angular/core';import {students,Student} from './data';
 @Injectable({providedIn:'root'}) export class StudentService{
 private readonly data=signal<Student[]>(students.map(s=>({...s})));private seq=5;
 getStudents(){return this.data();}getStudentById(id:number){return this.data().find(s=>s.studentId===id);}
 addStudent(s:Omit<Student,'studentId'>){this.data.update(rows=>[...rows,{...s,studentId:++this.seq}]);}
 updateStudent(id:number,s:Omit<Student,'studentId'>){this.data.update(rows=>rows.map(r=>r.studentId===id?{...s,studentId:id}:r));}
 deleteStudent(id:number){this.data.update(rows=>rows.filter(s=>s.studentId!==id));}}
