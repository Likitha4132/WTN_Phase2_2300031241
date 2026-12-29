"""Execute actual HTTP requests from a lab's verification-plan.json.
Usage: python verify_http.py <day-directory> [--base http://localhost:8080] [--database MySQL]
No screenshot is created before an actual response is received. Pillow is optional.
"""
import argparse, json, re, time, pathlib, urllib.request, urllib.error, textwrap, datetime

def transcript_image(path,title,lines,caption):
    try:
        from PIL import Image, ImageDraw, ImageFont
    except ImportError:
        return
    font_candidates=['/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf','C:/Windows/Fonts/consola.ttf']
    regular=next((f for f in font_candidates if pathlib.Path(f).exists()),None)
    body=ImageFont.truetype(regular,19) if regular else ImageFont.load_default(size=19)
    headline=ImageFont.truetype(regular,25) if regular else ImageFont.load_default(size=25)
    wrap=[]
    for line in lines:
        wrap.extend(textwrap.wrap(str(line),width=102,replace_whitespace=False,drop_whitespace=False) or [''])
    if len(wrap)>60:wrap=wrap[:60]+['... Full response preserved in verification/http-results.json']
    w=1280;h=145+len(wrap)*27
    im=Image.new('RGB',(w,h),'#ffffff');draw=ImageDraw.Draw(im)
    draw.rectangle((0,0,w,64),fill='#16344e')
    draw.text((28,17),'WTN Lab  |  Actual captured output',font=headline,fill='white')
    draw.text((28,80),title,font=headline,fill='#172f45')
    draw.text((28,115),caption,font=body,fill='#48627b')
    y=145
    for line in wrap:
        draw.text((28,y),line,font=body,fill='#18232f');y+=27
    path.parent.mkdir(parents=True,exist_ok=True);im.save(path)

def verify(folder,base='http://localhost:8080',database='not verified',mapping=None):
    folder=pathlib.Path(folder);plan=json.loads((folder/'verification-plan.json').read_text())
    values={'studentId':'1','courseId':'1','departmentId':'1','markId':'1'};results=[]
    def sub(s):return re.sub(r'\{\{([^}]+)\}\}',lambda m:values.get(m[1],m[0]),s)
    for index,case in enumerate(plan,1):
        url=case.get('url') or base+case['path'];url=sub(url)
        if mapping:
            for old,new in mapping.items():url=url.replace(old,new)
        raw=sub(json.dumps(case['body'])) if case.get('body') is not None else None
        req=urllib.request.Request(url,data=raw.encode() if raw else None,headers={'Content-Type':'application/json','Accept':'application/json'},method=case['method'])
        started=time.monotonic()
        try:
            try:response=urllib.request.urlopen(req,timeout=18)
            except urllib.error.HTTPError as e:response=e
            with response: status=response.status; content=response.read().decode('utf-8',errors='replace')
        except Exception as exc:
            results.append({'name':case['name'],'url':url,'expected':case['status'],'transportError':str(exc),'passed':False});continue
        ms=round((time.monotonic()-started)*1000)
        try:data=json.loads(content) if content else None
        except ValueError:data=content
        if status==case['status'] and case.get('store') and isinstance(data,dict):
            value=data.get('studentId') or data.get('id')
            if value is not None:values[case['store']]=str(value)
        result={'name':case['name'],'method':case['method'],'url':url,'request':json.loads(raw) if raw else None,'expected':case['status'],'status':status,'response':data,'durationMs':ms,'passed':status==case['status']}
        results.append(result)
        lines=[f"{case['method']} {url}",f"HTTP {status}  |  Expected {case['status']}  |  {'PASS' if result['passed'] else 'FAIL'}  |  {ms} ms",'']
        if raw:lines+=['REQUEST BODY']+json.dumps(json.loads(raw),indent=2).splitlines()+['']
        lines+=['RESPONSE BODY']+(json.dumps(data,indent=2,ensure_ascii=False).splitlines() if data is not None else ['<empty response>'])
        slug=re.sub('[^a-z0-9]+','-',case['name'].lower()).strip('-')
        transcript_image(folder/'screenshots'/'verified-transcripts'/f'{index:02d}-{slug}.png',case['name'],lines,f'Rendered HTTP transcript · database: {database}')
        print(folder.name,index,case['name'],status,'PASS' if result['passed'] else 'FAIL',flush=True)
    report={'dateUtc':datetime.datetime.now(datetime.timezone.utc).isoformat(),'evidenceType':'Actual HTTP responses; PNGs are rendered transcripts, not Postman/browser screenshots','database':database,'results':results,'passed':sum(x['passed'] for x in results),'total':len(results)}
    dest=folder/'verification'/'http-results.json';dest.parent.mkdir(exist_ok=True);dest.write_text(json.dumps(report,indent=2,ensure_ascii=False))
    return report
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('folder');p.add_argument('--base',default='http://localhost:8080');p.add_argument('--database',default='unspecified');args=p.parse_args();report=verify(args.folder,args.base,args.database)
    print(f"{report['passed']} / {report['total']} passed")
    raise SystemExit(0 if report['passed']==report['total'] else 1)
