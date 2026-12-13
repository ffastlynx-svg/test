import csv,io,zipfile,sys
# Synthetic data: repeated city/year across ZIP entries, quoted city, invalid price.
header=["Transaction unique identifier","Price","Date of Transfer","Postcode","Property Type","Old/New","Duration","PAON","SAON","Street","Locality","Town/City","District","County","PPD Category Type","Record Status"]
def row(i,p,y,c):return [i,p,f"{y}-01-01","X","T","N","F","1","","Test","",c,"D","C","A","A"]
with zipfile.ZipFile(sys.argv[1],"w",zipfile.ZIP_DEFLATED) as z:
    for i,rs in enumerate([
        [row("1",100,1995,"London"),row("2",200,1995,"Cardiff")],
        [row("3",300,1995,"London"),row("4",400,2019,"London")],
        [row("5",500,2019,"Cardiff"),row("6",600,2019,"Town, test")],
        [row("7",-1,2019,"London"),row("8",700,2019,"London")],
    ]):
        b=io.StringIO();w=csv.writer(b);w.writerow(header);w.writerows(rs);z.writestr(f"part-{i}.csv/part-{i}.csv",b.getvalue())
