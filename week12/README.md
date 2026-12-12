# Week 12
javac *.java
java PrimeBenchmark 30000 4
java -Djava.awt.headless=true HousePrices sample.csv out 4
sample.csv is synthetic control data, NOT the Kaggle dataset.
For the actual dataset download and unzip https://www.kaggle.com/datasets/dmaso01dsta/house-price-data-england-wales-1995-to-2019 and pass its CSV file or the extracted directory instead.
CSV fields per GOV.UK: price, date of transfer, Town/City; standard no-header positions 1,2,11 (zero-based), or header detection. Groups by year 1995..2019 and city, max price in GBP. Full result CSV, bar charts for top 10 per year and annual series for ten cities with the highest prices. Java Util Logging. Basic trial division uses i<n (given loop included n itself and returned false for primes).
