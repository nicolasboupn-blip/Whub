rows=[]
def add(cat, key, label, cw, ch, live, z, needs, text=""):
    rows.append((key,label,cat,cw,ch,live,z,needs,text))
cl_names=["Water","Tea","Vitamins","Reading","Squats","Sit Ups","Laps","Pull Ups","Jump Rope","Fruit","Veggies","Stairs","Walk","Cycling","Swim","Plank","Stretch","Study","Emails","Calls","Commits","Problems","Writing","Snacks","Eye Breaks","Tidy Up","Plants","Dog Walks","Sketches","Gratitude"]
styles=[0,1,2,3,4,5,0,2,3,1,5,0,3,4,2,1,3,0,5,2,3,1,0,4,1,3,2,5,0,1]
for i,l in enumerate(cl_names):
    add("COUNTERS","k%02d"%(i+1),l+" Counter",2 if styles[i] in (1,4) else 4,2,0,1,4)
hl=["Meditate","Read","Walk","Code","Write","Cold Shower","No Phone","Early Rise","Clean","Learn"]
for i,l in enumerate(hl):
    add("HABITS","hb%02d"%(i+1),l+" Habit",2 if i%6==4 else 4,2,0,5,4)
rn=["Random Color","Random Letter","Random Number","D12","Truth or Dare","Picker","Random Animal","Password","Palette","Would You Rather","Random Name","Direction"]
for i,l in enumerate(rn):
    add("RANDOM","rn%02d"%(i+1),l,2 if i in (1,2,3,10,11) else 4,2,0,5,1 if i==5 else 4,"Pizza\nSushi\nTacos\nCurry" if i==5 else "")
for i,m in enumerate([5,10,15,20,25,30,45,60]):
    add("TIMERS","tm%02d"%(i+1),"%d Minute Timer"%m,2 if i%4 in (1,2) else 4,2,1,5,4)
art=["Rings","Dots","Bauhaus","Stripes","Waves","Mondrian","Arcs","Burst","Checker","Bars","Spiral","Squares","Triangles","Halftone","Orbits","Topo","Strokes","Arches","Steps","Flower"]
for i in range(40):
    add("GENART","ar%02d"%(i+1),art[i%20]+(" Dark" if i<20 else " Tint"),4,2,0,0,0)
cl=["Month Grid","Dot Month","Week Strip","Two Weeks","Big Date","Big Weekday","Date Stack","Week Number","Quarter","Day of Year","Month Name","Year Dots","Month Stats","Days in Month","Tear Off","Next 7 Days","Binary Date","Date Formats","Date Line","Year Weeks"]
for i,l in enumerate(cl):
    add("CALENDAR","cl%02d"%(i+1),l,2 if i in (9,14) else 4,2,0,0,0)
kn=["Word","Constellation","Greek God","Birthstone","Tree","Code Term","Git","Shell","Shortcut","HTTP Code","SI Prefix","Scientist","Morse","Chord","Chess","Fallacy","Cloud","Mineral","Beaufort","Currency","Formula","Port","ASCII","Coffee","Pasta","Swiss Cheese","Swiss Canton","Swiss Mountain","Spice","History"]
for i,l in enumerate(kn): add("KNOWLEDGE","kn%02d"%(i+1),l+" of the Day",4,2,0,0,0)
dv=["Battery","Storage","Memory","Uptime","Temperature"]; ds=["Arc","Ramp","Dots","Pill"]
for i in range(20): add("SYSTEM","dv%02d"%(i+1),dv[i//4]+" "+ds[i%4],4,2,1,0,0)
tx=["Echo","Outline","Shadow","Block","Inverse","Flaps","Tiles","Spaced","Rules","Brackets","Caption","Stack","Sticker","Pattern","Glitch","Extrude","Bubble","Window","Pill","Loading","Plate","Flag","Dash","Note","Paragraph","Center","Terminal","Triple","Quote","Signature"]
dt={5:"FLAPS",6:"TILES",10:"Focus\nOn until Monday",11:"RISE",12:"NEW",19:"BOOTING",20:"ABC 123",21:"SWISS",23:"Buy milk. Call mom. Ship the update.",24:"Make something people want.",25:"Stay curious and keep building.",28:"The best way out is through."}
for i,l in enumerate(tx): add("TYPE","tx%02d"%(i+1),l+" Text",4,2,0,0,1,dt.get(i,"HELLO"))
assert len(rows)==200,len(rows)
open('tools/widgets3.py','w').write("CATS3 = ['COUNTERS','HABITS','RANDOM','TIMERS','GENART','CALENDAR','KNOWLEDGE','SYSTEM','TYPE']\nTABLE3 = "+repr(rows)+"\n")
print(len(rows))
