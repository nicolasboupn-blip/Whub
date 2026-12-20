CN=["Warm White","Cool White","Red","Orange","Yellow","Green","Cyan","Blue","Purple","Pink","Multicolor","Gold"]
VN=["Single Bulb","Strand","Double Strand","Triple Strand","Zigzag","Curtain","Big Bulbs","Tiny Dense","Wreath","Twinkle","Icicles","Glow Orb"]
rows=[]
for v in range(12):
    for c in range(12):
        sz=2 if v in (0,8,11) else 4
        rows.append(("lt%03d"%(v*12+c+1),CN[c]+" "+VN[v],"LIGHTS",sz,2,1 if v==9 else 0,0,0,""))
open('tools/widgets5.py','w').write("TABLE5 = "+repr(rows)+"\n")
