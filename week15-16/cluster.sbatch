#!/usr/bin/env bash
#SBATCH --job-name=java-estate
#SBATCH --partition=banana
#SBATCH --nodes=3
#SBATCH --ntasks=3
#SBATCH --ntasks-per-node=1
#SBATCH --cpus-per-task=2
#SBATCH --exclusive
#SBATCH --time=00:10:00
set -euo pipefail
# Submit with two arguments: shared project root and shared archive path.
ROOT=$(realpath "${1:?project directory required}")
ARCHIVE=$(realpath "${2:?dataset ZIP required}")
APP="$ROOT/build/app.jar"
OUT="$ROOT/results-$SLURM_JOB_ID"
mapfile -t HOSTS < <(scontrol show hostnames "$SLURM_JOB_NODELIST")
MASTER_HOST="${HOSTS[0]}"
WORKERS=$((SLURM_NTASKS-1))
PORT=$((20000+SLURM_JOB_ID%20000))
test -r "$APP" && test -r "$ARCHIVE"
export APP ARCHIVE OUT MASTER_HOST WORKERS PORT
srun --distribution=block:block --kill-on-bad-exit=1 --label bash -c '
  echo "rank=$SLURM_PROCID host=$(hostname)"
  if [ "$SLURM_PROCID" = 0 ]; then
    exec java -Xmx512m -Djava.awt.headless=true -jar "$APP" master "$PORT" "$ARCHIVE" "$OUT" "$WORKERS"
  else
    exec java -Xmx512m -Djava.awt.headless=true -jar "$APP" worker "$MASTER_HOST" "$PORT" "$ARCHIVE" "worker-$SLURM_PROCID"
  fi
'
