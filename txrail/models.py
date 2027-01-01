# HD texture atlas, OBJ models, bell sound and lang of the TxDOT Railroad Crossings mod. Run from this folder.
import math, os, subprocess, wave, glob
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter
R='src/main/resources/assets/txrail/'
for d in ('models','textures/items','textures/blocks','sounds','lang'): os.makedirs(R+d,exist_ok=True)
rng=np.random.default_rng(7)
T=256; W,H=1024,2048
atlas=Image.new('RGB',(W,H),(255,0,255))
def noise(w,h,base,amp,blur=0.0,sx=1,sy=1):
    n=rng.normal(0,1,(max(1,h//sy),max(1,w//sx)))
    n=np.array(Image.fromarray(((n*40)+128).clip(0,255).astype('uint8')).resize((w,h),Image.BILINEAR),float)-128
    a=np.array(base,float)[None,None,:]+(n/40*amp)[:,:,None]
    im=Image.fromarray(a.clip(0,255).astype('uint8'))
    return im.filter(ImageFilter.GaussianBlur(blur)) if blur else im
def speck(im,count,cols,r=(1,3)):
    d=ImageDraw.Draw(im)
    for _ in range(count):
        x,y=rng.integers(0,im.width),rng.integers(0,im.height); s=int(rng.integers(*r))
        d.ellipse([x,y,x+s,y+s],fill=tuple(cols[int(rng.integers(len(cols)))]))
    return im
MATS={}
def tile(name,im):
    i=len(MATS); x,y=i%4*T,i//4*T; atlas.paste(im,(x,y)); MATS[name]=(x,y,T,T)
def steel():
    im=noise(T,T,(170,175,181),7,sx=2,sy=24)
    return speck(im,500,[(190,194,199),(148,152,158),(182,186,192)],(1,4))
tile('steel',steel())
tile('dark',speck(noise(T,T,(27,27,30),4),200,[(44,44,48),(16,16,18)]))
tile('white',speck(noise(T,T,(238,238,234),4),120,[(222,222,216)]))
tile('red',speck(noise(T,T,(192,30,40),6),200,[(170,24,32),(210,50,58)]))
tile('concrete',speck(noise(T,T,(166,163,154),9),2600,[(120,118,112),(196,192,182),(142,138,130)]))
def wood():
    im=noise(T,T,(88,64,45),14,sx=1,sy=40).rotate(90)
    d=ImageDraw.Draw(im)
    for _ in range(40):
        y=rng.integers(0,T); x=rng.integers(0,T); d.line([x,y,x+rng.integers(30,120),y+rng.integers(-2,3)],fill=(52,37,26),width=2)
    return im
tile('wood',wood())
tile('rust',speck(noise(T,T,(112,70,48),13,0.6),1500,[(140,86,52),(82,52,40),(160,104,62)],(1,5)))
tile('shine',noise(T,T,(196,196,198),10,sx=1,sy=48))
def lens(core,rim):
    y,x=np.mgrid[0:T,0:T]; r=np.hypot(x-128,y-128)/128
    a=np.array(core,float)*(1-np.clip(r,0,1))[:,:,None]+np.array(rim,float)*np.clip(r,0,1)[:,:,None]
    a*=1-0.10*((x//12+y//12)%2)[:,:,None]
    return Image.fromarray(a.clip(0,255).astype('uint8'))
tile('lamp_on',lens((255,130,90),(235,14,10)))
tile('lamp_off',lens((120,24,22),(52,8,8)))
def cabinet():
    im=noise(T,T,(200,204,207),5,sx=2,sy=16)
    return speck(im,160,[(176,178,178),(150,120,96)],(1,2))
tile('cabinet',cabinet())
tile('yellow',speck(noise(T,T,(242,192,26),5),150,[(210,164,20)]))
tile('grey',speck(noise(T,T,(112,116,122),7,sx=3,sy=3),300,[(90,94,100),(134,138,144)]))
tile('brass',speck(noise(T,T,(150,138,112),10,sx=1,sy=30),300,[(188,172,132),(104,96,80)]))
def vent():
    im=noise(T,T,(188,192,196),4); d=ImageDraw.Draw(im)
    for y in range(20,240,22): d.rectangle([18,y,238,y+9],fill=(70,74,80)); d.line([18,y+10,238,y+10],fill=(225,228,232),width=3)
    return im
tile('vent',vent())
def grate():
    im=Image.new('RGB',(T,T),(64,66,72)); d=ImageDraw.Draw(im)
    for k in range(0,T,32): d.line([k,0,k,T],fill=(160,164,170),width=8); d.line([0,k,T,k],fill=(150,154,160),width=5)
    return im
tile('grate',grate())
# second half: crossing surfaces (one metre of track each) and crossbuck blades
def panel_concrete():
    im=speck(noise(512,512,(171,166,155),8),7000,[(132,128,120),(200,195,183),(150,144,132)],(1,4)); d=ImageDraw.Draw(im)
    d.rectangle([0,0,511,7],fill=(74,68,60)); d.rectangle([0,504,511,511],fill=(104,98,90))
    d.rectangle([0,0,9,511],fill=(128,104,86)); d.rectangle([502,0,511,511],fill=(128,104,86))
    for x in (110,402):
        for y in (96,416):
            d.ellipse([x-30,y-30,x+30,y+30],fill=(188,184,174)); d.ellipse([x-20,y-20,x+20,y+20],fill=(60,54,48)); d.ellipse([x-9,y-9,x+9,y+9],fill=(120,86,60))
    return im
def panel_rubber():
    im=speck(noise(512,512,(46,45,45),5),2500,[(66,64,62),(30,30,30)]); d=ImageDraw.Draw(im)
    for y in range(16,512,48):
        for x in range(16+(y//48%2)*24,512,48): d.polygon([(x,y-9),(x+15,y),(x,y+9),(x-15,y)],fill=(64,62,60))
    d.rectangle([0,0,511,6],fill=(14,14,14))
    for x in (70,440):
        for y in (60,450): d.ellipse([x-16,y-16,x+16,y+16],fill=(18,18,18)); d.ellipse([x-6,y-6,x+6,y+6],fill=(104,92,80))
    return im
def panel_plank():
    im=wood().resize((512,512)); d=ImageDraw.Draw(im)
    for x in range(0,512,128):
        d.rectangle([x,0,x+6,511],fill=(34,24,16))
        for y in (40,470): d.ellipse([x+56,y-9,x+74,y+9],fill=(60,56,52))
    return im
for i,(n,f) in enumerate((('panel_concrete',panel_concrete),('panel_rubber',panel_rubber),('panel_plank',panel_plank))):
    x,y=i%2*512,1024+i//2*512; atlas.paste(f(),(x,y)); MATS[n]=(x,y,512,512)
FONTS=glob.glob('/usr/share/fonts/**/DejaVuSansCondensed-Bold.ttf',recursive=True)+glob.glob('/usr/share/fonts/**/*Bold*.ttf',recursive=True)
def blade(text,board,ink):
    im=noise(1024,180,board,3); d=ImageDraw.Draw(im)
    f=ImageFont.truetype(FONTS[0],150)
    def word(w,x0,x1):
        b=f.getbbox(w); g=Image.new('L',(b[2]-b[0],b[3]-b[1]),0); ImageDraw.Draw(g).text((-b[0],-b[1]),w,font=f,fill=255)
        g=g.resize((x1-x0,130),Image.LANCZOS); im.paste(Image.new('RGB',g.size,ink),(x0,25),g)
    if text=='RR': word('RAIL',60,400); word('ROAD',624,964)
    else: word('CROSSING',60,964)
    d.rectangle([0,0,1023,179],outline=ink,width=7)
    return im
y=1536+0
for n,text,board,ink in (('rr_white','RR',(240,240,236),(16,16,18)),('x_white','X',(240,240,236),(16,16,18))):
    atlas.paste(blade(text,board,ink),(0,y)); MATS[n]=(0,y,1024,180); y+=190
for n,text,board,ink in (('rr_black','RR',(22,22,25),(240,240,236)),):
    atlas.paste(blade(text,board,ink),(0,y)); MATS[n]=(0,y,1024,120+0); atlas.paste(blade(text,board,ink).resize((1024,120)),(0,y)); y+=128
atlas.paste(blade('X',(22,22,25),(240,240,236)).resize((512,90)),(512,1536-0+ -0) ) if False else None
# panel_plank sits in the lower left quarter of the second row, leaving the lower right for the black CROSSING blade
atlas.paste(blade('X',(22,22,25),(240,240,236)).resize((512,90)),(512,1536)) ; MATS['x_black']=(512,1536,512,90)
for n,dy in (('rr_white',1640),('x_white',1750)):
    text='RR' if n=='rr_white' else 'X'
    atlas.paste(blade(text,(240,240,236),(16,16,18)).resize((512,90)),(512,dy)); MATS[n]=(512,dy,512,90)
atlas.paste(blade('RR',(22,22,25),(240,240,236)).resize((512,90)),(512,1860)); MATS['rr_black']=(512,1860,512,90)
atlas.save(R+'textures/parts.png')

class Mesh:
    def __init__(s): s.f=[]
    def poly(s,pts,m,uv=None):
        pts=[np.array(p,float) for p in pts]
        n=np.cross(pts[1]-pts[0],pts[2]-pts[0]); n=n/(np.linalg.norm(n) or 1)
        x,y,w,h=MATS[m]
        if uv is None:
            k=int(np.argmax(np.abs(n))); ax=[(2,1),(0,2),(0,1)][k]
            c=np.array([[p[ax[0]],p[ax[1]]] for p in pts]); lo=c.min(0); ext=c.max(0)-lo
            c=(c-lo)/max(1.0,ext.max())
            uv=[(a,1-b) for a,b in c]
        px=[(x+1+a*(w-2), y+1+b*(h-2)) for a,b in uv]
        s.f.append((pts,n,[(a/W,1-b/H) for a,b in px],m)); return s
    def box(s,x0,y0,z0,x1,y1,z1,m):
        p=lambda a,b,c:((x0,x1)[a],(y0,y1)[b],(z0,z1)[c])
        for q in ([(0,0,1),(1,0,1),(1,1,1),(0,1,1)],[(1,0,0),(0,0,0),(0,1,0),(1,1,0)],[(0,1,1),(1,1,1),(1,1,0),(0,1,0)],
                  [(0,0,0),(1,0,0),(1,0,1),(0,0,1)],[(1,0,1),(1,0,0),(1,1,0),(1,1,1)],[(0,0,0),(0,0,1),(0,1,1),(0,1,0)]):
            s.poly([p(*i) for i in q],m)
        return s
    def add(s,o,dx=0,dy=0,dz=0,ry=0,rz=0,sc=1.0):
        a,b=math.radians(ry),math.radians(rz)
        Y=np.array([[math.cos(a),0,math.sin(a)],[0,1,0],[-math.sin(a),0,math.cos(a)]])
        Z=np.array([[math.cos(b),-math.sin(b),0],[math.sin(b),math.cos(b),0],[0,0,1]])
        M_=Y@Z
        for pts,n,uv,m in o.f: s.f.append(([M_@(p*sc)+(dx,dy,dz) for p in pts],M_@n,uv,m))
        return s
    def turn(s,a,b,m):
        n=len(a)
        for i in range(n): s.poly([a[i],a[(i+1)%n],b[(i+1)%n],b[i]],m)
        return s
    def cyl(s,r0,r1,y0,y1,m,n=20,cx=0,cz=0):
        a=[(cx+r0*math.sin(2*math.pi*i/n),y0,cz+r0*math.cos(2*math.pi*i/n)) for i in range(n)]
        b=[(cx+r1*math.sin(2*math.pi*i/n),y1,cz+r1*math.cos(2*math.pi*i/n)) for i in range(n)]
        s.turn(a,b,m); s.poly(b,m); s.poly(a[::-1],m); return s
    def disc(s,r,z0,z1,m,n=28,cx=0,cy=0):
        a=[(cx+r*math.cos(2*math.pi*i/n),cy+r*math.sin(2*math.pi*i/n),z0) for i in range(n)]
        b=[(x,y,z1) for x,y,_ in a]
        s.turn(a,b,m); s.poly(b,m); s.poly(a[::-1],m); return s
    def bar(s,p,q,w,m):
        p,q=np.array(p,float),np.array(q,float); d=q-p; d/=np.linalg.norm(d)
        u=np.cross(d,(0,0,1) if abs(d[2])<.9 else (0,1,0)); u/=np.linalg.norm(u); v=np.cross(d,u)
        ring=lambda c:[tuple(c+(u*a+v*b)*w/2) for a,b in ((1,1),(-1,1),(-1,-1),(1,-1))]
        s.turn(ring(p),ring(q),m); s.poly(ring(q),m); return s.poly(ring(p)[::-1],m)
    def save(s,name):
        with open(R+f'models/{name}.obj','w') as f:
            k=1; faces=[]
            for pts,n,uv,m in s.f:
                for p,t in zip(pts,uv):
                    f.write('v %.4f %.4f %.4f\nvt %.5f %.5f\nvn %.3f %.3f %.3f\n'%(*p,*t,*n))
                for i in range(1,len(pts)-1): faces.append((k,k+i,k+i+1))
                k+=len(pts)
            f.write('g %s\n'%name)
            for t in faces: f.write('f '+' '.join(f'{i}/{i}/{i}' for i in t)+'\n')
        return s
M=Mesh
def bolts(m,r,y,n,s=0.03,cx=0,cz=0):
    for i in range(n):
        a=2*math.pi*(i+0.5)/n; m.cyl(s,s,y,y+0.05,'grey',6,cx+r*math.sin(a),cz+r*math.cos(a))
    return m
# ---------------- parts
base=M().box(-.42,0,-.42,.42,.16,.42,'concrete').box(-.34,.16,-.34,.34,.24,.34,'concrete').cyl(.2,.2,.24,.28,'grey').cyl(.17,.12,.28,.48,'steel')
bolts(base,.17,.28,8,.022); base.box(-.1,.34,.1,.1,.46,.17,'grey'); base.save('mast_base')
pole=M().cyl(.085,.085,0,1,'steel').save('pole')
cap=M().cyl(.11,.11,0,.06,'steel').cyl(.08,.02,.06,.14,'steel').cyl(.02,.02,.14,.22,'grey').save('cap')
# one lamp head facing +z: backplate with rim, housing, hood
head=M().disc(.36,.13,.165,'dark').disc(.22,.02,.13,'dark').disc(.17,-.01,.02,'grey').disc(.235,.165,.215,'grey').disc(.2,.215,.22,'dark')
for i in range(16):
    a0,a1=math.radians(-15+i*13.2),math.radians(-15+(i+1)*13.2)
    def P(a,z,r): return (r*math.cos(a),r*math.sin(a),z)
    e0=.40+.14*max(0,math.sin(a0)); e1=.40+.14*max(0,math.sin(a1))
    head.poly([P(a0,.215,.235),P(a1,.215,.235),P(a1,e1,.25),P(a0,e0,.25)],'dark')
    head.poly([P(a0,e0,.262),P(a1,e1,.262),P(a1,.215,.247),P(a0,.215,.247)],'dark')
for a in (45,135,225,315): head.disc(.018,.165,.185,'steel',8,.3*math.cos(math.radians(a)),.3*math.sin(math.radians(a)))
head.save('lamp')
M().disc(.19,.218,.232,'lamp_on').save('lens_on'); M().disc(.19,.218,.232,'lamp_off').save('lens_off')
lbar=M().bar((-.5,0,0),(.5,0,0),.075,'steel').box(-.11,-.12,-.12,.11,.12,.12,'grey').box(-.52,-.06,-.04,-.44,.06,.06,'grey').box(.44,-.06,-.04,.52,.06,.06,'grey').save('lamp_bar')
LAMP_X=.48
def lamp_pair(m,x,y,z,front=True,back=True):
    m.add(lbar,x,y,z)
    for on,ry in ((front,0),(back,180)):
        if not on: continue
        for cx in (-LAMP_X,LAMP_X): m.add(head,x+(cx if ry==0 else -cx),y,z,ry=ry)
    return m
def xbuck(black):
    k='black' if black else 'white'; b=M()
    for i,(ang,tex) in enumerate(((-45,'rr_'+k),(45,'x_'+k))):
        L,Hh,z=1.18,.17,.0+i*.03
        t=M()
        t.box(-L,-Hh,z,L,Hh,z+.012,'white' if not black else 'dark')
        t.poly([(-L,-Hh,z+.014),(L,-Hh,z+.014),(L,Hh,z+.014),(-L,Hh,z+.014)],tex,[(0,1),(1,1),(1,0),(0,0)])
        t.poly([(L,-Hh,z-.002),(-L,-Hh,z-.002),(-L,Hh,z-.002),(L,Hh,z-.002)],tex,[(0,1),(1,1),(1,0),(0,0)])
        for bx in (-.08,.08): t.disc(.022,z+.012,z+.028,'grey',8,bx,0)
        b.add(t,rz=ang)
    b.box(-.09,-.22,-.09,.09,.22,0,'grey')
    return b
buck_w=xbuck(False).save('crossbuck_white'); buck_k=xbuck(True).save('crossbuck_black')
def bell():
    g=M().cyl(.05,.05,0,.14,'grey').cyl(.1,.1,.08,.12,'steel').cyl(.27,.265,.14,.18,'brass',24).cyl(.265,.22,.18,.28,'brass',24).cyl(.22,.13,.28,.36,'brass',24).cyl(.13,.04,.36,.40,'brass',24).cyl(.035,.035,.40,.45,'dark')
    g.box(.24,.04,-.05,.34,.17,.05,'dark').bar((.06,.06,0),(.28,.1,0),.035,'dark')
    return g
bel=bell().save('bell')
# gate mechanism: cast case on the mast with its crank shaft toward +z
g=M().box(-.22,-.42,-.25,.22,.36,.25,'steel').box(-.25,.36,-.28,.25,.42,.28,'grey').box(-.18,-.34,.25,.18,.22,.275,'grey').disc(.11,.25,.46,'dark',cy=0).disc(.06,.46,.5,'brass',12)
for a in (-.15,.15):
    for b_ in (-.3,.18): g.disc(.018,.275,.29,'dark',8,a,b_)
g.bar((-.18,-.42,0),(-.1,-1.05,0),.05,'dark').box(-.3,-.55,-.14,.3,-.5,.14,'grey')
g.save('gate_box')
# moving parts of a gate, shaft at the origin, arm toward +x
for m in ('white','red'):
    a=M().poly([(0,-.075,.032),(.5,-.075,.032),(.5,.075,.032),(0,.075,.032)],m).box(0,-.075,-.032,.5,.075,.031,m)
    a.box(0,.075,-.012,.5,.09,.012,'grey'); a.save('arm_'+m)
M().box(-.03,.075,-.04,.03,.11,.04,'dark').disc(.055,-.045,.045,'lamp_on',14,0,.16).save('arm_light')
M().box(-.03,.075,-.04,.03,.11,.04,'dark').disc(.055,-.045,.045,'lamp_off',14,0,.16).save('arm_light_off')
cw=M().box(-.12,-.1,-.06,.12,.1,.06,'grey').bar((0,0,0),(.55,0,0),.13,'steel')
for z in (-.13,.13):
    cw.bar((0,0,z),(-.82,-.05,z),.075,'steel')
    for i,h in enumerate((.25,.22,.19)): cw.box(-1.1+i*.13,-h-.05,z-.055,-.98+i*.13,h-.05,z+.055,'dark')
cw.bar((0,0,-.13),(0,0,.13),.07,'grey').save('counterweight')
# ---------------- cantilever
def mast_tall(h):
    m=M().box(-.6,0,-.6,.6,.25,.6,'concrete').cyl(.34,.34,.25,.31,'grey').cyl(.2,.17,.31,h,'steel',24)
    bolts(m,.28,.31,10,.03)
    for y in (1.4,3.2,5.0): m.cyl(.215,.215,y,y+.07,'grey',24)
    for x in (-.14,.14): m.bar((x,.5,-.36),(x,h-.2,-.36),.035,'grey')
    for i in range(int((h-.8)/.28)): m.bar((-.14,.55+i*.28,-.36),(.14,.55+i*.28,-.36),.025,'grey')
    for y in (1.0,3.0,5.0): m.bar((0,y,-.36),(0,y,-.18),.04,'grey')
    return m
ARM=7.5; Y0,Y1,D=5.35,6.3,.34
def truss():
    m=M(); n=8; s=ARM/n
    for z in (-D,D):
        m.bar((0,Y0,z),(-ARM,Y0,z),.095,'steel').bar((0,Y1,z),(-ARM,Y1,z),.095,'steel')
        for i in range(n+1):
            x=-i*s; m.bar((x,Y0,z),(x,Y1,z),.06,'steel')
            if i<n: m.bar((x,Y0 if i%2==0 else Y1,z),(x-s,Y1 if i%2==0 else Y0,z),.05,'steel')
        m.bar((0,Y0+.42,z),(-ARM,Y0+.42,z),.03,'grey')
    for i in range(n+1):
        x=-i*s
        for y in (Y0,Y1): m.bar((x,y,-D),(x,y,D),.05,'steel')
        if i<n: m.bar((x,Y1,-D),(x-s,Y1,D),.035,'steel')
    m.box(-ARM,Y0+.05,-D+.06,-.2,Y0+.07,D-.06,'grate')
    m.box(-.26,Y0-.15,-.42,.26,Y0,.42,'grey').box(-.26,Y1-.08,-.42,.26,Y1+.06,.42,'grey')
    m.bar((-.1,Y0-1.3,0),(-1.7,Y0,0),.09,'steel')
    return m
HANG=(-3.4,-6.6); HANGY=Y0-.12
def flat(m,y,z): return m
def hanger(m,x):
    m.bar((x,Y0,D),(x,HANGY,D),.07,'steel').bar((x,Y0,-D),(x,HANGY,-D),.07,'steel').bar((x,HANGY,-D-.05),(x,HANGY,D+.05),.07,'grey'); return m
def junction(m,y): return m.box(.17,y,-.1,.33,y+.32,.1,'grey')
junction(mast_tall(6.5),1.7).add(truss()).add(cap,0,6.5,0).save('cantilever')
cs=junction(mast_tall(6.7),1.7).add(truss())
for x in HANG: hanger(cs,x)
cs.add(bel,0,6.68,0); cs.save('cantilever_signal')
cb=junction(mast_tall(6.7),1.7).add(truss())
cb.add(bel,0,6.68,0); cb.save('cantilever_crossbuck')
# ---------------- one-block posts
def post(h=4.3):
    m=M().add(base).cyl(.095,.095,.45,h,'steel',20)
    junction(m,1.55) if False else m.box(.08,1.5,-.09,.2,1.85,.09,'grey')
    m.cyl(.115,.115,2.4,2.46,'grey').cyl(.115,.115,3.3,3.36,'grey')
    return m
fp=post(); fp.add(bel,0,4.28,0); fp.save('flasher_post')
gp=post(); gp.add(bel,0,4.28,0); gp.add(g,0,1.1,0); gp.save('gate_post')
def txt_plate(m,x,y,z,w,h,mat): return m.box(x-w/2,y-h/2,z,x+w/2,y+h/2,z+.02,mat)
# ---------------- signal bungalow: gabled shelter with door seams, hinges, air unit and conduit
c=M().box(-.9,0,-.65,.9,.14,.65,'concrete').box(-.72,.14,-.48,.72,2.35,.48,'cabinet')
for x in (-.72,-.3,.02,.72): c.box(x-.012,.2,.48,x+.012,2.3,.492,'grey')
for x in (-.72,.72):
    for z in (-.48,.48): c.box(x-.025,.14,z-.025,x+.025,2.35,z+.025,'steel')
for sx in (-1,1):
    c.poly([(0,2.62,-.58),(0,2.62,.58),(sx*.82,2.42,.58),(sx*.82,2.42,-.58)][::sx],'white')
    c.box(min(0,sx*.82),2.34,-.58,max(0,sx*.82),2.42,.58,'white')
for z in (-.58,.58): c.poly([(-.82,2.42,z),(.82,2.42,z),(0,2.62,z)] if z>0 else [(.82,2.42,z),(-.82,2.42,z),(0,2.62,z)],'white')
for x in (-.62,.6):
    for y in (2.08,.6): c.box(x-.03,y,.49,x+.03,y+.22,.52,'steel')
c.box(.72,1.45,-.22,.98,1.95,.24,'cabinet').poly([(.982,1.48,.22),(.982,1.48,-.2),(.982,1.92,-.2),(.982,1.92,.22)],'vent')
c.box(.16,1.16,.48,.54,1.5,.58,'cabinet').bar((.36,1.16,.53),(.36,.14,.53),.05,'grey').bar((-.66,2.0,.52),(-.66,.14,.52),.06,'grey').box(-.72,1.75,.49,-.6,2.0,.57,'white')
c.box(-.44,1.38,.49,.24,2.2,.505,'white')
c.save('cabinet')
M().box(-.05,0,-.06,.05,2.2,-.012,'steel').save('sign_post')
# ---------------- track: rail one metre long along z, ties across x (standard gauge width)
r=M().box(-.078,0,-.5,.078,.018,.5,'rust').box(-.017,.018,-.5,.017,.082,.5,'rust').box(-.04,.082,-.5,.04,.114,.5,'rust')
r.poly([(-.04,.1155,.5),(.04,.1155,.5),(.04,.1155,-.5),(-.04,.1155,-.5)],'shine'); r.save('rail')
def plates(m,y):
    for x in (-.7175,.7175):
        m.box(x-.15,y,-.11,x+.15,y+.014,.11,'rust')
        for dx in (-.115,.115):
            for dz in (-.06,.06): m.cyl(.022,.018,y+.014,y+.045,'dark',8,x+dx,dz)
    return m
plates(M().box(-1.3,0,-.13,1.3,.092,.13,'wood').box(-1.31,.01,-.1,-1.3,.08,.1,'dark').box(1.3,.01,-.1,1.31,.08,.1,'dark'),.092).save('tie_wood')
plates(M().box(-1.28,0,-.14,-.46,.092,.14,'concrete').box(-.46,0,-.1,.46,.065,.1,'concrete').box(.46,0,-.14,1.28,.092,.14,'concrete'),.092).save('tie_concrete')
plates(M().box(-1.3,.065,-.11,1.3,.092,.11,'grey').box(-1.3,0,-.11,-1.27,.065,.11,'grey').box(1.27,0,-.11,1.3,.065,.11,'grey'),.092).save('tie_steel')
b=M()
for x in (-.72,.72): b.bar((x,.2,0),(x,.95,0),.1,'steel').bar((x,.2,-.8),(x,.8,0),.08,'steel')
b.box(-1,.72,-.08,1,.95,.08,'red').box(-.5,.75,-.09,-.25,.92,.09,'white').box(.25,.75,-.09,.5,.92,.09,'white').save('bumper')
for old in ('board_white','board_black','truss'):
    if os.path.exists(R+f'models/{old}.obj'): os.remove(R+f'models/{old}.obj')
with open('src/main/java/com/txrail/Atlas.java','w') as f:
    f.write('package com.txrail;\n\n/** Where the crossing surfaces sit on the parts texture. Written by models.py. */\nfinal class Atlas {\n\n')
    f.write('    /** { left, top, right, bottom } of the rubber, concrete and plank surfaces. */\n    static final float[][] SURFACES = {\n')
    for n in ('panel_rubber','panel_concrete','panel_plank'):
        x,y,w,h=MATS[n]; f.write('        { %.6fF, %.6fF, %.6fF, %.6fF },\n'%((x+2)/W,(y+2)/H,(x+w-2)/W,(y+h-2)/H))
    f.write('    };\n}\n')
# ---------------- a strike of a mechanical crossing bell, made from scratch
sr=44100; tt=np.arange(int(sr*.62))/sr
s=sum(a*np.sin(2*np.pi*f*tt+p)*np.exp(-tt*d) for f,a,d,p in ((690,.7,6,0),(702,.5,6,1),(1388,1,8,0),(1402,.6,8,2),(2075,.7,10,0),(2760,.45,13,1),(3480,.3,17,0),(4620,.2,24,0),(6100,.12,34,0)))
s+=rng.normal(0,1,len(tt))*np.exp(-tt*600)*.8
s[:60]*=np.linspace(0,1,60); s[-2000:]*=np.linspace(1,0,2000); s=(s/np.abs(s).max()*.85*32767).astype('<i2')
with wave.open('/tmp/bell.wav','wb') as w: w.setnchannels(1); w.setsampwidth(2); w.setframerate(sr); w.writeframes(s.tobytes())
subprocess.run(['ffmpeg','-y','-loglevel','error','-i','/tmp/bell.wav','-c:a','libvorbis',R+'sounds/crossing_bell.ogg'],check=True)
open(R+'sounds.json','w').write('{ "crossing_bell": { "category": "block", "sounds": [ "crossing_bell" ] } }\n')
for old in glob.glob(R+'textures/items/*.png'):
    if not old.endswith('connector.png'): os.remove(old)
open(R+'lang/en_US.lang','w').write('''itemGroup.txrail=TxDOT Railroad Crossings
tile.txrail.gate_post.name=Gate Assembly (complete)
tile.txrail.flasher_post.name=Flasher Post (complete)
tile.txrail.cantilever.name=Cantilever
tile.txrail.cantilever_signal.name=Cantilever with Crossing Signals
tile.txrail.cantilever_crossbuck.name=Cantilever with Crossbuck
tile.txrail.mast.name=Crossing Mast Base
tile.txrail.pole.name=Crossing Pole
tile.txrail.crossbuck.name=Railroad Crossbuck, White
tile.txrail.crossbuck_black.name=Railroad Crossbuck, Black
tile.txrail.lights.name=Crossing Signal Lights
tile.txrail.gate.name=Crossing Gate
tile.txrail.bell.name=Crossing Bell
tile.txrail.control.name=Crossing Control Bungalow
tile.txrail.sign.name=Crossing Sign
tile.txrail.track_block.name=Railroad Track
item.txrail.connector.name=Crossing Wireless Connector
item.txrail.track.name=Railroad Track (right-click ground to lay, air for menu)
''')
