# OBJ models, palette texture, bell sound, icons and lang of the TxDOT Railroad Crossings mod.
import math, os, subprocess, wave
import numpy as np
from PIL import Image, ImageDraw
R='src/main/resources/assets/txrail/'
for d in ('models','textures/items','textures/blocks','sounds','lang'): os.makedirs(R+d,exist_ok=True)
COL=dict(steel=(176,180,186),dark=(24,24,27),white=(242,242,240),red=(200,32,42),concrete=(154,154,148),wood=(86,62,44),
 rust=(128,78,50),shine=(190,188,186),lamp_on=(255,36,24),lamp_off=(74,13,13),cabinet=(202,205,209),yellow=(245,197,24),
 grey=(110,113,118),tie=(160,158,150),brass=(168,140,70),spare=(255,0,255))
NAMES=list(COL); pal=Image.new('RGB',(64,16))
for i,n in enumerate(NAMES): pal.paste(COL[n],(i*4,0,i*4+4,16))
pal.save(R+'textures/parts.png')

class Mesh:
    def __init__(s): s.v=[]; s.f=[]
    def poly(s,pts,m):
        a,b,c=(np.array(p,float) for p in pts[:3]); n=np.cross(b-a,c-a); n=n/(np.linalg.norm(n) or 1)
        k=len(s.v); s.v+=[(p,n,m) for p in pts]
        s.f+=[(k,k+i,k+i+1) for i in range(1,len(pts)-1)]
        return s
    def box(s,x0,y0,z0,x1,y1,z1,m):
        p=lambda a,b,c:((x0,x1)[a],(y0,y1)[b],(z0,z1)[c])
        for q in ([(0,0,1),(1,0,1),(1,1,1),(0,1,1)],[(1,0,0),(0,0,0),(0,1,0),(1,1,0)],[(0,1,1),(1,1,1),(1,1,0),(0,1,0)],
                  [(0,0,0),(1,0,0),(1,0,1),(0,0,1)],[(1,0,1),(1,0,0),(1,1,0),(1,1,1)],[(0,0,0),(0,0,1),(0,1,1),(0,1,0)]):
            s.poly([p(*i) for i in q],m)
        return s
    def turn(s,ring0,ring1,m):
        n=len(ring0)
        for i in range(n): s.poly([ring0[i],ring0[(i+1)%n],ring1[(i+1)%n],ring1[i]],m)
        return s
    def cyl(s,r0,r1,y0,y1,m,n=12,cx=0,cz=0):
        a=[(cx+r0*math.sin(2*math.pi*i/n),y0,cz+r0*math.cos(2*math.pi*i/n)) for i in range(n)]
        b=[(cx+r1*math.sin(2*math.pi*i/n),y1,cz+r1*math.cos(2*math.pi*i/n)) for i in range(n)]
        s.turn(a,b,m); s.poly(b,m); s.poly(a[::-1],m); return s
    def disc(s,r,z0,z1,m,n=20,cx=0,cy=0):
        a=[(cx+r*math.cos(2*math.pi*i/n),cy+r*math.sin(2*math.pi*i/n),z0) for i in range(n)]
        b=[(x,y,z1) for x,y,_ in a]
        s.turn(a,b,m); s.poly(b,m); s.poly(a[::-1],m); return s
    def bar(s,p,q,w,m):
        p,q=np.array(p,float),np.array(q,float); d=q-p; d/=np.linalg.norm(d)
        u=np.cross(d,(0,0,1) if abs(d[2])<.9 else (0,1,0)); u/=np.linalg.norm(u); v=np.cross(d,u)
        ring=lambda c:[tuple(c+(u*a+v*b)*w/2) for a,b in ((1,1),(-1,1),(-1,-1),(1,-1))]
        return s.turn(ring(p),ring(q),m)
    def save(s,name):
        with open(R+f'models/{name}.obj','w') as f:
            for p,_,_ in s.v: f.write('v %.4f %.4f %.4f\n'%tuple(p))
            for _,_,m in s.v: f.write('vt %.4f 0.5\n'%((NAMES.index(m)*4+2)/64))
            for _,n,_ in s.v: f.write('vn %.4f %.4f %.4f\n'%tuple(n))
            f.write('g %s\n'%name)
            for t in s.f: f.write('f '+' '.join(f'{i+1}/{i+1}/{i+1}' for i in t)+'\n')

M=Mesh
M().box(-.38,0,-.38,.38,.22,.38,'concrete').cyl(.16,.14,.22,.34,'grey').save('mast_base')
M().cyl(.085,.085,0,1,'steel').save('pole')
M().cyl(.12,.12,0,.05,'steel').cyl(.07,.02,.05,.16,'steel').save('cap')
# one lamp: backplate, visor hood, arm to the bar
h=M().disc(.34,.14,.18,'dark').disc(.23,.18,.24,'grey')
for i in range(10):
    a0,a1=math.radians(10+i*16),math.radians(10+(i+1)*16)
    P=lambda a,z,r=.25:(r*math.cos(a),r*math.sin(a),z)
    h.poly([P(a0,.22),P(a1,.22),P(a1,.46),P(a0,.46)],'dark').poly([P(a0,.46,.262),P(a1,.46,.262),P(a1,.22,.262),P(a0,.22,.262)],'dark')
h.save('lamp')
M().disc(.18,.24,.255,'lamp_on').save('lens_on'); M().disc(.18,.24,.255,'lamp_off').save('lens_off')
M().box(-.55,-.04,.08,.55,.04,.16,'dark').box(-.08,-.1,-.08,.08,.1,.14,'grey').save('lamp_bar')
M().box(-.18,.15,-.22,.18,.85,.22,'grey').box(-.2,.85,-.24,.2,.9,.24,'steel').disc(.09,.22,.34,'dark',cy=.55).save('gate_box')
for m in ('white','red'):
    M().box(0,-.08,-.04,.5,.08,.04,m).save('arm_'+m)
M().disc(.05,.04,.1,'red',cx=.25).save('arm_light')
M().bar((0,0,0),(-.8,0,0),.09,'steel').box(-1.05,-.24,-.09,-.65,.24,.09,'grey').save('counterweight')
g=M().cyl(.05,.05,0,.2,'grey').cyl(.25,.24,.2,.24,'brass',16).cyl(.24,.17,.24,.34,'brass',16).cyl(.17,.03,.34,.42,'brass',16).box(.27,.14,-.04,.33,.3,.04,'dark').box(0,.1,-.03,.3,.15,.03,'dark'); g.save('bell')
t=M()
for z in (-.3,.3):
    t.bar((0,0,z),(1,0,z),.09,'steel').bar((0,.9,z),(1,.9,z),.09,'steel').bar((0,0,z),(0,.9,z),.06,'steel').bar((0,0,z),(1,.9,z),.05,'steel')
t.bar((0,.9,-.3),(0,.9,.3),.05,'steel').bar((0,0,-.3),(0,0,.3),.05,'steel').box(0,.02,-.25,1,.04,.25,'grey').save('truss')
M().box(-1.05,-.17,-.012,1.05,.17,.012,'white').save('board_white'); M().box(-1.05,-.17,-.012,1.05,.17,.012,'dark').save('board_black')
M().box(-.75,0,-.55,.75,.1,.55,'concrete').box(-.65,.1,-.45,.65,2.3,.45,'cabinet').box(-.72,2.3,-.52,.72,2.42,.52,'white').box(-.01,.15,.45,.01,2.25,.46,'grey').box(.65,1.5,-.2,.8,1.95,.2,'white').box(.25,.95,.45,.5,1.2,.52,'grey').box(-.36,1.3,.45,.36,2.15,.47,'white').save('cabinet')
M().box(-.05,0,-.06,.05,2.2,-.012,'steel').save('sign_post')
# track: rail one metre long along z, ties across x (standard gauge width)
r=M().box(-.075,0,-.5,.075,.02,.5,'rust').box(-.015,.02,-.5,.015,.085,.5,'rust').box(-.037,.085,-.5,.037,.12,.5,'rust').poly([(-.036,.1205,.5),(.036,.1205,.5),(.036,.1205,-.5),(-.036,.1205,-.5)],'shine'); r.save('rail')
def plates(m,y):
    for x in (-.7175,.7175):
        m.box(x-.14,y,-.11,x+.14,y+.015,.11,'rust')
        for dx in (-.11,.11): m.box(x+dx-.02,y+.015,-.02,x+dx+.02,y+.045,.02,'dark')
    return m
plates(M().box(-1.3,0,-.13,1.3,.1,.13,'wood'),.1).save('tie_wood')
plates(M().box(-1.28,0,-.14,-.5,.1,.14,'tie').box(-.5,0,-.11,.5,.07,.11,'tie').box(.5,0,-.14,1.28,.1,.14,'tie'),.1).save('tie_concrete')
plates(M().box(-1.3,.07,-.11,1.3,.1,.11,'grey').box(-1.3,0,-.11,-1.27,.07,.11,'grey').box(1.27,0,-.11,1.3,.07,.11,'grey'),.1).save('tie_steel')
b=M()
for x in (-.72,.72): b.bar((x,.2,0),(x,.95,0),.1,'steel').bar((x,.2,-.8),(x,.8,0),.08,'steel')
b.box(-1,.72,-.08,1,.95,.08,'red').box(-.5,.75,-.09,-.25,.92,.09,'white').box(.25,.75,-.09,.5,.92,.09,'white').save('bumper')

# a single strike of a mechanical crossing bell, made from scratch
sr=44100; tt=np.arange(int(sr*.6))/sr
s=sum(a*np.sin(2*np.pi*f*tt)*np.exp(-tt*d) for f,a,d in ((760,1,7),(1525,.8,9),(2090,.6,11),(2730,.5,14),(3640,.3,18),(5150,.2,30)))
s[:200]*=np.linspace(0,1,200); s=(s/np.abs(s).max()*.8*32767).astype('<i2')
with wave.open('/tmp/bell.wav','wb') as w: w.setnchannels(1); w.setsampwidth(2); w.setframerate(sr); w.writeframes(s.tobytes())
subprocess.run(['ffmpeg','-y','-loglevel','error','-i','/tmp/bell.wav','-c:a','libvorbis',R+'sounds/crossing_bell.ogg'],check=True)
open(R+'sounds.json','w').write('{ "crossing_bell": { "category": "block", "sounds": [ "crossing_bell" ] } }\n')

W,K,S,Rd=(242,242,240,255),(23,23,26,255),(170,173,178,255),(200,32,42,255)
def icon(name,fn):
    im=Image.new('RGBA',(32,32),(0,0,0,0)); fn(ImageDraw.Draw(im)); im.save(R+f'textures/items/{name}.png')
pole=lambda d:d.rectangle([14,0,17,31],fill=S)
def buck(d,board,ink):
    pole(d)
    for l in ([4,4,27,20],[27,4,4,20]):
        d.line(l,fill=ink,width=8); d.line(l,fill=board,width=6)
    d.line([7,6,24,18],fill=ink,width=1); d.line([24,6,7,18],fill=ink,width=1)
def lamps(d,y=10):
    for x in (7,24): d.ellipse([x-6,y,x+6,y+12],fill=K); d.ellipse([x-3,y+3,x+3,y+9],fill=Rd)
icon('mast',lambda d:(d.rectangle([14,6,17,25],fill=S),d.rectangle([6,25,25,31],fill=(154,154,148,255))))
icon('pole',pole)
icon('crossbuck',lambda d:buck(d,W,K)); icon('crossbuck_black',lambda d:buck(d,K,W))
icon('lights',lambda d:(pole(d),lamps(d)))
icon('gate',lambda d:(d.rectangle([2,14,10,26],fill=S),[d.rectangle([9+i*5,11,13+i*5,15],fill=W if i%2==0 else Rd) for i in range(5)]))
icon('bell',lambda d:(d.rectangle([14,18,17,31],fill=S),d.pieslice([6,6,25,28],180,360,fill=(190,160,80,255))))
def truss(d):
    d.rectangle([26,4,29,31],fill=S); d.rectangle([1,4,29,5],fill=S); d.rectangle([1,12,29,13],fill=S)
    for i in range(1,26,6): d.line([i,12,i+6,5],fill=S,width=1)
icon('cantilever_signal',lambda d:(truss(d),lamps(d,14)))
icon('cantilever_crossbuck',lambda d:(truss(d),d.line([6,15,20,29],fill=W,width=4),d.line([20,15,6,29],fill=W,width=4)))
icon('control',lambda d:(d.rectangle([6,6,25,31],fill=(201,204,208,255),outline=K),d.rectangle([4,3,27,6],fill=W,outline=K),d.rectangle([10,10,21,19],fill=W,outline=K)))
icon('sign',lambda d:(d.rectangle([15,14,16,31],fill=S),d.rectangle([7,1,24,21],fill=W,outline=K),[d.line([10,y,21,y],fill=K,width=2) for y in (6,11,16)]))
icon('connector',lambda d:(d.line([5,27,26,6],fill=K,width=4),d.rectangle([2,24,9,31],fill=Rd),d.rectangle([22,2,29,9],fill=S)))
icon('track',lambda d:([d.rectangle([4,y,27,y+2],fill=(86,62,44,255)) for y in range(3,30,6)],[d.rectangle([x,0,x+1,31],fill=S) for x in (9,21)]))
Image.new('RGBA',(16,16),S).save(R+'textures/blocks/metal.png')
open(R+'lang/en_US.lang','w').write('''itemGroup.txrail=TxDOT Railroad Crossings
tile.txrail.mast.name=Crossing Mast Base
tile.txrail.pole.name=Crossing Pole
tile.txrail.crossbuck.name=Railroad Crossbuck, White
tile.txrail.crossbuck_black.name=Railroad Crossbuck, Black
tile.txrail.lights.name=Crossing Signal Lights
tile.txrail.gate.name=Crossing Gate
tile.txrail.bell.name=Crossing Bell
tile.txrail.cantilever_signal.name=Cantilever Signal
tile.txrail.cantilever_crossbuck.name=Cantilever Crossbuck
tile.txrail.control.name=Crossing Control Bungalow
tile.txrail.sign.name=Crossing Sign
tile.txrail.track_block.name=Railroad Track
item.txrail.connector.name=Crossing Wire Connector
item.txrail.track.name=Railroad Track (right-click the ground; crouch to change)
''')
