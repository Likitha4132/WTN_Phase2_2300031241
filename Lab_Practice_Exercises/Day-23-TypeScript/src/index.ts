interface StudentInfo {studentId:number;studentName:string;department:string;marks:number;display():string;}
 class Person {name:string;constructor(name:string){this.name=name;}greet():string{return "Hello, "+this.name;}}
 class Student extends Person implements StudentInfo {
 studentId:number;studentName:string;department:string;marks:number;
 constructor(id:number,name:string,department:string,marks:number){super(name);this.studentId=id;this.studentName=name;this.department=department;this.marks=marks;}
 display():string{return `${this.studentId} | ${this.studentName} | ${this.department} | ${this.marks} | ${this.marks>=35?"Pass":"Fail"}`;}
 }
 const college:string="KL University"; const active:boolean=true; let total:number=0;
 const subjects:string[]=["Java","SQL","Web"]; const students:Student[]=[new Student(1,"Ananya Rao","ECE",85),new Student(2,"Ravi Kumar","CSE",92),new Student(3,"Meera Das","ECE",31)];
 function average(values:number[]):number{return values.reduce((sum,n)=>sum+n,0)/values.length;}
 console.log("College:",college,"Active:",active);console.log("Subjects:",subjects.join(", "));
 console.log("ID | Name | Department | Marks | Result");for(const s of students){console.log(s.display());total+=s.marks;}
 console.log("Inheritance:",students[0].greet());console.log("Total:",total,"Average:",average(students.map(s=>s.marks)).toFixed(2));
 console.log("Passed students:",students.filter(s=>s.marks>=35).length);
