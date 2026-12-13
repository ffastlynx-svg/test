"""Independent CSV implementation: compare every result, not only sample maxima."""
import csv, io, pathlib, re, sys, zipfile
archive,out=map(pathlib.Path,sys.argv[1:3])
expected={};valid=skipped=0
with zipfile.ZipFile(archive) as z:
    for entry in z.infolist():
        if entry.is_dir() or not entry.filename.lower().endswith(".csv"):continue
        with z.open(entry) as raw:
            rows=csv.reader(io.TextIOWrapper(raw,encoding="utf-8-sig",newline=""))
            first=next(rows,None)
            if first is None:continue
            columns=[re.sub("[^a-z]","",s.lower()) for s in first]
            def index(names,default):
                return next((i for i,s in enumerate(columns) if s in names),default)
            header=any(s in ("price","pricepaid") for s in columns)
            if header:
                pi=index(("price","pricepaid"),1);di=index(("date","dateoftransfer","transferdate","transactiondate"),2);ci=index(("towncity","city","town"),11)
            else:
                pi,di,ci=1,2,11
                import itertools
                rows=itertools.chain([first],rows)
            for row in rows:
                try:
                    price=int(row[pi].strip());year=int(row[di].strip()[:4]);city=row[ci].strip().upper()
                    if not (price>0 and city and 1995<=year<=2019):raise ValueError()
                except (ValueError,IndexError):
                    skipped+=1;continue
                key=(year,city);expected[key]=max(expected.get(key,0),price);valid+=1
with (out/"max_prices.csv").open(newline="",encoding="utf-8") as f:
    rows=list(csv.DictReader(f))
actual={(int(r["year"]),r["city"]):int(r["max_price_gbp"]) for r in rows}
assert len(rows)==len(actual)==len(expected)
assert actual==expected, "Different aggregated maxima"
summary=(out/"summary.txt").read_text()
assert f"valid={valid} skipped={skipped} " in summary
assert f"groups={len(expected)} " in summary
assert all(int(x)>0 for x in re.findall(r"^WORKER .* tasks=(\d+)$",summary,re.M))
print(f"PYTHON PASS: valid={valid}, skipped={skipped}, groups={len(expected)}, all maxima identical")
