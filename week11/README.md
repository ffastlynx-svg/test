# Week 11
javac *.java
java Trapezoid 0 2 1000000 4
java -Xmx64m ParallelEntropy file.bin 4
Entropy is calculated for bytes, so works for binary files too. Each worker reads only its own interval in 1 MiB blocks. For the RAM-size experiment create a sparse zero-filled file (truncate -s SIZE file.bin) whose logical size is twice the memory limit of the execution environment. All logical bytes are actually read; do not treat sparse file physical disk usage as its logical size. Use a second file with known nonzero entropy to verify.
