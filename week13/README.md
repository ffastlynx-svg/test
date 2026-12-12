# Week 13
From week13: docker compose build; docker compose run --rm primes; docker compose run --rm prices; docker compose down.
Default sample is synthetic; to use the real CSV, set PRICE_CSV to its absolute path. Input bind mount is read-only, output persists in ./output. Both programs from week12 are packaged in one multi-stage image.
