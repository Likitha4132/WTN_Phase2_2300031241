/**
 * Run from _Verification_Tools after npm install and npx playwright install chromium.
 * node capture-frontends.mjs --install
 * Optional --day=18; use --install to install each app's dependencies automatically.
 * Start Day-04 backend separately before capturing integration days 22,30,31,32.
 */
import {chromium} from 'playwright';
import {spawn} from 'node:child_process';
import {readdir,mkdir,writeFile,access} from 'node:fs/promises';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
const root=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const requested=process.argv.find(a=>a.startsWith('--day='))?.split('=')[1];
const install=process.argv.includes('--install');
const npm=process.platform==='win32'?'npm.cmd':'npm';
const delay=ms=>new Promise(r=>setTimeout(r,ms));
function exec(cwd,args){return new Promise((resolve,reject)=>{const p=spawn(npm,args,{cwd,stdio:'inherit',shell:process.platform==='win32'});p.on('error',reject);p.on('exit',code=>code===0?resolve():reject(new Error('npm exited '+code)));});}
function start(cwd,args){const p=spawn(npm,args,{cwd,stdio:'inherit',shell:process.platform==='win32'});p.on('error',e=>console.error(e.message));return p;}
function stop(proc){if(!proc)return;if(process.platform==='win32')spawn('taskkill',['/PID',String(proc.pid),'/T','/F'],{stdio:'ignore'});else proc.kill();}
async function wait(url){for(let i=0;i<100;i++){try{const r=await fetch(url);if(r.ok)return;}catch{}await delay(1000)}throw new Error('Local server not ready: '+url);}
const dirs=(await readdir(root)).filter(n=>/^Day-\d\d-/.test(n)).sort();
const browser=await chromium.launch({headless:true});
try {
 for(const dir of dirs){
  const day=Number(dir.slice(4,6));if(!(day>=14&&day<=22||day>=24&&day<=32)||requested&&day!==Number(requested))continue;
  const folder=path.join(root,dir),output=path.join(folder,'screenshots','local-browser');
  let dev,nodeServer,page;
  try {
   if([22,30,31,32].includes(day)){const r=await fetch('http://localhost:8080/students').catch(()=>null);if(!r?.ok)throw new Error('Start the Day-04 Spring Boot backend on 8080 first.');}
   try{await access(path.join(folder,'node_modules'));}catch{if(!install)throw new Error('Dependencies missing; rerun with --install');await exec(folder,['install','--no-audit','--no-fund']);}
   if(day===21){nodeServer=start(folder,['run','server']);await wait('http://localhost:3001/students');}
   const url='http://localhost:'+(day<=22?5173:4200);dev=start(folder,day<=22?['run','dev']:['start']);await wait(url);
   await mkdir(output,{recursive:true});page=await browser.newPage({viewport:{width:1440,height:1000},deviceScaleFactor:1});const logs=[];
   page.on('console',msg=>logs.push(msg.text()));page.on('pageerror',e=>logs.push('PAGE ERROR '+e.message));page.on('dialog',d=>d.accept());
   await page.goto(url);await page.waitForSelector('h1',{timeout:30000});
   const shot=async name=>{await page.waitForTimeout(600);await page.screenshot({path:path.join(output,name+'.png'),fullPage:true});};
   const click=async name=>page.getByRole('button',{name,exact:true}).first().click();
   await shot('01-initial');
   if(day===15){await page.getByRole('button',{name:'View details'}).nth(1).click();await shot('02-student-details');}
   if(day===16){await click('+');await click('+');await shot('02-counter');await page.locator('input[type=number]').first().fill('95');await shot('03-marks-calculator');await page.getByPlaceholder('Name or department').fill('ECE');await shot('04-student-search');}
   if(day===17){await page.getByLabel('Student name').fill('Ananya Rao');await click('Focus input');await click('Submit');await click('Update value');await shot('02-event-and-lifecycle');await click('Unmount components');await shot('03-unmount-cleanup');}
   if(day===18){await click('Register student');await shot('02-validation');await page.getByLabel('Student name').fill('Ananya Rao');await page.getByLabel('Roll number').fill('2300031241');await page.getByLabel('Email').fill('ananya@example.test');await page.getByLabel('Department').selectOption('ECE');await page.getByLabel('Gender').selectOption('Female');await page.getByLabel('Optional note (uncontrolled)').fill('Student registration lab');await click('Register student');await shot('03-submitted-details');}
   if(day===19){await click('Next student');await shot('02-render-props-and-logger');}
   if(day===20){await page.getByRole('link',{name:'Student',exact:true}).click();await shot('02-protected-route');await click('Sign in as student');await shot('03-authenticated-dashboard');await page.getByRole('link',{name:'Courses'}).click();await shot('04-routing');}
   if(day===21){await page.getByRole('link',{name:'Students'}).click();await page.getByRole('link',{name:'Ananya Rao'}).click();await shot('02-nested-dynamic-route');await page.getByRole('link',{name:'Node server'}).click();await click('Get JSON from Node');await page.locator('pre').waitFor();await shot('03-node-http-json');}
   if(day===22){await page.getByLabel('Name',{exact:true}).fill('React Capture');await page.getByLabel('Email',{exact:true}).fill('react.'+Date.now()+'@example.test');await page.getByLabel('Marks',{exact:true}).fill('88');await click('Register student');await page.getByText('Student registered',{exact:true}).waitFor();await shot('02-registered');await page.getByPlaceholder('Search by name or department').fill('React Capture');await shot('03-search');await page.getByRole('row').filter({hasText:'React Capture'}).last().getByRole('button',{name:'Edit'}).click();await page.getByLabel('Marks',{exact:true}).fill('91');await click('Save changes');await page.getByText('Student updated',{exact:true}).waitFor();await shot('04-updated');await page.getByRole('row').filter({hasText:'React Capture'}).last().getByRole('button',{name:'Delete'}).click();await page.getByText('Student deleted',{exact:true}).waitFor();await shot('05-deleted');}
   if(day===25){await page.locator('input').first().fill('Updated Student');await page.locator('input[type=number]').fill('93');await shot('02-two-way-binding');await click('Toggle details');await shot('03-event-binding');}
   if(day===26){await page.locator('select').selectOption('ECE');await shot('02-department-filter');}
   if(day===27){await page.getByRole('button',{name:'Select student'}).nth(1).click();await shot('02-child-event-to-parent');}
   if(day===28){await page.locator('input').fill('Ravi');await shot('02-input-change');await click('Destroy child');await shot('03-destroy');}
   if(day===29){await page.locator('input[name=name]').fill('Angular Capture');await page.locator('input[name=email]').fill('angular@example.test');await page.locator('input[name=marks]').fill('95');await click('Save student');await shot('02-service-add');await page.getByRole('row').filter({hasText:'Angular Capture'}).getByRole('button',{name:'Edit'}).click();await page.locator('input[name=marks]').fill('90');await click('Save student');await shot('03-service-update');await page.getByRole('row').filter({hasText:'Angular Capture'}).getByRole('button',{name:'Delete'}).click();await shot('04-service-delete');}
   if(day===30){await page.getByRole('link',{name:'Add student'}).click();await page.locator('input[name=name]').fill('Angular Route');await page.locator('input[name=email]').fill('route.'+Date.now()+'@example.test');await page.locator('input[name=marks]').fill('82');await click('Add student');await page.getByRole('link',{name:'Angular Route'}).last().waitFor();await shot('02-rest-list');await page.getByRole('link',{name:'Angular Route'}).last().click();await shot('03-dynamic-detail');}
   if(day===31){await click('Submit template form');await click('Submit reactive form');await shot('02-validation-errors');await page.locator('input[name=name]').fill('Template Student');await page.locator('input[name=email]').fill('template.'+Date.now()+'@example.test');await page.locator('input[name=roll]').fill('2300031241');await page.locator('input[name=marks]').fill('86');await click('Submit template form');await page.getByText('Student saved by Spring Boot',{exact:true}).waitFor();await shot('03-template-submit');await page.locator('input[formcontrolname=studentName]').fill('Reactive Student');await page.locator('input[formcontrolname=email]').fill('reactive.'+Date.now()+'@example.test');await page.locator('input[formcontrolname=rollNumber]').fill('2300031241');await page.locator('input[formcontrolname=marks]').fill('89');await click('Submit reactive form');await page.getByText('Reactive Student',{exact:false}).last().waitFor();await shot('04-reactive-submit');}
   if(day===32){await click('Register student');await page.locator('input[name=name]').fill('Material Capture');await page.locator('input[name=email]').fill('material.'+Date.now()+'@example.test');await page.locator('input[name=marks]').fill('88');await shot('02-registration-dialog');await click('Save');await page.getByText('Student created',{exact:true}).waitFor();await page.getByPlaceholder('Name, ID or department').fill('Material Capture');await shot('03-material-table');await page.getByRole('row').filter({hasText:'Material Capture'}).getByRole('button',{name:'Edit'}).click();await page.locator('input[name=marks]').fill('95');await click('Save');await page.getByText('Student updated',{exact:true}).waitFor();await shot('04-update');await page.getByRole('row').filter({hasText:'Material Capture'}).getByRole('button',{name:'Delete'}).click();await page.getByText('Student deleted',{exact:true}).waitFor();await shot('05-delete');}
   await writeFile(path.join(output,'console.txt'),logs.join('\n'));
   console.log('Captured:',dir);
  }catch(e){console.error('NOT COMPLETE:',dir,e.message);if(page){await writeFile(path.join(output,'capture-error.txt'),e.stack||e.message).catch(()=>{});}}
  finally{if(page)await page.close();stop(dev);stop(nodeServer);await delay(1500);}
 }
}finally{await browser.close();}
