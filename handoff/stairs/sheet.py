import sys,glob
from PIL import Image
fs=sorted(glob.glob(sys.argv[1]+'/*.png')); a,b=int(sys.argv[2]),int(sys.argv[3]); fs=fs[a:b]; n=(len(fs)+1)//2
v=Image.new('RGB',(n*286,2*572))
for i,f in enumerate(fs): v.paste(Image.open(f).convert('RGB').resize((286,572)),(i%n*286,i//n*572))
v.save('/tmp/claude-0/v.png'); print([f.split('/')[-1] for f in fs])
