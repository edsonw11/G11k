#!/usr/bin/env python3
"""Google Play helper: search ids, details JSON-LD, reviews via batchexecute UsvDTd."""
import sys, json, re, time, urllib.request, urllib.parse
UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36"
def get(url):
    r = urllib.request.Request(url, headers={"User-Agent": UA})
    return urllib.request.urlopen(r, timeout=30).read().decode("utf-8", "replace")
def search(q):
    h = get("https://play.google.com/store/search?q=%s&c=apps&hl=en&gl=US" % urllib.parse.quote(q))
    ids = []
    for m in re.findall(r'/store/apps/details\?id=([\w.]+)', h):
        if m not in ids: ids.append(m)
    return ids[:6]
def details(pkg):
    h = get("https://play.google.com/store/apps/details?id=%s&hl=en&gl=US" % pkg)
    out = {"pkg": pkg}
    for blk in re.findall(r'<script type="application/ld\+json"[^>]*>(.*?)</script>', h, re.S):
        try:
            j = json.loads(blk)
            out["name"] = j.get("name")
            ar = j.get("aggregateRating", {})
            out["rating"] = ar.get("ratingValue"); out["ratingCount"] = ar.get("ratingCount")
        except Exception: pass
    m = re.search(r'([\d.,]+[KMB]?\+)\s*(?:<[^>]*>)*\s*Downloads', h)
    out["downloads"] = m.group(1) if m else None
    return out
def reviews(pkg, sort, pages, count=200):
    res, tok = [], None
    for _ in range(pages):
        inner = json.dumps([None, None, [2, sort, [count, None, tok], None, []], [pkg, 7]])
        freq = json.dumps([[["UsvDTd", inner, None, "generic"]]])
        body = urllib.parse.urlencode({"f.req": freq}).encode()
        r = urllib.request.Request("https://play.google.com/_/PlayStoreUi/data/batchexecute?hl=en&gl=US&rpcids=UsvDTd",
            data=body, headers={"User-Agent": UA, "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8"})
        t = urllib.request.urlopen(r, timeout=40).read().decode()
        m = re.search(r'\[\["wrb\.fr","UsvDTd",("(?:[^"\\]|\\.)*")', t, re.S)
        if not m: break
        d = json.loads(json.loads(m.group(1)))
        if not d or not d[0]: break
        for x in d[0]:
            res.append({"id": x[0], "score": x[2], "text": x[4], "ts": x[5][0] if x[5] else None, "up": x[6] if len(x) > 6 else None})
        tok = d[1][1] if len(d) > 1 and d[1] else None
        time.sleep(1.5)
        if not tok: break
    return res
if __name__ == "__main__":
    cmd = sys.argv[1]
    if cmd == "search":
        for q in sys.argv[2:]:
            print(q, search(q)); time.sleep(1)
    elif cmd == "details":
        for p in sys.argv[2:]:
            print(json.dumps(details(p))); time.sleep(1)
    elif cmd == "reviews":
        pkg = sys.argv[2]; allr = {}
        for sort, pages in ((2, 3), (1, 2)):
            for x in reviews(pkg, sort, pages): allr[x["id"]] = x
        json.dump(list(allr.values()), open("gp_reviews_%s.json" % pkg, "w"))
        print(pkg, len(allr))
