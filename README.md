# Weekly Scheduler

A Java command-line tool that builds a weekly schedule from your tasks and your existing plans.

## The Problem
Making a schedule every week is repetitive and takes time, especially when there is a lot to do.
This program builds the schedule for me: I list my classes and my tasks once, and it finds time for each task.

## How It Works
1. It reads fixed events (classes, plans) from `data/fixed.csv` and marks that time as busy.
2. It reads tasks (homework, hobbies, hangouts) from `data/tasks.csv`.
3. It sorts tasks by deadline and puts each one in the earliest free 1-hour blocks before its deadline.
4. It prints the week as a table and saves it to `schedule.txt`.
5. If a task does not fully fit, it prints a warning instead of crashing.

The week runs Mon-Sun, 8:00 to 22:00, in 1-hour blocks.

![System diagram](docs/system-diagram.png)

## Tech Stack
- Java 11 or newer, no external libraries (`java.nio.file` and `java.util` only)
- CSV files for input, a text file for output
- Git/GitHub, draw.io (diagram)

## Setup and Run
You need a JDK (Java 11+). Check with `javac -version`.

```
git clone https://github.com/SantiA220/weekly-scheduler.git
cd weekly-scheduler
mkdir out
javac -d out src/*.java tests/*.java
java -cp out Main
```

To run the tests:
```
java -cp out SchedulerTests
```

To use your own files: `java -cp out Main path/to/fixed.csv path/to/tasks.csv`

### Input format
`data/fixed.csv` (hours use a 24-hour clock, end hour is exclusive):
```
name,day,startHour,endHour
Calculus,Mon,9,10
Chemistry,Tue,10,12
```
`data/tasks.csv`:
```
name,hoursNeeded,deadlineDay
Calc HW,3,Wed
Lang Essay,4,Thu
```
The first line of each file is a header. Blank lines and lines starting with `#` are ignored. Names cannot contain commas.

### Example output
```
Time   Mon         Tue         Wed         Thu         Fri         Sat         Sun
-------------------------------------------------------------------------------------------
8:00   Chem Lab    Guitar
9:00   Calculus    Guitar      Calculus                Calculus
10:00  Chem Lab    Chemistry               Chemistry
11:00  Calc HW     Chemistry               Chemistry
12:00  Calc HW
13:00  Calc HW
14:00  Lang Essay
...
```

## Roadmap
- [x] Task and FixedEvent classes
- [x] Load fixed events from CSV
- [x] Load tasks from CSV
- [x] Weekly grid with fixed events blocked
- [x] Scheduling algorithm (earliest deadline first)
- [x] Print and save the schedule
- [x] Error handling and tests
- [x] Priority levels (feature/priority branch)
- [ ] Spread a task across several days instead of filling the earliest blocks
- [ ] Minute-level times
- [ ] Interactive input

## Demo
Video walkthrough: https://youtu.be/LZCg3eyfbKk
