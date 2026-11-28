import re,sys,collections
from analyze import *
names={"com.fingersoft.hillclimb":"HCR1","com.fingersoft.hcr2":"HCR2","com.skgames.trafficracer":"TrafficRacer","com.kiloo.subwaysurf":"Subway","com.gameloft.android.ANMP.GloftA9HM":"Asphalt","com.nintendo.zaka":"MKTour","com.ea.game.nfs14_row":"NFSNL","com.vectorunit.cobalt.googleplay":"BBR2","brownmonster.app.game.rushrally3":"RushRally3","com.yodo1.crossyroad":"Crossy","com.nicolaigd.retrohighway":"RetroHwy","com.CarXTech.highWay":"CarXHwy","com.budgestudios.googleplay.BudgeRacing":"RaceCraftKids","com.CoolAwesomeFun.KidsRacing":"KidsRacing","io.studyo.mathrace3D":"MathRace3D","com.rectfy.birdybird":"Birdy","com.StudioFurukawa.PixelCarRacer":"PixelCarRacer","1146465836":"HCR2","564540143":"HCR1","547101139":"TrafficRacer","512939461":"Subway","805603214":"Asphalt","1293634699":"MKTour","883393043":"NFSNL","1399253988":"BBR2","924373886":"Crossy","1163605498":"RetroHwy"}
mode=sys.argv[1]
if mode=="perapp":
    tot=collections.Counter(); neg=collections.Counter(); c={k:collections.Counter() for k in cats_neg}
    for s,k,sc,t,u in rv:
        n=names.get(k,k); tot[n]+=1
        if sc<=3:
            neg[n]+=1
            for cat,p in cats_neg.items():
                if re.search(p,t,re.I): c[cat][n]+=1
    print("app total neg", *cats_neg.keys())
    for n in tot: print(n,tot[n],neg[n],*[c[k][n] for k in cats_neg])
elif mode=="q":
    cat=sys.argv[2]; pat=(cats_neg.get(cat) or cats_pos.get(cat)); neg=cat in cats_neg
    m=[r for r in rv if (r[2]<=3 if neg else r[2]>=4) and re.search(pat,r[3],re.I) and 40<len(r[3])<260]
    m.sort(key=lambda r:-r[4])
    seen=0
    for s,k,sc,t,u in m[:int(sys.argv[3]) if len(sys.argv)>3 else 6]:
        print(f"[{names.get(k,k)} {s} {sc}* up={u}] {t.replace(chr(10),' ')}")
