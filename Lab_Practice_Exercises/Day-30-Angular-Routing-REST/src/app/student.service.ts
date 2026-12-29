import {Injectable,inject} from '@angular/core';import {HttpClient} from '@angular/common/http';import {Student} from './data';
 @Injectable({providedIn:'root'}) export class StudentService{
 private http=inject(HttpClient);private base='http://localhost:8080/students';
 getStudents(){return this.http.get<Student[]>(this.base);}getStudentById(id:number){return this.http.get<Student>(this.base+'/'+id);}
 addStudent(s:Omit<Student,'studentId'>){return this.http.post<Student>(this.base,s);}
 updateStudent(id:number,s:Omit<Student,'studentId'>){return this.http.put<Student>(this.base+'/'+id,s);}
 deleteStudent(id:number){return this.http.delete<void>(this.base+'/'+id);}}
