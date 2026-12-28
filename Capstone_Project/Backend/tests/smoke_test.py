"""End-to-end smoke tests for a running BusRise instance. Python stdlib only."""
import concurrent.futures
import datetime
import json
import os
import time
import urllib.error
import urllib.parse
import urllib.request
import uuid
from zoneinfo import ZoneInfo

BASE=os.environ.get("BUSRISE_TEST_URL","http://127.0.0.1:8080")
def call(path,method="GET",data=None,token=None,expected=200):
    headers={"Content-Type":"application/json"}
    if token:headers["Authorization"]="Bearer "+token
    req=urllib.request.Request(BASE+path,data=json.dumps(data).encode() if data is not None else None,headers=headers,method=method)
    try:
        with urllib.request.urlopen(req,timeout=35) as res:
            status=res.status; raw=res.read();ctype=res.headers.get("Content-Type","")
    except urllib.error.HTTPError as e:
        status=e.code;raw=e.read();ctype=e.headers.get("Content-Type","")
    if status!=expected:raise AssertionError(f"{method} {path}: expected {expected}, got {status}: {raw[:500]}")
    return raw if "application/pdf" in ctype else json.loads(raw)

def register():
    return call("/api/auth/register","POST",{"name":"Test Passenger","email":uuid.uuid4().hex+"@example.test","password":"Test@1234"})["token"]
def booking(token,trip,seats,method="UPI",expected=200):
    return call("/api/bookings","POST",{"tripId":trip,"seats":seats,"passengerName":"Test Passenger","phone":"9876543210","method":method,"requestId":uuid.uuid4().hex},token,expected)
def cancel(token,booking_id):
    return call("/api/bookings/"+booking_id+"/cancel","POST",{},token)

for i in range(90):
    try: call("/health");break
    except Exception: time.sleep(1)
else: raise RuntimeError("Gateway did not start.")
print("PASS: gateway health")
user=register(); second=register()
call("/api/auth/login","POST",{"email":"unknown@example.test","password":"incorrect"},expected=401)
profile=call("/api/passengers/me","PUT",{"name":"Test Passenger","phone":"9876543210"},user)
assert profile["phone"]=="9876543210"
print("PASS: registration, invalid login, passenger profile")
date=(datetime.datetime.now(ZoneInfo("Asia/Kolkata")).date()+datetime.timedelta(days=7)).isoformat()
q=urllib.parse.urlencode({"from":"Vijayawada","to":"Hyderabad","date":date})
trips=call("/api/search?"+q)["trips"]
assert len(trips)>=4
trip=trips[0]["id"]
seat_info=call("/api/bookings/seats/"+trip)
free=[i for i in range(1,seat_info["trip"]["seatCount"]+1) if i not in seat_info["occupiedSeats"]]
assert len(free)>=3
print("PASS: route search and seat availability")
b=booking(user,trip,[free[0]])
assert b["status"]=="CONFIRMED" and b["amount"]==trips[0]["price"]
assert free[0] in call("/api/bookings/seats/"+trip)["occupiedSeats"]
booking(second,trip,[free[0]],expected=409)
call("/api/bookings/"+b["id"],token=second,expected=404)
call("/api/bookings",expected=401)
assert call("/api/bookings/"+b["id"]+"/ticket",token=user).startswith(b"%PDF-1.4")
assert any(x["id"]==b["id"] for x in call("/api/bookings",token=user)["bookings"])
print("PASS: confirmed payment, history, real PDF, authorization and seat conflict")
c=cancel(user,b["id"]);assert c["status"]=="CANCELLED" and c["refundAmount"]==b["amount"]
assert cancel(user,b["id"])["refundId"]==c["refundId"]
assert free[0] not in call("/api/bookings/seats/"+trip)["occupiedSeats"]
call("/api/bookings/"+b["id"]+"/ticket",token=user,expected=400)
assert len(call("/api/notifications",token=user)["notifications"])>=2
print("PASS: cancellation, idempotent refund, released seat, notifications")
declined=booking(user,trip,[free[1]],"DEMO_DECLINE")
assert declined["status"]=="PAYMENT_FAILED" and free[1] not in call("/api/bookings/seats/"+trip)["occupiedSeats"]
print("PASS: declined payment does not reserve seats")
def try_book(token):
    try: return token,booking(token,trip,[free[2]])
    except AssertionError as e:
        if "got 409" in str(e):return token,None
        raise
with concurrent.futures.ThreadPoolExecutor(max_workers=2) as pool:
    results=list(pool.map(try_book,[user,second]))
winners=[(t,x) for t,x in results if x is not None]
assert len(winners)==1 and winners[0][1]["status"]=="CONFIRMED"
cancel(winners[0][0],winners[0][1]["id"])
print("PASS: simultaneous bookings allow only one winner")
call("/api/admin/buses",token=user,expected=403)
admin=call("/api/auth/login","POST",{"email":"admin@busrise.test","password":"Admin@123"})["token"]
unique=uuid.uuid4().hex[:8]
bus=call("/api/admin/buses","POST",{"operator":"Smoke Test "+unique,"busNumber":"TEST "+unique,"type":"AC Seater","seatCount":32,"amenities":"Charging","active":True},admin)
route=call("/api/admin/routes","POST",{"from":"Origin "+unique,"to":"Destination "+unique,"distanceKm":100},admin)
s=call("/api/admin/schedules","POST",{"routeId":route["id"],"busId":bus["id"],"departure":"11:00","arrival":"13:00","price":450},admin)
assert s["active"]
call("/api/admin/schedules/"+s["id"],"PUT",{"active":False},admin)
call("/api/admin/routes/"+route["id"],"PUT",{"active":False},admin)
call("/api/admin/buses/"+bus["id"],"PUT",{"operator":bus["operator"],"busNumber":bus["busNumber"],"type":bus["type"],"amenities":bus["amenities"],"active":False},admin)
print("PASS: admin bus, route and schedule management")
print("ALL END-TO-END CHECKS PASSED")
