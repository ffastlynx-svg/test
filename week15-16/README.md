# Weeks 15–16 — distributed estate analysis

Java 11+; Python 3 for verification only. The socket server/client principle is inherited from week14 and the course's sockets-example. HousePrices.java is copied from week12 for parsing, aggregation and charts.

Master enumerates the CSV entries of a shared ZIP, starts one handler thread per connected worker, sends a task ID, entry path, size and CRC, and dynamically assigns remaining entries. Workers are separate Java processes; they read their own ZIP entry in batches of 10,000 rows and return the maxima by year/city. The master verifies task IDs, combines maxima and writes all city/year pairs plus 25 annual top-10 charts and ten city time-series charts (if the full data is supplied). Workers must see the same archive; it is not transferred over TCP. An error aborts the run before publishing results; there is no automatic retry. Plain TCP for trusted lab network only; no authentication/encryption.

## Local verification
    bash build.sh
    python3 make_sample.py sample.zip
    python3 run_local.py sample.zip sample-out sample-logs --workers 3
    python3 verify.py sample.zip sample-out

Full data (original Kaggle ZIP, not the sample):
    python3 run_local.py estate.zip real-out real-logs --workers 3
    python3 verify.py estate.zip real-out

## Three-node Slurm run
Copy this directory into your own folder on the shared filesystem. Build there; create a logs folder before sbatch. From that directory:
    bash build.sh
    mkdir -p logs
    sbatch --output="$PWD/logs/%x-%j.out" cluster.sbatch "$PWD" /path/to/estate.zip
    squeue -u "$USER"

The script requests three nodes in the course partition banana and uses one rank for the master, two ranks for workers. All ranks need Java and read access to the same archive. It creates results-<jobid>. Rank/hostname lines identify the nodes. If necessary adapt partition, time, resource and port to the instructor's cluster policy. The script does not use or contain credentials.

Data: https://www.kaggle.com/datasets/dmaso01dsta/house-price-data-england-wales-1995-to-2019
Fields: https://www.gov.uk/guidance/about-the-price-paid-data#explanations-of-column-headers-in-the-ppd
Socket example: https://github.com/volodink/sockets-example
Pattern: https://java-design-patterns.com/patterns/master-worker/
Slurm: https://slurm.schedmd.com/srun.html
