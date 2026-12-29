import subprocess,sys,numpy as np,wave
from scipy.signal import stft
from concurrent.futures import ProcessPoolExecutor
SR=32000
def run(job):
    k,p,lo,hi=job
    a=np.frombuffer(subprocess.run(['ffmpeg','-v','error','-i',p,'-ac','1','-ar',str(SR),'-f','f32le','-'],capture_output=True).stdout,np.float32)
    H=640;_,_,Z=stft(a,SR,nperseg=2048,noverlap=2048-H);f=np.fft.rfftfreq(2048,1/SR)
    edges=np.geomspace(60,8000,49);S=np.array([np.log1p(200*abs(Z[(f>=x)&(f<y)]).mean(0)) if ((f>=x)&(f<y)).any() else np.zeros(Z.shape[1]) for x,y in zip(edges,edges[1:])])
    S-=S.mean(1,keepdims=True);n=S.shape[1];fr=SR/H;W=int(4*fr);best=(-1,0,0)
    nrm=np.convolve((S**2).sum(0),np.ones(W))[W-1:]
    for lag in range(int(lo*fr),min(int(hi*fr),n-W)):
        c=np.convolve((S[:,:n-lag]*S[:,lag:]).sum(0),np.ones(W))[W-1:n-lag];m=len(c)
        q=c/np.sqrt(nrm[:m]*nrm[lag:lag+m]+1e-9);i=int(np.argmax(q[:max(1,m-int(1*fr))]))
        if q[i]+.0008*lag/fr>best[0]: best=(q[i]+.0008*lag/fr,i,lag)
    q,i,lag=best;q-=.0008*lag/fr
    s=(i+W//2)*H;x=a[s:s+SR];R=1200;y=a[s+lag*H-R:s+lag*H+SR+R]
    cc=np.correlate(y,x,'valid')/ (np.linalg.norm(x)*np.array([np.linalg.norm(y[j:j+SR]) for j in range(len(y)-SR+1)])+1e-9);off=int(np.argmax(cc))-R
    e=s+lag*H+off;F=int(.03*SR);loop=a[s:e].copy();t=np.linspace(0,1,F);loop[:F]=a[s:s+F]*t+a[e:e+F]*(1-t) if e+F<=len(a) else loop[:F]
    raw=(np.clip(loop,-1,1)*32767).astype('<i2').tobytes()
    lu=subprocess.run(['ffmpeg','-f','s16le','-ac','1','-ar',str(SR),'-i','-','-af','ebur128','-f','null','-'],input=raw,capture_output=True).stderr.decode();import re;L=float(re.findall(r'I:\s+(-?[\d.]+) LUFS',lu)[-1])
    subprocess.run(['ffmpeg','-v','error','-y','-f','s16le','-ac','1','-ar',str(SR),'-i','-','-af',f'volume={-17-L}dB,alimiter=limit=0.95:level=0','-c:a','pcm_s16le',f'page2/{k}.wav'],input=raw)
    return f'{k}: loop {s/SR:.1f}..{e/SR:.1f} = {len(loop)/SR:.1f}s spectral {q:.3f} wave {cc.max():.3f}'
P='dl/p/'
J=[('midnight',P+'midnight.mp3',30,110),('freeway',P+'freeway.mp3',30,120),('wednesday',P+'wednesday.ogg',30,120),('oiled',P+'oiled.mp3',30,120),('funked',P+'funked.mp3',14,64),('swagger',P+'swagger.mp3',20,110),('battle','dl/jazzbattle.ogg',25,79),('urbania',P+'urbania.mp3',25,110)]
with ProcessPoolExecutor(3) as ex:
    for r in ex.map(run,J): print(r,flush=True)
