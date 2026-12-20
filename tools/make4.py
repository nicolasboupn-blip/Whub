rows=[]
def add(cat,key,label,cw,ch,live,z,needs,text=""): rows.append((key,label,cat,cw,ch,live,z,needs,text))
for i in range(20): add("TIME","cx%02d"%(i+1),"Analog %02d"%(i+1),2,2,1,0,0)
dn=["Huge","Mono","Split Date","Two Tone","Minute Bar","Week Bar","Weekday Letters","Words","H and M","Outline","Day Percent","Tiles","Side Date","Spaced","Date Line","Pill","Hour Dots","Minutes Since Midnight","Decimal Hours","Road Sign"]
for i in range(20): add("TIME","cx%02d"%(21+i),"Digital "+dn[i],4,2,1,0,0)
ex=[("DATE","Julian Date",4,2,0,0),("DATE","Days Left",4,2,0,0),("DATE","Week of Month",4,2,0,0),("DATE","Weekday Ribbon",4,2,0,0),("DATE","Date Badge",2,2,0,0),
("DEVICE","Battery Mono",4,2,1,0),("DEVICE","Storage Free",4,2,1,0),("DEVICE","Memory Free",4,2,1,0),("DEVICE","Uptime Big",4,2,1,0),("DEVICE","Power Card",4,2,1,0),
("GAUGES","Year Thermometer",2,2,0,0),("GAUGES","Hour Ring",2,2,1,0),("GAUGES","Minute Ring",2,2,1,0),("GAUGES","Month Ring",2,2,0,0),("GAUGES","Quarter Bars",4,2,0,0),
("CYCLES","Moon Strip",4,2,0,0),("CYCLES","Season Wheel",2,2,0,0),("CYCLES","Sun Times",4,2,0,0),("CYCLES","Golden Hour",4,2,0,0),("CYCLES","Next Equinox",4,2,0,0),
("WORLD","Zone Strips",4,2,1,1),("WORLD","UTC Offset",2,2,0,0),("WORLD","Sun Arc",2,2,1,0),
("CALC","Number of the Day",4,2,0,0),("CALC","Year Percent",4,2,1,0),("CALC","Seconds Lived",4,2,1,2),("CALC","Hours Lived",4,2,1,2),
("FACTS","Number Fact",4,2,0,0),("FACTS","Prime of the Day",4,2,0,0),("FACTS","Fibonacci",4,2,0,0)]
ex[23]=("CALC","Day Number Facts",4,2,0,0)
ex[27]=("FACTS","Number Fact",4,2,0,0)
# order must match FExtra indices 0..29
for i,(cat,l,cw,ch,lv,nd) in enumerate(ex):
    add(cat,"ex%02d"%(i+1),l,cw,ch,lv,0,nd,"Europe/Zurich\nAmerica/New_York\nAsia/Tokyo" if i==20 else "")
assert len(rows)==70,len(rows)
open('tools/widgets4.py','w').write("TABLE4 = "+repr(rows)+"\n")
