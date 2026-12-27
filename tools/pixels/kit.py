"""Pixel art kit: shapes are drawn large with flat colours, then every pixel takes the colour most of it has."""
import numpy as np, math
from PIL import Image, ImageDraw
S=6
def hx(h): h=h.lstrip('#'); return tuple(int(h[i:i+2],16) for i in(0,2,4))
def curve(p,closed=True,n=10):
    p=[tuple(map(float,q)) for q in p]; o=[]; N=len(p); r=range(N if closed else N-1)
    for i in r:
        g=(lambda k:p[k%N]) if closed else (lambda k:p[max(0,min(N-1,k))])
        a,b,c,d=g(i-1),g(i),g(i+1),g(i+2)
        for k in range(n):
            t=k/n;t2=t*t;t3=t2*t
            o.append(tuple(.5*((2*b[j])+(-a[j]+c[j])*t+(2*a[j]-5*b[j]+4*c[j]-d[j])*t2+(-a[j]+3*b[j]-3*c[j]+d[j])*t3) for j in(0,1)))
    if not closed:o.append(p[-1])
    return o
class Sp:
    """A sprite. Colour 0 is see-through."""
    def __init__(s,w,h):
        s.w,s.h=w,h; s.im=Image.new('L',(w*S,h*S),0); s.d=ImageDraw.Draw(s.im); s.pal=[None]
    def c(s,h):
        v=hx(h)
        if v not in s.pal: s.pal.append(v)
        return s.pal.index(v)
    def poly(s,p,col,smooth=True,clip=None):
        q=curve(p) if smooth else p; q=[(x*S,y*S) for x,y in q]
        s._put(lambda d,v:d.polygon(q,fill=v),col,clip)
    def ell(s,x,y,rx,ry,col,clip=None):
        s._put(lambda d,v:d.ellipse([(x-rx)*S,(y-ry)*S,(x+rx)*S-1,(y+ry)*S-1],fill=v),col,clip)
    def box(s,x,y,w,h,col,clip=None):
        s._put(lambda d,v:d.rectangle([x*S,y*S,(x+w)*S-1,(y+h)*S-1],fill=v),col,clip)
    def line(s,p,w,col,smooth=True,clip=None):
        q=curve(p,False) if smooth else p; r=w/2
        def f(d,v):
            for (a,b),(e,g) in zip(q,q[1:]):
                n=max(1,int(math.hypot(e-a,g-b)*3))
                for k in range(n+1):
                    x=a+(e-a)*k/n;y=b+(g-b)*k/n; d.ellipse([(x-r)*S,(y-r)*S,(x+r)*S-1,(y+r)*S-1],fill=v)
        s._put(f,col,clip)
    def taper(s,p,w0,w1,col,clip=None):
        q=curve(p,False,14)
        def f(d,v):
            for i,(x,y) in enumerate(q):
                r=(w0+(w1-w0)*i/(len(q)-1))/2; d.ellipse([(x-r)*S,(y-r)*S,(x+r)*S-1,(y+r)*S-1],fill=v)
        s._put(f,col,clip)
    def _put(s,f,col,clip):
        v=s.c(col)
        if clip is None: f(s.d,v); return
        m=Image.new('L',s.im.size,0); f(ImageDraw.Draw(m),255); a=np.array(s.im); M=np.array(m)>0
        ok=np.isin(a,[s.c(k) for k in clip]); a[M&ok]=v; s.im=Image.fromarray(a); s.d=ImageDraw.Draw(s.im)
    def bake(s,outline=None,amount=.45):
        a=np.array(s.im).reshape(s.h,S,s.w,S).transpose(0,2,1,3).reshape(s.h,s.w,-1)
        best=np.zeros((s.h,s.w),int);cnt=np.zeros((s.h,s.w))
        for k in range(len(s.pal)):
            n=(a==k).sum(-1)*(1.0 if k else .95); m=n>cnt; best[m]=k; cnt[m]=n[m]
        o=np.zeros((s.h,s.w,4),np.uint8)
        for k in range(1,len(s.pal)): o[best==k]=(*s.pal[k],255)
        if outline is not None:
            A=o[...,3]>0; P=np.pad(A,1); edge=A&~(P[:-2,1:-1]&P[2:,1:-1]&P[1:-1,:-2]&P[1:-1,2:])
            t=np.array(hx(outline)); o[edge,:3]=(o[edge,:3]*(1-amount)+t*amount).astype(np.uint8)
        return Image.fromarray(o)
def put(pix,rows,key):
    """Hand-set pixels."""
    w=max(map(len,rows)); o=np.zeros((len(rows),w,4),np.uint8)
    for y,r in enumerate(rows):
        for x,ch in enumerate(r):
            if ch in key:o[y,x]=(*hx(key[ch]),255)
    return Image.fromarray(o)
B=np.array([[0,8,2,10],[12,4,14,6],[3,11,1,9],[15,7,13,5]])/16
def dither(w,h,stops):
    """stops: (y,colour). Bands with a dithered edge."""
    o=np.zeros((h,w,3),np.uint8)
    for y in range(h):
        i=max(k for k,(t,_) in enumerate(stops) if t<=y); 
        a=stops[i];b=stops[min(i+1,len(stops)-1)]
        f=0 if a is b else (y-a[0])/(b[0]-a[0]); f=max(0,(f-.55)/.45)
        for x in range(w): o[y,x]=hx(b[1] if f>B[y%4,x%4] else a[1])
    return Image.fromarray(o).convert('RGBA')
