"""Extra cat poses for the prototype, drawn by the repo's own skeleton (read only) with a few poses more."""
import sys,re
sys.dont_write_bytecode=True
R='/home/user/loom/tools/pixels';sys.path.insert(0,R)
src=open(R+'/cat.py').read()
src=src.replace("    else:  # hurt: a ball with a surprised face","""    elif pose == 'slide':
        hips, chest, arch, tail = 37, 38, .6, -9
        back = [(x0 - 9, 41), (x0 - 5, 41)]
        front = [(x1 + 14, 40), (x1 + 11, 41)]
    elif pose == 'pounce':
        hips, chest, arch, tail = 25, 27, -1.2, -7
        back = [(x0 - 11, 26), (x0 - 9, 30)]
        front = [(x1 + 14, 27), (x1 + 13, 32)]
    elif pose == 'crouch':
        hips, chest, arch, tail = 32, 35, .5, math.sin(frame) * 3
        back = [(x0 + 2, 40.5), (x0 + 6, 40.5)]
        front = [(x1 + 6, 40.5), (x1 + 3, 40.5)]
    elif pose in ('sit', 'paw', 'push'):
        x0, x1 = 15, 25
        hips, chest, arch, tail = 35, 25, 0, -1 + frame * 2
        back = [(x0 + 7, 40.5), (x0 + 11, 40.5)]
        front = [(x1 + 4, 40.5), (x1 + 1, 40.5)]
        if pose == 'paw':
            front = [(x1 + 11, 29), (x1 + 1, 40.5)]
        if pose == 'push':
            front = [(x1 + 16, 33), (x1 + 1, 40.5)]
    else:  # hurt: a ball with a surprised face""")
src=src.replace("    hy = cy\n","    if pose == 'slide': cx, cy = x1 + 9, chest - 6\n    if pose == 'pounce': cx, cy = x1 + 8.5, chest - 6\n    hy = cy\n",1)
src=src.replace("1.5 if pose in ('fall', 'hurt')","1.5 if pose in ('fall', 'hurt', 'slide', 'pounce')")
src=src.replace("    if pose != 'hurt':\n        fx","    if FISH and pose != 'hurt':\n        fx")
ns={'__name__':'cat2','FISH':False};exec(compile(src,'cat2','exec'),ns)
import things
from PIL import Image
sp=[]
P=[('run',f) for f in range(8)]+[(p,0) for p in ('rise','top','fall','land','hurt','slide','pounce')]+[('crouch',f) for f in range(3)]+[('sit',0),('sit',1),('paw',0),('push',0)]
for p,f in P:
    im,h=ns['cat']('black_cat',p,f)
    im=things.ringed(im,'#8d7cc8'); sp.append((f'c_{p}{f}',im,h[0]+2,h[1]+2))
W=62*8;sheet=Image.new('RGBA',(W,50*4),(0,0,0,0));L=[]
for i,(n,im,hx,hy) in enumerate(sp):
    assert im.size==(62,50);x,y=i%8*62,i//8*50;sheet.paste(im,(x,y));L.append(f'{n} {x} {y} 62 50 32 44 {hx} {hy}')
sheet.save('page/more.png',optimize=True);open('page/more.txt','w').write('\n'.join(L)+'\n')
v=Image.new('RGBA',sheet.size,(150,120,170,255));v.alpha_composite(sheet);v.resize((W*3,600),0).convert('RGB').save('v.png')
