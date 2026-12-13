# Capital Bikeshare Rebalancing Simulation

A Java class project for COSC 214 (Data Structures & Algorithms) at Bowie State University, Fall 2026. We presented it as a poster at the Bowie State CURE Symposium in December 2026. The full poster is in [`poster.pdf`](poster.pdf).

## The problem

Bike share stations get out of balance. Busy stations run out of bikes while others fill up, and a rebalancing crew can only get to a few stations at a time. If the crew just handles requests in the order they come in, the stations that need help most can end up waiting.

We wanted to see two things:

1. Which data structures handle real trip data fastest
2. Whether a priority queue gets the crew to the most urgent stations sooner than first-come-first-served

## What the program does

- Loads real trips from the Capital Bikeshare October 2026 trip file and skips rows it can't use (missing station IDs, bad numbers or dates)
- Stores trips and stations in data structures we wrote ourselves: a dynamic array list, a linked list, two hash tables (separate chaining), a binary max-heap priority queue, and a FIFO queue
- Gives each station a priority score based on how empty it is and how busy it is
- Times insert, search, delete and traversal at 100, 1,000, 5,000 and 10,000 records (3 warm-up runs, then 5 timed trials)
- Sends every station through both a FIFO queue and the priority queue and compares where the most urgent stations get served

## Results

We used the first 10,000 valid trips, which covered 602 stations. 3,598 rows were skipped because they had no station ID.

**Search time per lookup at 10,000 records**

| Structure | Time |
|---|---|
| Hash table | about 0.03 µs |
| Dynamic array list | 4.40 µs |
| Linked list | 10.26 µs |
| Priority queue (heap) | 22.66 µs |

The hash table stayed under 0.1 µs at every size. The other structures got slower as the data grew because they have to scan for the item.

```mermaid
xychart-beta
    title "Search time per lookup at 10,000 records (microseconds)"
    x-axis ["Hash table", "Array list", "Linked list", "Heap"]
    y-axis "Microseconds" 0 --> 25
    bar [0.03, 4.40, 10.26, 22.66]
```

**Dispatch:** we marked the top 10% of stations by priority score (60 stations) as urgent. The priority queue reached all 60 in the first 60 stops. FIFO reached only 4 of them in that time, and its average urgent station was served around stop 301, compared with 30.5 for the priority queue.

Raw timings are in `results/benchmark_results.csv`.

## Real vs. simulated data

Trips, station IDs, names, locations and trip counts are all real. The trip file doesn't include dock counts, so each station's total docks and available bikes are randomly generated with a fixed seed (214) so the results can be repeated.

## How to run

1. Download `202610-capitalbikeshare-tripdata.csv` from the [Capital Bikeshare system data page](https://s3.amazonaws.com/capitalbikeshare-data/index.html) and put it in the project folder.
2. From the project folder, run:

```
javac -d out src/*.java
java -cp out Main 202610-capitalbikeshare-tripdata.csv
java -cp out Benchmark 202610-capitalbikeshare-tripdata.csv
```

`Main` runs the demo and the dispatch comparison. `Benchmark` runs the timing tests and saves the results to `benchmark_results.csv`.

## Files

| File | What it does |
|---|---|
| `CsvLoader.java` | Reads the trip CSV and skips bad rows |
| `BikeTrip.java`, `Station.java` | Trip and station classes |
| `DynamicArrayList.java`, `CustomLinkedList.java` | List structures |
| `TripHashTable.java`, `StationHashTable.java` | Hash tables for trips and stations |
| `StationPriorityQueue.java`, `StationFifoQueue.java` | Max-heap and FIFO queue |
| `Main.java` | Demo and FIFO vs. priority queue comparison |
| `Benchmark.java` | Timing tests |
| `Week5IntegratedDemo.java` | Earlier demo with 4 sample stations |

## Team

Group 10, COSC 214, Bowie State University. I ran the benchmarks, wrote the technical report, and presented the poster at CURE.
