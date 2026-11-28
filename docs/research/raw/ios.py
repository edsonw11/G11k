#!/usr/bin/env python3
"""App Store helper: lookup via iTunes search API, reviews via public RSS feed."""
import sys, json, time, urllib.request, urllib.parse
UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36"
def get(u):
    return json.loads(urllib.request.urlopen(urllib.request.Request(u, headers={"User-Agent": UA}), timeout=30).read())
def search(q):
    j = get("https://itunes.apple.com/search?term=%s&entity=software&country=us&limit=3" % urllib.parse.quote(q))
    return [(r["trackId"], r["trackName"], r.get("averageUserRating"), r.get("userRatingCount")) for r in j["results"]]
def reviews(aid, pages=10):
    out = []
    for p in range(1, pages + 1):
        try:
            j = get("https://itunes.apple.com/us/rss/customerreviews/page=%d/id=%s/sortby=mostrecent/json" % (p, aid))
        except Exception as e:
            break
        ent = j.get("feed", {}).get("entry", [])
        if isinstance(ent, dict): ent = [ent]
        for e in ent:
            if "im:rating" in e:
                out.append({"score": int(e["im:rating"]["label"]), "title": e["title"]["label"], "text": e["content"]["label"]})
        time.sleep(1)
    return out
if __name__ == "__main__":
    if sys.argv[1] == "search":
        for q in sys.argv[2:]:
            print(q, search(q)); time.sleep(1)
    else:
        for aid in sys.argv[2:]:
            r = reviews(aid); json.dump(r, open("ios_reviews_%s.json" % aid, "w")); print(aid, len(r))
