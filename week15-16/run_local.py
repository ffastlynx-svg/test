"""Launch master and separate worker JVMs on localhost, save their actual logs."""
import argparse, pathlib, re, subprocess, sys
p=argparse.ArgumentParser()
p.add_argument("archive",type=pathlib.Path)
p.add_argument("output",type=pathlib.Path)
p.add_argument("logs",type=pathlib.Path)
p.add_argument("--workers",type=int,default=3)
p.add_argument("--bad-worker-archive",type=pathlib.Path)
args=p.parse_args()
args.logs.mkdir(parents=True,exist_ok=False)
jar=pathlib.Path(__file__).resolve().parent/"build/app.jar"
java=["java","-Xmx512m","-Djava.awt.headless=true","-jar",str(jar)]
master=subprocess.Popen(java+["master","0",str(args.archive),str(args.output),str(args.workers)],stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,bufsize=1)
workers=[]
files=[]
try:
    first=master.stdout.readline()
    print(first,end="",flush=True)
    match=re.search(r"LISTEN port=(\d+)",first)
    if not match:
        raise RuntimeError(first+master.communicate(timeout=10)[0])
    for i in range(args.workers):
        log=open(args.logs/f"worker-{i+1}.log","w",encoding="utf-8")
        files.append(log)
        archive=args.bad_worker_archive if i==0 and args.bad_worker_archive else args.archive
        workers.append(subprocess.Popen(java+["worker","127.0.0.1",match[1],str(archive),f"worker-{i+1}"],stdout=log,stderr=subprocess.STDOUT))
    rest=master.communicate(timeout=650)[0]
    (args.logs/"master.log").write_text(first+rest,encoding="utf-8")
    print(rest,end="",flush=True)
    if args.bad_worker_archive:
        assert master.returncode!=0 and not args.output.exists(),"Invalid result accepted"
        assert "Archive does not match master" in rest,rest
        print("PASS: archive mismatch rejected; no output written")
    else:
        assert master.returncode==0,rest
        for w in workers: assert w.wait(timeout=20)==0
        for i in range(args.workers):
            text=(args.logs/f"worker-{i+1}.log").read_text()
            print(text.splitlines()[0])
        assert (args.output/"summary.txt").is_file()
finally:
    for proc in [master]+workers:
        if proc.poll() is None: proc.kill()
        proc.wait()
    for f in files:f.close()
