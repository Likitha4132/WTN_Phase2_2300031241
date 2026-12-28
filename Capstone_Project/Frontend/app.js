"use strict";
const $ = (q, r=document) => r.querySelector(q);
const app=$("#app"), dialog=$("#dialog"), content=$("#dialog-content");
const esc = value => String(value ?? "").replace(/[&<>"']/g, c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
const rupees = n => new Intl.NumberFormat("en-IN",{style:"currency",currency:"INR",maximumFractionDigits:0}).format(Number(n)||0);
const indiaDate = offset => new Intl.DateTimeFormat("en-CA",{timeZone:"Asia/Kolkata",year:"numeric",month:"2-digit",day:"2-digit"}).format(new Date(Date.now()+offset*86400000));
const dateLabel = date => new Intl.DateTimeFormat("en-IN",{dateStyle:"medium",timeZone:"UTC"}).format(new Date(date+"T00:00:00Z"));
const stamp = value => new Date(value).toLocaleString("en-IN",{timeZone:"Asia/Kolkata",dateStyle:"medium",timeStyle:"short"});
const duration = mins => Math.floor(mins/60)+"h "+(mins%60?mins%60+"m":"");
let session;
try{session=JSON.parse(sessionStorage.getItem("busrise-session"))||null;}catch{session=null;}
const state={view:"home",session,search:{from:"Vijayawada",to:"Hyderabad",date:indiaDate(1)},routes:[],trips:[],sort:"departure",loading:false,seating:null,afterAuth:null,profile:null,admin:null};
let toastTimer;
function toast(message,error=false){
  const el=$("#toast");el.textContent=message;el.className="show"+(error?" error":"");clearTimeout(toastTimer);toastTimer=setTimeout(()=>{el.className="";},4200);
}
async function api(path,method="GET",body){
  const headers={};
  if(state.session) headers.Authorization="Bearer "+state.session.token;
  if(body!==undefined) headers["Content-Type"]="application/json";
  const res=await fetch("/api"+path,{method,headers,body:body===undefined?undefined:JSON.stringify(body)});
  if(!res.ok){let message="Request failed ("+res.status+").";try{message=(await res.json()).message||message;}catch{}throw Object.assign(new Error(message),{status:res.status});}
  if(res.headers.get("content-type")?.includes("application/pdf"))return res.blob();
  return res.json();
}
function setSession(s){state.session=s;state.profile=null;if(s)sessionStorage.setItem("busrise-session",JSON.stringify(s));else sessionStorage.removeItem("busrise-session");renderNav();}
function renderNav(){
  const items=[["home","Search buses"],["bookings","My bookings"],["notifications","Notifications"]];
  if(state.session?.user.role==="ADMIN")items.push(["admin","Admin"]);
  $("#nav-links").innerHTML=items.map(([key,label])=>`<button class="nav-link ${state.view===key?"active":""}" data-action="${key}">${label}</button>`).join("");
  $("#account-action").innerHTML=state.session?`<button class="btn secondary small" data-action="profile">${esc(state.session.user.name.split(" ")[0])} ▾</button>`:`<button class="btn small" data-action="login">Sign in</button>`;
}
const empty=(title,detail,action="")=>`<div class="empty"><h3>${esc(title)}</h3><p>${esc(detail)}</p>${action}</div>`;
function cityOptions(){return [...new Set(state.routes.flatMap(r=>[r.from,r.to]))].sort().map(c=>`<option value="${esc(c)}"></option>`).join("");}
function renderHome(){
  renderNav();app.innerHTML=`
  <section class="hero"><div class="wrap hero-inner"><div class="hero-text"><h1>Go places with <em>confidence.</em></h1><p>Find a bus, choose your seat, and book your journey in minutes.</p></div><div class="hero-art" aria-hidden="true"><div class="art-route"></div><div class="route-dot"></div><div class="route-dot end"></div><div class="art-bus"><div class="windows"><i></i><i></i><i></i><i></i></div></div></div></div></section>
  <div class="wrap search-section"><div class="search-box"><form id="search-form" class="search-form">
    <div class="field"><label for="from">From</label><input id="from" name="from" list="cities" placeholder="Origin city" required value="${esc(state.search.from)}"></div>
    <button class="swap" type="button" data-action="swap" title="Swap cities" aria-label="Swap origin and destination">⇄</button>
    <div class="field"><label for="to">To</label><input id="to" name="to" list="cities" placeholder="Destination city" required value="${esc(state.search.to)}"></div>
    <datalist id="cities">${cityOptions()}</datalist>
    <div class="field date-field"><label for="date">Journey date</label><input id="date" name="date" type="date" min="${indiaDate(0)}" max="${indiaDate(180)}" required value="${esc(state.search.date)}"></div>
    <button class="btn" type="submit">Search buses <span aria-hidden="true">→</span></button>
  </form></div></div>
  <section class="wrap section"><div class="section-head"><div><h2 id="results-heading">${esc(state.search.from)} → ${esc(state.search.to)}</h2><p id="results-caption"></p></div><select class="filter" id="sort" aria-label="Sort buses"><option value="departure">Departure</option><option value="price">Lowest price</option><option value="duration">Shortest trip</option></select></div>
  <div class="result-layout"><div id="results" class="trip-list"></div><aside class="side-card"><h3>Travel made simple</h3><div class="side-item"><span class="feature-icon">✓</span><div><strong>Instant confirmation</strong><span>Get a downloadable e-ticket after payment.</span></div></div><div class="side-item"><span class="feature-icon">▤</span><div><strong>Choose your own seat</strong><span>View available seats before booking.</span></div></div><div class="side-item"><span class="feature-icon">↺</span><div><strong>Easy cancellation</strong><span>Manage bookings and refunds in one place.</span></div></div><div class="demo-note">This is an academic demo. Payments and refunds are simulated.</div></aside></div></section>`;
  $("#sort").value=state.sort;renderResults();
}
function renderResults(){
  const results=$("#results");if(!results)return;
  $("#results-heading").textContent=state.search.from+" → "+state.search.to;
  $("#results-caption").textContent=dateLabel(state.search.date)+(state.loading?" · Searching…":` · ${state.trips.length} bus${state.trips.length===1?"":"es"} available`);
  if(state.loading){results.innerHTML='<div class="loading">Finding buses for your journey…</div>';return;}
  const sorted=[...state.trips].sort((a,b)=>state.sort==="price"?a.price-b.price:state.sort==="duration"?a.durationMinutes-b.durationMinutes:a.departure.localeCompare(b.departure));
  results.innerHTML=sorted.length?sorted.map(t=>`<article class="trip-card"><div><h3 class="operator">${esc(t.operator)}</h3><span class="badge ${t.type.startsWith("Non")?"neutral":""}">${esc(t.type)}</span><div class="amenities">${esc(t.amenities)}</div></div>
  <div class="times"><div class="time"><strong>${esc(t.departure)}</strong><small>${esc(t.from)}</small></div><div class="duration"><span>${duration(t.durationMinutes)}</span><div class="duration-line"><i class="dot"></i></div><span>Direct</span></div><div class="time"><strong>${esc(t.arrival)}${t.arrivalDate!==t.date?'<sup style="font-size:10px">+1</sup>':""}</strong><small>${esc(t.to)}</small></div></div>
  <div class="price-area"><div class="meta">per seat</div><div class="price">${rupees(t.price)}</div><div class="available">${t.availableSeats} seats left</div><button class="btn small" data-action="seats" data-id="${esc(t.id)}" ${t.availableSeats===0?"disabled":""}>${t.availableSeats===0?"Sold out":"Select seats"}</button></div></article>`).join(""):empty("No buses found","Try another route or travel date.");
}
async function search(){
  state.loading=true;state.trips=[];renderResults();
  try{const q=new URLSearchParams(state.search);state.trips=(await api("/search?"+q)).trips;}catch(e){toast(e.message,true);}finally{state.loading=false;renderResults();}
}
async function home(refresh=false){state.view="home";renderHome();if(refresh||!state.trips.length){await search();}}
function modal(html,narrow=false){content.innerHTML=`<div class="modal-inner ${narrow?"narrow":""}">${html}</div>`;if(!dialog.open)dialog.showModal();}
const modalHead=(title,description="")=>`<div class="modal-head"><div><h2 id="dialog-title">${esc(title)}</h2>${description?`<p>${esc(description)}</p>`:""}</div><button type="button" class="close" data-action="close" aria-label="Close">×</button></div>`;
function closeModal(){dialog.close();state.afterAuth=null;}
function auth(mode="login",callback=null){
  if(callback)state.afterAuth=callback;
  modal(modalHead(mode==="register"?"Create your account":"Welcome back",mode==="register"?"Register to manage your reservations.":"Sign in to book and manage tickets.")+`
  <div class="auth-tabs"><button class="btn ${mode==="login"?"":"secondary"}" data-action="login-tab">Sign in</button><button class="btn ${mode==="register"?"":"secondary"}" data-action="register-tab">Register</button></div>
  <form id="auth-form" class="stack-form" data-mode="${mode}">
  ${mode==="register"?'<div class="field"><label for="name">Full name</label><input id="name" name="name" required maxlength="80" autocomplete="name" placeholder="Your full name"></div>':""}
  <div class="field"><label for="email">Email address</label><input id="email" name="email" type="email" required autocomplete="email" placeholder="name@example.com"></div>
  <div class="field"><label for="password">Password</label><input id="password" name="password" type="password" required minlength="8" maxlength="100" autocomplete="${mode==="login"?"current-password":"new-password"}" placeholder="At least 8 characters"></div>
  <button class="btn" type="submit">${mode==="login"?"Sign in":"Create account"}</button>
  </form><div class="demo-buttons"><button class="btn secondary small" data-action="demo-passenger">Demo passenger</button><button class="btn secondary small" data-action="demo-admin">Demo administrator</button></div><p class="form-note">Demo accounts are provided for project testing.</p>`,true);
}
async function login(body,mode="login"){
  const s=await api("/auth/"+mode,"POST",body);setSession(s);
  const callback=state.afterAuth;closeModal();toast("Welcome, "+s.user.name+"!");
  if(callback)await callback();else if(s.user.role==="ADMIN")await admin();
}
async function openSeats(tripId,preserve=[]){
  const data=await api("/bookings/seats/"+encodeURIComponent(tripId));const t=data.trip;
  state.seating={trip:t,occupied:new Set(data.occupiedSeats),selected:new Set(preserve.filter(n=>!data.occupiedSeats.includes(n))),requestId:crypto.randomUUID?crypto.randomUUID():Date.now().toString()+Math.random()};
  if(state.session&&!state.profile){try{state.profile=await api("/passengers/me");}catch{}}
  modal(modalHead(t.operator,t.from+" → "+t.to+" · "+dateLabel(t.date)+" · "+t.departure)+`
    <div class="seat-layout"><div class="seat-panel"><div class="legend"><span><i></i> Available</span><span><i class="selected"></i> Selected</span><span><i class="taken"></i> Booked</span></div><div class="coach"><div class="coach-front"><span>FRONT / ENTRY</span><span class="wheel" aria-label="Driver">◉</span></div><div class="seat-grid" id="seat-grid"></div></div></div>
    <div class="checkout"><h3>Booking summary</h3><div class="summary-line"><span>Seat numbers</span><strong id="chosen-seats">—</strong></div><div class="summary-line"><span>Fare per seat</span><strong>${rupees(t.price)}</strong></div><div class="total-line"><span>Total fare</span><strong id="total-fare">${rupees(0)}</strong></div>
    ${state.session?`<form id="checkout-form" class="stack-form"><div class="field"><label for="passenger-name">Passenger name</label><input id="passenger-name" name="passengerName" required maxlength="80" value="${esc(state.profile?.name||state.session.user.name)}"></div><div class="field"><label for="phone">Contact number</label><input id="phone" name="phone" type="tel" required maxlength="20" placeholder="10-digit mobile number" value="${esc(state.profile?.phone||"")}"></div><div class="field"><label for="method">Payment method</label><select id="method" name="method"><option value="UPI">UPI (demo)</option><option value="CARD">Credit / debit card (demo)</option><option value="NET_BANKING">Net banking (demo)</option><option value="DEMO_DECLINE">Test payment failure</option></select></div><div class="demo-note">Simulated payment — no real money or banking details required. Full demo refund before departure.</div><button class="btn" id="book-button" disabled type="submit">Confirm and pay</button></form>`:`<p class="form-note">Choose up to six seats, then sign in to complete the booking.</p><button class="btn" id="sign-to-book" data-action="seat-login" style="width:100%;margin-top:15px">Sign in to continue</button>`}
    </div></div>`);
  updateSeats();
}
function updateSeats(){
  const s=state.seating;if(!s||!$("#seat-grid"))return;
  let html="";
  for(let n=1;n<=s.trip.seatCount;n++){
    if((n-1)%4===2)html+="<span aria-hidden='true'></span>";
    html+=`<button type="button" class="seat ${s.selected.has(n)?"selected":""}" ${s.occupied.has(n)?"disabled":""} data-action="seat-toggle" data-id="${n}" aria-label="Seat ${n}${s.occupied.has(n)?", booked":""}" aria-pressed="${s.selected.has(n)}">${n}</button>`;
  }
  $("#seat-grid").innerHTML=html;const selected=[...s.selected].sort((a,b)=>a-b);
  $("#chosen-seats").textContent=selected.join(", ")||"—";$("#total-fare").textContent=rupees(s.selected.size*s.trip.price);
  if($("#book-button")){$("#book-button").disabled=!selected.length;$("#book-button").textContent="Confirm and pay "+rupees(s.selected.size*s.trip.price);}
}
function confirmBooking(b){
  const ok=b.status==="CONFIRMED";
  modal(`<div class="modal-head"><span></span><button class="close" data-action="close" aria-label="Close">×</button></div><div class="success-content"><div class="success-mark">${ok?"✓":"!"}</div><h2 id="dialog-title">${ok?"Booking confirmed":"Payment was declined"}</h2><p>${ok?"Your seats are reserved. Your e-ticket is ready.":"No money was charged. Your seats are available again."}</p><p><strong>Booking ID: ${esc(b.id)}</strong><br>${esc(b.trip.from)} → ${esc(b.trip.to)} · Seat ${esc(b.seats.join(", "))}</p>${ok?`<button class="btn" data-action="download" data-id="${esc(b.id)}">Download e-ticket</button>`:""}<button class="btn secondary" data-action="bookings">My bookings</button></div>`,true);
}
async function download(id){
  const blob=await api("/bookings/"+encodeURIComponent(id)+"/ticket"),url=URL.createObjectURL(blob);
  const a=document.createElement("a");a.href=url;a.download=id+".pdf";a.click();setTimeout(()=>URL.revokeObjectURL(url),1000);toast("E-ticket downloaded.");
}
const requireLogin=async callback=>{if(!state.session){auth("login",callback);return false;}return true;};
async function bookings(){
  if(!await requireLogin(bookings))return;closeModal();state.view="bookings";renderNav();
  app.innerHTML='<div class="wrap page"><div class="page-title"><div><h1>My bookings</h1><p>View journeys, download tickets and manage reservations.</p></div><button class="btn secondary" data-action="home">Book a trip</button></div><div id="booking-list" class="loading">Loading bookings…</div></div>';
  const list=(await api("/bookings")).bookings;
  if(state.view!=="bookings")return;
  const el=$("#booking-list");el.className="booking-list";el.innerHTML=list.length?list.map(b=>{
    const t=b.trip,status=b.status,cls=status==="CANCELLED"||status==="PAYMENT_FAILED"?"cancelled":status.includes("PENDING")?"pending":"";
    return `<article class="booking-card"><div><span class="badge ${cls}">${esc(status.replaceAll("_"," "))}</span><h3>${esc(t.from)} → ${esc(t.to)}</h3><p>${dateLabel(t.date)} · ${esc(t.departure)} · ${esc(t.operator)}</p><p>Booking ID: <strong>${esc(b.id)}</strong></p></div><div><p>Passenger: <strong>${esc(b.passengerName)}</strong></p><p>Seats: <strong>${esc(b.seats.join(", "))}</strong></p><p>Amount: <strong>${rupees(b.amount)}</strong></p>${status==="CANCELLED"?`<p>Refunded: <strong>${rupees(b.refundAmount)}</strong></p>`:""}</div><div class="booking-actions">${status==="CONFIRMED"?`<button class="btn small" data-action="download" data-id="${esc(b.id)}">Download e-ticket</button><button class="btn danger small" data-action="cancel" data-id="${esc(b.id)}">Cancel booking</button>`:status==="PAYMENT_PENDING"?`<button class="btn small" data-action="retry" data-id="${esc(b.id)}">Retry payment</button>`:status==="REFUND_PENDING"?`<button class="btn small" data-action="cancel" data-id="${esc(b.id)}">Retry refund</button>`:""}</div></article>`;
  }).join(""):empty("No bookings yet","Your upcoming and past bookings will appear here.",'<button class="btn" data-action="home">Find a bus</button>');
}
async function notifications(){
  if(!await requireLogin(notifications))return;closeModal();state.view="notifications";renderNav();
  app.innerHTML='<div class="wrap page"><div class="page-title"><div><h1>Notifications</h1><p>Booking confirmations and refund updates.</p></div></div><div id="notification-list" class="loading">Loading notifications…</div></div>';
  const list=(await api("/notifications")).notifications;
  if(state.view!=="notifications")return;$("#notification-list").className="";
  $("#notification-list").innerHTML=list.length?list.map(n=>`<article class="notification"><h3>${esc(n.title)}</h3><p>${esc(n.message)}</p><time>${stamp(n.createdAt)}</time></article>`).join(""):empty("You're all caught up","New booking updates will appear here.");
}
async function profile(){
  if(!await requireLogin(profile))return;state.profile=await api("/passengers/me");
  modal(modalHead("Your profile","Manage your passenger details.")+`<form id="profile-form" class="stack-form"><div class="field"><label for="profile-name">Full name</label><input id="profile-name" name="name" value="${esc(state.profile.name)}" required maxlength="80"></div><div class="field"><label for="profile-email">Email</label><input id="profile-email" value="${esc(state.profile.email)}" disabled></div><div class="field"><label for="profile-phone">Phone</label><input id="profile-phone" name="phone" type="tel" value="${esc(state.profile.phone)}" maxlength="20"></div><button class="btn" type="submit">Save profile</button><button class="btn secondary" type="button" data-action="logout">Sign out</button></form>`,true);
}
async function admin(){
  if(state.session?.user.role!=="ADMIN"){toast("Administrator access is required.",true);return;}
  closeModal();state.view="admin";renderNav();
  app.innerHTML='<div class="wrap page"><div class="page-title"><div><h1>Operations dashboard</h1><p>Manage buses, operators, routes and daily schedules.</p></div></div><div class="loading">Loading operations data…</div></div>';
  const [b,r,s]=await Promise.all([api("/admin/buses"),api("/admin/routes"),api("/admin/schedules")]);
  state.admin={buses:b.buses,routes:r.routes,schedules:s.schedules};
  if(state.view!=="admin")return;renderAdmin();
}
const statusTag=active=>`<span class="badge ${active?"":"neutral"}">${active?"Active":"Inactive"}</span>`;
const fld=(label,name,placeholder="",type="text",value="",attrs="")=>`<div class="field"><label for="admin-${name}">${label}</label><input id="admin-${name}" name="${name}" type="${type}" placeholder="${esc(placeholder)}" value="${esc(value)}" ${attrs}></div>`;
function renderAdmin(){
  const {buses,routes,schedules}=state.admin,routeBy=id=>routes.find(r=>r.id===id),busBy=id=>buses.find(b=>b.id===id);
  app.innerHTML=`<div class="wrap page"><div class="page-title"><div><h1>Operations dashboard</h1><p>Manage buses, operators, routes and daily schedules.</p></div></div><div class="admin-grid">
  <section class="admin-card"><h2>Buses & operators</h2><div class="admin-list">${buses.map(b=>`<div class="admin-row"><div><strong>${esc(b.operator)}</strong>${esc(b.busNumber)} · ${b.seatCount} seats · ${statusTag(b.active)}</div><button class="btn secondary small" data-action="edit-bus" data-id="${esc(b.id)}">Edit</button></div>`).join("")}</div>
  <form id="bus-form" class="stack-form admin-form"><h3>Add a bus</h3>${fld("Operator","operator","Travel operator","text","","required maxlength='100'")}${fld("Bus registration","busNumber","AP 16 TA 1234","text","","required maxlength='25'")}
  <div class="two-fields"><div class="field"><label for="bus-type">Bus type</label><select id="bus-type" name="type"><option>AC Seater</option><option>AC Sleeper</option><option>Non AC Seater</option></select></div>${fld("Seat count","seatCount","40","number","40","required min='12' max='60'")}</div>
  ${fld("Amenities","amenities","Charging point, blankets")}<button class="btn" type="submit">Add bus</button></form></section>
  <section class="admin-card"><h2>Routes</h2><div class="admin-list">${routes.map(r=>`<div class="admin-row"><div><strong>${esc(r.from)} → ${esc(r.to)}</strong>${r.distanceKm} km · ${statusTag(r.active)}</div><button class="btn secondary small" data-action="toggle-route" data-id="${esc(r.id)}" data-active="${r.active}">${r.active?"Deactivate":"Activate"}</button></div>`).join("")}</div>
  <form id="route-form" class="stack-form admin-form"><h3>Add a route</h3>${fld("Origin city","from","Vijayawada","text","","required maxlength='80'")}${fld("Destination city","to","Hyderabad","text","","required maxlength='80'")}${fld("Distance (km)","distanceKm","275","number","","required min='1' max='5000'")}<button class="btn" type="submit">Add route</button></form></section>
  <section class="admin-card full"><h2>Daily schedules</h2><div class="admin-list">${schedules.map(s=>{const r=routeBy(s.routeId),b=busBy(s.busId);return `<div class="admin-row"><div><strong>${esc(r?.from)} → ${esc(r?.to)} · ${esc(b?.operator)}</strong>${esc(s.departure)} – ${esc(s.arrival)} · ${rupees(s.price)} · ${statusTag(s.active)}</div><button class="btn secondary small" data-action="toggle-schedule" data-id="${esc(s.id)}" data-active="${s.active}">${s.active?"Deactivate":"Activate"}</button></div>`;}).join("")}</div>
  <form id="schedule-form" class="stack-form admin-form"><h3>Add a daily schedule</h3><div class="two-fields"><div class="field"><label for="schedule-route">Route</label><select id="schedule-route" name="routeId" required>${routes.filter(r=>r.active).map(r=>`<option value="${esc(r.id)}">${esc(r.from)} → ${esc(r.to)}</option>`).join("")}</select></div><div class="field"><label for="schedule-bus">Bus</label><select id="schedule-bus" name="busId" required>${buses.filter(b=>b.active).map(b=>`<option value="${esc(b.id)}">${esc(b.operator)} · ${esc(b.busNumber)}</option>`).join("")}</select></div></div><div class="two-fields">${fld("Departure","departure","","time","","required")}${fld("Arrival","arrival","","time","","required")}</div>${fld("Fare (₹)","price","650","number","","required min='1' max='50000'")}<button class="btn" type="submit">Add schedule</button></form></section></div></div>`;
}
function editBus(id){
  const b=state.admin.buses.find(b=>b.id===id);
  modal(modalHead("Edit bus",b.busNumber)+`<form class="stack-form" id="edit-bus-form" data-id="${esc(id)}">${fld("Operator","operator","","text",b.operator,"required maxlength='100'")}${fld("Bus registration","busNumber","","text",b.busNumber,"required maxlength='25'")}<div class="field"><label for="edit-type">Type</label><select id="edit-type" name="type">${["AC Seater","AC Sleeper","Non AC Seater"].map(t=>`<option ${t===b.type?"selected":""}>${t}</option>`).join("")}</select></div>${fld("Amenities","amenities","","text",b.amenities)}<div class="field"><label for="active">Availability status</label><select id="active" name="active"><option value="true" ${b.active?"selected":""}>Active</option><option value="false" ${!b.active?"selected":""}>Inactive</option></select></div><p class="form-note">Capacity is fixed once a bus is created to protect existing reservations.</p><button class="btn" type="submit">Save changes</button></form>`,true);
}
document.addEventListener("change",e=>{if(e.target.id==="sort"){state.sort=e.target.value;renderResults();}});
document.addEventListener("submit",async e=>{
  const form=e.target;if(!form.id)return;e.preventDefault();
  const body=Object.fromEntries(new FormData(form));const button=form.querySelector('button[type="submit"]');if(button)button.disabled=true;
  try{
    switch(form.id){
      case "search-form":state.search=body;await search();break;
      case "auth-form":await login(body,form.dataset.mode);break;
      case "checkout-form":{
        const s=state.seating;if(!s.selected.size)throw new Error("Select at least one seat.");
        const b=await api("/bookings","POST",{...body,tripId:s.trip.id,seats:[...s.selected],requestId:s.requestId});confirmBooking(b);await search();break;
      }
      case "profile-form":state.profile=await api("/passengers/me","PUT",body);closeModal();toast("Profile saved.");break;
      case "bus-form":await api("/admin/buses","POST",{...body,seatCount:Number(body.seatCount)});toast("Bus added.");await admin();break;
      case "edit-bus-form":await api("/admin/buses/"+form.dataset.id,"PUT",{...body,active:body.active==="true"});toast("Bus updated.");await admin();break;
      case "route-form":await api("/admin/routes","POST",{...body,distanceKm:Number(body.distanceKm)});toast("Route added.");await admin();break;
      case "schedule-form":await api("/admin/schedules","POST",{...body,price:Number(body.price)});toast("Schedule added.");await admin();break;
    }
  }catch(err){toast(err.message,true);if(form.id==="checkout-form"&&err.status===409){await openSeats(state.seating.trip.id);}}
  finally{if(button&&button.isConnected)button.disabled=false;}
});
document.addEventListener("click",async e=>{
  const b=e.target.closest("[data-action]");if(!b||b.disabled)return;
  const action=b.dataset.action,id=b.dataset.id;
  try{
    switch(action){
      case "home":closeModal();await home(true);break;
      case "swap":{const a=$("#from"),z=$("#to");[a.value,z.value]=[z.value,a.value];break;}
      case "seats":await openSeats(id);break;
      case "seat-toggle":{const s=state.seating,n=Number(id);if(s.selected.has(n))s.selected.delete(n);else if(s.selected.size<6)s.selected.add(n);else return toast("You can select up to six seats.",true);updateSeats();break;}
      case "seat-login":{const s=state.seating;auth("login",()=>openSeats(s.trip.id,[...s.selected]));break;}
      case "login":auth();break;
      case "login-tab":auth("login");break;
      case "register-tab":auth("register");break;
      case "demo-passenger":await login({email:"passenger@busrise.test",password:"Passenger@123"});break;
      case "demo-admin":await login({email:"admin@busrise.test",password:"Admin@123"});break;
      case "close":closeModal();break;
      case "bookings":await bookings();break;
      case "notifications":await notifications();break;
      case "profile":await profile();break;
      case "logout":setSession(null);closeModal();await home(true);toast("Signed out.");break;
      case "download":await download(id);break;
      case "cancel":modal(modalHead("Cancel booking?","A full simulated refund will be initiated and your seats will be released.")+`<div class="demo-buttons"><button class="btn danger" data-action="confirm-cancel" data-id="${esc(id)}">Yes, cancel booking</button><button class="btn secondary" data-action="close">Keep booking</button></div>`,true);break;
      case "confirm-cancel":await api("/bookings/"+encodeURIComponent(id)+"/cancel","POST",{});closeModal();toast("Booking cancelled and refund recorded.");await bookings();break;
      case "retry":confirmBooking(await api("/bookings/"+encodeURIComponent(id)+"/retry","POST",{}));break;
      case "admin":await admin();break;
      case "edit-bus":editBus(id);break;
      case "toggle-route":await api("/admin/routes/"+id,"PUT",{active:b.dataset.active!=="true"});await admin();break;
      case "toggle-schedule":await api("/admin/schedules/"+id,"PUT",{active:b.dataset.active!=="true"});await admin();break;
    }
  }catch(err){toast(err.message,true);if(err.status===401){setSession(null);auth();}}
});
dialog.addEventListener("cancel",()=>{state.afterAuth=null;});
async function init(){
  renderHome();try{state.routes=(await api("/routes")).routes;$("#cities").innerHTML=cityOptions();}catch(e){toast(e.message,true);}
  await search();
}
init();
