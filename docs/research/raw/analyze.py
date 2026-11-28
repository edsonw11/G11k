import json, glob, re, collections, sys
cats_neg = {
 "ads": r"\bads?\b|advert|commercial|video ad|pop.?up",
 "pay_to_win": r"pay.?to.?win|p2w|paywall|microtrans|too expensive|spend (real )?money|premium currency|grind|gacha|loot ?box|paid|money.?grab|cash grab|greed",
 "energy_timers": r"energy|fuel|ticket|cooldown|wait(ing)? (time|for)|timer|lives|stamina|wait \d|hours? to",
 "controls": r"control|steer|tilt|button|touch|swipe|lag|laggy|unresponsive|sensitiv",
 "crash_bug": r"crash|freez|froze|glitch|\bbug|won'?t (open|load|start)|stuck|black screen|not working|doesn'?t work|force close",
 "difficulty": r"too hard|impossible|unfair|difficult|rubber.?band|cheat|\brigged|frustrat|opponent.{0,20}(fast|cheat)|ai cheat",
 "repetition": r"repetit|boring|same (thing|track|map)|grind|get(s|ting)? old|nothing new|tedious|monoton",
 "battery_perf": r"battery|overheat|heat|drain|storage|\bsize\b|gb\b|performance|\blag",
 "internet_required": r"internet|wi.?fi|offline|online (only|required)|connection|server",
 "progress_lost": r"lost (my )?(progress|data|account)|progress (lost|gone)|reset|cloud save|login|log in|sign in|account",
 "kids_unsafe_content": r"inappropriate|gambl|casino|scam|tricky|mislead|fake ad|kids?.{0,20}(ads|spend|purchase)",
}
cats_pos = {
 "fun_addictive": r"addict|can'?t stop|hooked|so fun|really fun|love this game|best game|great game|fun game",
 "short_sessions": r"time (pass|killer)|kill time|bored|quick|short|pass the time|on the go|waiting|toilet|bathroom|commute",
 "upgrades_progress": r"upgrade|unlock|collect|progress|level up|new (car|cars|vehicle|character)",
 "simple_controls": r"simple|easy to (play|learn|control)|one hand|easy control|pick up",
 "offline_ok": r"offline|no (wifi|internet)",
 "kids_family": r"my (son|daughter|kids?|children|grandson|granddaughter|nephew|boys?|girls?)|year.?old|yr old|family|\bkids?\b|\bson\b",
 "graphics_style": r"graphics|pixel|retro|visual|art style|looks? (great|good|amazing)",
 "challenge_skill": r"challeng|skill|strateg|competit|beat (my|the)|high ?score|leaderboard|friends",
 "variety_events": r"events?|variety|different (maps|tracks|levels)|new (maps|tracks|stages)|weather|environment",
 "nostalgia": r"nostalg|childhood|grew up|since \d{4}|years|old school|classic|retro",
 "physics_driving": r"physics|drift|handling|realistic|feel",
 "reward_daily": r"daily|reward|bonus|chest|mission|quest|achievement",
}
def load():
    out=[]
    for f in glob.glob("gp_reviews_*.json"):
        k=f[len("gp_reviews_"):-5]
        for r in json.load(open(f)):
            if r["text"]: out.append(("gp",k,r["score"],r["text"],r.get("up") or 0))
    for f in glob.glob("ios_reviews_*.json"):
        k=f[len("ios_reviews_"):-5]
        for r in json.load(open(f)):
            out.append(("ios",k,r["score"],r["title"]+". "+r["text"],0))
    return out
rv=load()
if __name__=="__main__":
    neg=[r for r in rv if r[2]<=3]; pos=[r for r in rv if r[2]>=4]
    print("total",len(rv),"neg",len(neg),"pos",len(pos))
    for name,pat in cats_neg.items():
        c=sum(1 for r in neg if re.search(pat,r[3],re.I)); c1=sum(1 for r in neg if r[2]<=2 and re.search(pat,r[3],re.I))
        print("NEG",name,c,"of",len(neg),"| 1-2 stars:",c1)
    for name,pat in cats_pos.items():
        c=sum(1 for r in pos if re.search(pat,r[3],re.I))
        print("POS",name,c,"of",len(pos))
    # per app counts
    per=collections.Counter((r[0],r[1]) for r in rv); 
    for k,v in sorted(per.items()): print(k,v)
