import sys,glob
from PIL import Image
tag,cols,w=sys.argv[1],int(sys.argv[2]),int(sys.argv[3]);f=sorted(glob.glob(f'out/{tag}-*.png'),key=lambda p:float(p.split('-')[-1][:-4]) if 'start' not in p else -1)
if len(sys.argv)>4:a,b=map(int,sys.argv[4].split(':'));f=f[a:b]
im=[Image.open(x).convert('RGB') for x in f];h=int(im[0].height*w/im[0].width);o=Image.new('RGB',((w+6)*cols,(h+6)*-(-len(im)//cols)))
for i,x in enumerate(im):o.paste(x.resize((w,h),Image.LANCZOS),((w+6)*(i%cols),(h+6)*(i//cols)))
o.save('sheet.png');print(len(im))
