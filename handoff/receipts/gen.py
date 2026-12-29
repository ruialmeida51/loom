import json,datetime,sys
P='project/'
INK,SOFT,BG,GREEN,LINE='#1B1A17','#66625A','#F4F2ED','#1E6B57','#E4E1D9'
G="font-family:'Space Grotesk',sans-serif"
def ic(d,c=INK,s=22,w=1.8): return f'<svg aria-hidden="true" width="{s}" height="{s}" viewBox="0 0 24 24" fill="none" stroke="{c}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round" style="flex:none">{d}</svg>'
CAM='<path d="M4 8h3l2-3h6l2 3h3v11H4z"></path><circle cx="12" cy="13" r="3.4"></circle>'
BACK='<path d="M15 5l-7 7 7 7"></path>'; DOWN='<path d="M6 9l6 6 6-6"></path>'; RIGHT='<path d="M9 6l6 6-6 6"></path>'
CAL='<rect x="4" y="5" width="16" height="15" rx="3"></rect><path d="M4 10h16M8 3v4M16 3v4"></path>'
CART='<path d="M3 4h2l2.4 11h10L20 7H6"></path><circle cx="9" cy="19" r="1.3"></circle><circle cx="16" cy="19" r="1.3"></circle>'
CUP='<path d="M5 9h11v7a3 3 0 0 1-3 3H8a3 3 0 0 1-3-3zM16 10h2a2 2 0 0 1 0 5h-2M8 3v3M12 3v3"></path>'
BOLT='<path d="M13 3L5 14h6l-1 7 8-11h-6z"></path>'; HOME='<path d="M4 11l8-7 8 7v9h-5v-6H9v6H4z"></path>'; FLY='<path d="M21 4L3 11l6 3 3 6z M21 4L9 14"></path>'
BAG='<path d="M5 8h14v12H5zM9 8V6a3 3 0 0 1 6 0v2"></path>'; TICK='<path d="M6 12.5l4 4 8-9"></path>'; DOTS='<circle cx="12" cy="5" r="1"></circle><circle cx="12" cy="12" r="1"></circle><circle cx="12" cy="19" r="1"></circle>'
PIC='<rect x="4" y="5" width="16" height="14" rx="3"></rect><path d="M5 17l5-5 4 4 2-2 3 3"></path><circle cx="15.5" cy="9.5" r="1.2"></circle>'
WARN='<circle cx="12" cy="12" r="8"></circle><path d="M12 8v5M12 16v.1"></path>'
def paper(w,h,qr=True,style=''):
    # a drawn receipt
    L=['MERCADO DA VILA','27-12-2026  18:42','ABACATE HASS KG   2,38','TOM CHERRY 250G   1,79','PAO MISTURA       1,95','OVOS SOLO M 12    2,49','BEB AVEIA BARISTA 2,19','DETERG LOICA      3,29','CAFE GRAO 250G    4,99','QUEIJO FATIAS     2,89','IOG GREGO 4X      1,50']
    t=''.join(f'<text x="{60 if i<2 else 8}" y="{14+i*8.2+(4 if i>1 else 0)}" font-size="{6 if i==0 else 4.7}" text-anchor="{"middle" if i<2 else "start"}" xml:space="preserve" font-weight="{700 if i==0 else 400}">{l}</text>' for i,l in enumerate(L))
    import random; r=random.Random(4); q=''
    if qr:
        n=17; c=2.1; x0=60-n*c/2; y0=126
        for i in range(n):
            for j in range(n):
                f=any(a<=i<a+5 and b<=j<b+5 for a,b in((0,0),(0,12),(12,0)))
                on=(lambda a,b:(a in(0,4) or b in(0,4) or (a==2 and b==2)))(i%12,j%12) if f else r.random()<.48
                if on: q+=f'<rect x="{x0+j*c:.1f}" y="{y0+i*c:.1f}" width="2.15" height="2.15"></rect>'
    return f'<svg role="img" aria-label="Photo of a receipt" width="{w}" height="{h}" viewBox="0 0 120 172" preserveAspectRatio="xMidYMin slice" style="display:block;background:#FBFAF6;{style}" fill="#2B2925" font-family="monospace">{t}<path d="M8 107h104" stroke="#2B2925" stroke-width=".6" stroke-dasharray="2 2"></path><text x="8" y="117" font-size="7.4" font-weight="700" xml:space="preserve">TOTAL       23,47</text>{q}</svg>'
def btn(inner,style='',tap='',label='',tag='button'):
    a=f' onClick="{{{{ {tap} }}}}"' if tap else ''; l=f' aria-label="{label}"' if label else ''
    return f'<button type="button"{a}{l} style="border:0;background:none;padding:0;margin:0;font:inherit;color:inherit;text-align:left;cursor:pointer;{style}">{inner}</button>'
def bar(t,right=''): return f'<div style="height:56px;display:flex;align-items:center;gap:14px;padding:0 8px 0 6px;flex:none">{btn(ic(BACK,INK,24,2.2),"width:44px;height:44px;display:flex;align-items:center;justify-content:center",label="Back")}<h1 style="margin:0;font-size:18px;font-weight:600;flex:1">{t}</h1>{right}</div>'
def amount(v='0.00',name='What was it for?',cam=True,tap='',thumb=False,busy=False,missing=False):
    c=INK if v!='0.00' else '#77827C'; nc=INK if name!='What was it for?' else '#5E6B65'
    corner=btn(ic(CAM,GREEN,22),"position:absolute;top:10px;right:10px;width:48px;height:48px;border-radius:24px;background:#fff;display:flex;align-items:center;justify-content:center",tap,"Scan a receipt") if cam else ''
    if thumb: corner=f'<div style="position:absolute;top:12px;right:14px;width:44px;height:58px;border-radius:8px;overflow:hidden;transform:rotate(3deg);box-shadow:0 2px 6px rgba(27,26,23,.22)">{paper(44,58)}</div>'
    if busy: v='…';c='#5E6B65'
    return f'<div style="position:relative;background:#DDEEE7;border-radius:28px;height:138px;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:12px;flex:none"><div style="{G};font-weight:600;font-size:46px;line-height:46px;letter-spacing:-.5px;color:{c};display:flex;align-items:baseline;gap:4px"><span style="font-size:24px;color:{SOFT}">€</span>{v}</div><div style="font-size:18px;color:{nc}">{name}</div>{corner}</div>'
def cats(sel=False):
    o=''
    for i,(n,g,b,c) in enumerate((('Groceries',CART,'#DDEEE7',GREEN),('Food',CUP,'#FBE8D8','#9A4B12'),('Bills',BOLT,'#DFEAF6','#2B62A0'),('Home',HOME,'#E8EBD6','#5A6420'),('Travel',FLY,'#E9E3F5','#5E45A0'))):
        on=sel and i==0
        o+=f'<div style="display:flex;flex-direction:column;align-items:center;gap:7px;width:64px;flex:none"><div style="width:48px;height:48px;border-radius:15px;background:{b};display:flex;align-items:center;justify-content:center;{"box-shadow:0 0 0 2px "+c if on else ""}">{ic(g,c,24)}</div><div style="font-size:12px;{"font-weight:600" if on else "color:"+SOFT}">{n}</div></div>'
    return f'<div style="display:flex;gap:14px;overflow:hidden;padding:3px 0;flex:none;margin-right:-16px">{o}</div>'
def card(rows): return '<div style="background:#fff;border-radius:22px;overflow:hidden;flex:none">'+f'<div style="height:1px;background:{LINE}"></div>'.join(rows)+'</div>'
def tile(g,b='#DDEEE7',c=GREEN): return f'<div style="width:40px;height:40px;border-radius:13px;background:{b};display:flex;align-items:center;justify-content:center;flex:none">{ic(g,c,21)}</div>'
def av(l,c): return f'<div style="width:40px;height:40px;border-radius:20px;background:{c};color:#fff;font-weight:600;display:flex;align-items:center;justify-content:center;flex:none">{l}</div>'
def row(lead,t,d='',trail='',tap='',h=62):
    dd=f'<div style="font-size:13px;color:{SOFT};margin-top:2px;line-height:17px">{d}</div>' if d else ''
    inner=f'{lead}<div style="flex:1;min-width:0"><div style="font-size:16px;font-weight:600">{t}</div>{dd}</div>{trail}'
    st=f'min-height:{h}px;display:flex;align-items:center;gap:14px;padding:9px 16px;box-sizing:border-box;width:100%'
    return btn(inner,st,tap) if tap else f'<div style="{st}">{inner}</div>'
def sw(on,tap=''):
    s=f'width:50px;height:30px;border-radius:15px;background:{GREEN if on else "#CFCBC0"};display:flex;align-items:center;justify-content:{"flex-end" if on else "flex-start"};padding:3px;box-sizing:border-box;flex:none'
    k='<div style="width:24px;height:24px;border-radius:12px;background:#fff"></div>'
    return btn(k,s,tap,'Keep the photo') if tap else f'<div style="{s}">{k}</div>'
def ch(d=DOWN): return ic(d,SOFT,18,2)
def val(t): return f'<span style="color:{SOFT};font-size:15px">{t}</span>'
def paid(): return card([row(av('Y','#2F6BA8'),'You paid',trail=ch()),row('','Split equally','€7.82 each',f'<span style="color:{GREEN};font-weight:600;font-size:15px">Change</span>',h=56),row(tile(HOME),'Everyday','Account',ch())])
def when(d): return card([row(tile(CAL),'When',trail=val(d)+ch())])
def save(t,on=True,tap=''):
    s=f'height:54px;border-radius:27px;background:{GREEN if on else "#E9E6DF"};color:{"#fff" if on else "#66625A"};font-weight:600;font-size:17px;text-align:center;width:100%'
    return f'<div style="padding:10px 16px 18px;flex:none;background:{BG}">{btn(t,s,tap)}</div>'
def body(*k): return '<div style="flex:1;min-height:0;overflow:hidden;padding:6px 16px 0;display:flex;flex-direction:column;gap:16px">'+''.join(k)+'</div>'
def fromr(keep='on',ticks='Ticks off 4 things',sub='On Groceries',tk='',tt='',d='Total, shop and day are filled in'):
    sws=sw(True) if not tk else f'<sc-if value="{{{{ keep }}}}" hint-placeholder-val="{{{{ true }}}}">{sw(True,tk)}</sc-if><sc-if value="{{{{ drop }}}}" hint-placeholder-val="{{{{ false }}}}">{sw(False,tk)}</sc-if>'
    r=[row(tile(PIC),'Keep the photo','For returns and warranties',sws)]
    if ticks: r.insert(0,row(tile(BAG,'#FBE8D8','#9A4B12'),ticks,sub,ch(RIGHT),tt))
    return card(r)
def circ(on): return f'<div style="width:24px;height:24px;border-radius:12px;box-sizing:border-box;flex:none;display:flex;align-items:center;justify-content:center;{"background:"+GREEN if on else "border:2px solid #8A857B"}">{ic(TICK,"#fff",16,2.6) if on else ""}</div>'
IT=[('Abacates','ABACATE HASS KG',1),('Tomate cherry','TOM CHERRY 250G',1),('Pão de mistura','PAO MISTURA',1),('Ovos','OVOS SOLO M 12',1),('Leite de aveia','BEB AVEIA BARISTA. Is this it?',0)]
def sheet(tap='',tog=False):
    r=[]
    for i,(n,l,o) in enumerate(IT):
        if tog and i==4:
            r.append(f'<sc-if value="{{{{ oat }}}}" hint-placeholder-val="{{{{ false }}}}">{row(circ(1),n,l,tap="toggle")}</sc-if><sc-if value="{{{{ noOat }}}}" hint-placeholder-val="{{{{ true }}}}">{row(circ(0),n,l,tap="toggle")}</sc-if>')
        else: r.append(row(circ(o),n,l))
    b=btn('Done',f'height:54px;border-radius:27px;background:{GREEN};color:#fff;font-weight:600;font-size:17px;text-align:center;width:100%',tap)
    return f'<div style="position:absolute;inset:0;background:rgba(27,26,23,.42);display:flex;align-items:flex-end"><div style="background:{BG};border-radius:28px 28px 0 0;width:100%;box-sizing:border-box;padding:12px 16px 18px;display:flex;flex-direction:column;gap:14px"><div style="width:36px;height:4px;border-radius:2px;background:#BDB8AC;margin:0 auto"></div><h2 style="margin:0;{G};font-size:22px;font-weight:600">Bought, by the look of it</h2><div style="font-size:14px;color:{SOFT};margin-top:-8px">These were on Groceries. Saving ticks them off.</div>{card(r)}{b}</div></div>'
def menu(t1='',t2=''):
    def m(g,t,tap): return btn(f'{ic(g,INK,20)}<span>{t}</span>','display:flex;align-items:center;gap:12px;height:50px;padding:0 18px;width:100%;box-sizing:border-box;font-size:16px',tap)
    return f'<div style="position:absolute;top:122px;right:26px;width:220px;background:#fff;border-radius:18px;padding:6px 0;box-shadow:0 8px 28px rgba(27,26,23,.2)">{m(CAM,"Take a photo",t1)}{m(PIC,"Choose a photo",t2)}</div>'
def reading(tap=''):
    return body(f'<div style="position:relative;border-radius:28px;overflow:hidden;background:#2B2925;height:470px;display:flex;justify-content:center;align-items:center;flex:none"><div style="transform:rotate(-1.5deg);box-shadow:0 8px 24px rgba(0,0,0,.4)">{paper(292,420)}</div><div class="scan" style="position:absolute;left:0;right:0;top:300px;height:3px;background:#9BE3C6;box-shadow:0 0 22px 7px rgba(155,227,198,.45)"></div></div>',f'<div style="text-align:center"><div style="{G};font-size:22px;font-weight:600">Reading…</div><div style="color:{SOFT};font-size:15px;margin-top:6px">Only this phone reads it</div></div>')+(f'<div style="padding:10px 16px 18px;flex:none">{btn("Cancel","height:54px;border-radius:27px;border:1.5px solid #8A857B;box-sizing:border-box;font-weight:600;font-size:17px;text-align:center;width:100%",tap)}</div>')
def shop(snack='€23.47 saved, 4 ticked off'):
    def it(n,on): return f'<div style="display:flex;align-items:center;gap:14px;height:54px;padding:0 18px">{circ(on)}<span style="font-size:16px;{"color:#66625A;text-decoration:line-through" if on else ""}">{n}</span></div>'
    return f'<div style="padding:16px;display:flex;flex-direction:column;gap:18px;flex:1;min-height:0;overflow:hidden"><div style="display:flex;gap:10px;align-items:center"><div style="background:{INK};color:#fff;border-radius:22px;height:44px;padding:0 18px;display:flex;align-items:center;font-weight:600">Groceries</div></div><div style="background:#FBE8D8;border-radius:26px;padding:20px 22px"><div style="{G};font-weight:600;font-size:28px">2 to buy</div><div style="color:{SOFT};margin-top:4px">4 in the basket</div></div>{card([it("Leite de aveia",0),it("Papel de cozinha",0)])}<div style="{G};font-weight:600;font-size:19px;margin-bottom:-8px">In the basket</div>{card([it(n,1) for n,_,o in IT if o])}</div><div style="position:absolute;bottom:34px;left:0;right:0;display:flex;justify-content:center"><div style="background:{INK};color:#fff;border-radius:24px;padding:14px 20px;font-size:15px;font-weight:500;display:flex;gap:10px;align-items:center">{ic(TICK,"#9BE3C6",18,2.6)}{snack}</div></div>'
def page(name,title,inner,js='return {};',state='{}',meth='',w=390,h=844,anim=False):
    a='@keyframes s{from{top:40px}to{top:420px}}.scan{animation:s 1.3s ease-in-out infinite alternate}@media (prefers-reduced-motion:reduce){.scan{animation:none}}' if anim else ''
    open(P+name+'.dc.html','w').write(f'''<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>{title}</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&amp;family=Space+Grotesk:wght@600;700&amp;display=swap" rel="stylesheet">
<style>
body{{margin:0}}
a{{color:#1E6B57}}a:hover{{color:#164F40}}
{a}
</style>
</helmet>
<div style="position:relative;width:{w}px;height:{h}px;box-sizing:border-box;overflow:hidden;background:{BG};color:{INK};font-family:Inter,system-ui,sans-serif;font-size:16px;display:flex;flex-direction:column">{inner}</div>
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{{"$preview":{{"width":{w},"height":{h}}}}}'>
class Component extends DCLogic {{
state = {state};
{meth}
renderVals() {{ {js} }}
}}
</script>
</body>
</html>
''')
empty=lambda tap='':bar('Add expense')+body(amount(tap=tap),cats(),paid().replace('<div style="font-size:13px;color:#66625A;margin-top:2px;line-height:17px">€7.82 each</div>',''),when('Today'))+save('Save',False)
filled=lambda **k:bar('Add expense')+body(amount('23.47','Mercado da Vila',thumb=True),cats(True),fromr(**k),paid(),when('27 Dec'))
def sc(f,x,hint='false'): return f'<sc-if value="{{{{ {f} }}}}" hint-placeholder-val="{{{{ {hint} }}}}">{x}</sc-if>'
full='<div style="position:absolute;inset:0;display:flex;flex-direction:column;background:'+BG+'">'
main=sc('idle',full+empty('open')+sc('menu',menu('scan','scan'))+'</div>','true')+sc('reading',full+bar('Add expense')+reading('restart')+'</div>')+sc('done',full+filled(tk='flip',tt='sheet').replace('Ticks off 4 things','{{ ticksText }}')+save('Save €23.47',tap='store')+sc('sheet',sheet('unsheet',True))+'</div>')+sc('saved',full+shop('{{ savedText }}')+f'<div style="position:absolute;top:16px;right:16px">{btn("Start over","height:44px;padding:0 16px;border-radius:22px;background:#fff;font-weight:600;font-size:14px","restart")}</div></div>')
page('Main','Scan a receipt',main,"const s=this.state,n=s.oat?5:4;return {idle:s.step==='idle',reading:s.step==='reading',done:s.step==='done',saved:s.step==='saved',menu:s.menu,sheet:s.sheet,keep:s.keep,drop:!s.keep,oat:s.oat,noOat:!s.oat,ticksText:'Ticks off '+n+' things',savedText:'€23.47 saved, '+n+' ticked off',open:()=>this.setState({menu:!s.menu}),scan:()=>this.read(),flip:()=>this.setState({keep:!s.keep}),sheetOpen:null,toggle:()=>this.setState({oat:!s.oat}),unsheet:()=>this.setState({sheet:false}),openSheet:()=>this.setState({sheet:true}),store:()=>this.setState({step:'saved'}),restart:()=>{clearTimeout(this.t);this.setState({step:'idle',menu:false,sheet:false,oat:false,keep:true});}};","{step:'idle',menu:false,sheet:false,oat:false,keep:true}","componentWillUnmount() { clearTimeout(this.t); }\nread() { this.setState({step:'reading',menu:false}); clearTimeout(this.t); this.t=setTimeout(()=>this.setState({step:'done'}),2200); }",anim=True)
t=open(P+'Main.dc.html').read().replace('onClick="{{ sheet }}"','onClick="{{ openSheet }}"').replace('sheetOpen:null,',''); 
# the oat item moves to the basket as well
import re
i=t.index('4 in the basket'); 
def both(x,y): return sc('noOat',x,'true')+sc('oat',y)
A=shop('{{ savedText }}'); assert A in t
B2=A.replace('2 to buy','1 to buy').replace('4 in the basket','5 in the basket')
def it(n,on): return f'<div style="display:flex;align-items:center;gap:14px;height:54px;padding:0 18px">{circ(on)}<span style="font-size:16px;{"color:#66625A;text-decoration:line-through" if on else ""}">{n}</span></div>'
sep=f'<div style="height:1px;background:{LINE}"></div>'
B2=B2.replace(it('Leite de aveia',0)+sep,'').replace(it('Ovos',1),it('Ovos',1)+sep+it('Leite de aveia',1))
t=t.replace(A,both(full+A+'</div>',full+B2+'</div>'))
open(P+'Main.dc.html','w').write(t)
page('Before','Add expense',empty()+menu())
page('Reading','Reading the receipt',bar('Add expense')+reading(),anim=False)
page('Filled','Filled in',filled()+save('Save €23.47'))
page('Ticks','What it ticks off',filled()+save('Save €23.47')+sheet())
note=f'<div style="background:#FFF3D9;border-radius:18px;padding:13px 16px;display:flex;gap:12px;align-items:center;font-size:15px;line-height:20px;flex:none">{ic(WARN,"#8A5A00",22)}<span>No total on this photo. Type it in, or take another.</span></div>'
page('Unsure','No total found',bar('Add expense')+body(amount('0.00','Mercado da Vila',thumb=True),note,cats(True),fromr(ticks=''),paid().replace('<div style="font-size:13px;color:#66625A;margin-top:2px;line-height:17px">€7.82 each</div>',''))+save('Save',False))
page('Shopping','Shopping, afterwards',shop())
f=lambda l,v:row('',f'<span style="font-size:13px;color:{SOFT};font-weight:400">{l}</span><br>{v}',h=60)
page('CheckFirst','Check it first',bar('Is this right?')+body(f'<div style="border-radius:24px;overflow:hidden;background:#2B2925;height:190px;display:flex;justify-content:center;flex:none;padding-top:16px;box-sizing:border-box">{paper(200,280)}</div>',card([f('Total','€23.47'),f('Shop','Mercado da Vila'),f('Day','27 December')]),fromr())+save('Use these'))
W=390;xs=lambda i:i*(W+80)
B={'Main.dc.html':dict(x=0,y=0,w=W,h=844,title='Tap through it',is_interactive=True)}
for i,(n,t) in enumerate((('Before','1. The camera, in Add expense'),('Reading','2. Reading'),('Filled','3. Filled in'),('Ticks','4. What it ticks off'),('Shopping','5. Shopping, afterwards'),('Unsure','When it finds no total')),1): B[n+'.dc.html']=dict(x=xs(i)+80,y=0,w=W,h=844,title=t)
B['CheckFirst.dc.html']=dict(x=0,y=1330,w=W,h=844,title='Option B: a check page first')
N={'t1':dict(x=0,y=-300,text='Receipt scanning',kind='title1',maxW=1900),
 'b':dict(x=470,y=1330,w=420,text='Option B adds a page between the photo and the form. Safer to read, one more tap every time.\n\nOption A (the row above) fills the form straight away. You check it where you would have typed it.'),
 'c':dict(x=960,y=1330,w=420,text='Portuguese receipts carry a QR code with the exact total and day. Loom reads that first. The shop and the things you bought come from the printed text, so those can be wrong.\n\nIt only ticks things already on your list, and leaves out what it is not sure of. A list in English will not match a receipt in Portuguese.')}
json.dump({"v":3,"createdOnFiles":{"v":1,"at":datetime.datetime.utcnow().strftime('%Y-%m-%dT%H:%M:%SZ')},"title":"Receipt scanning","launch":{"view":"canvas"},"pages":[],"boards":B,"order":list(B),"notes":N,"designSystems":[]},open(P+'canvas.json','w'),ensure_ascii=False,indent=1)
