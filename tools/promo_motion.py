"""Frames of the finished mp4 every 0.1 s (video seconds) into docs/promo/tiktok/frames/<id>_motion_<name>.jpg:
    python tools/promo_motion.py <id> <name> <from> <to> [<from> <to> ...]
"""
import sys,io,pathlib
sys.stdout.reconfigure(encoding="utf-8")
sys.path.insert(0,'tools')
import promo_render as r
from PIL import Image,ImageDraw
vid=sys.argv[1]; name=sys.argv[2]
v=next(pathlib.Path('docs/promo/tiktok').glob(vid+'_*.mp4'))
ranges=[(float(a),float(b)) for a,b in zip(sys.argv[3::2],sys.argv[4::2])]
w,h,cols=216,384,10
groups=[[a+i*0.1 for i in range(int(round((b-a)*10))+1)] for a,b in ranges]
rows=sum((len(g)+cols-1)//cols for g in groups)
s=Image.new('RGB',(cols*(w+4),rows*(h+26)+8*len(groups)),'white'); d=ImageDraw.Draw(s); f=r.font(20,'Regular'); y=0
for g in groups:
    raw=r.run_ffmpeg(['-ss',f'{g[0]:.3f}','-i',str(v),'-t',f'{g[-1]-g[0]+0.05:.3f}','-vf',f'fps=10:round=up,scale={w}:{h}','-f','rawvideo','-pix_fmt','rgb24','-'])
    n=len(raw)//(w*h*3)
    for i,t in enumerate(g):
        if i>=n: break
        x,yy=(i%cols)*(w+4),y+(i//cols)*(h+26)
        s.paste(Image.frombytes('RGB',(w,h),raw[i*w*h*3:(i+1)*w*h*3]),(x,yy)); d.text((x+4,yy+h),f'{t:.1f}秒',fill='black',font=f)
    y+=((len(g)+cols-1)//cols)*(h+26)+8
out=f'docs/promo/tiktok/frames/{vid}_motion_{name}.jpg'
s.save(out,quality=82); print(out,s.size)
