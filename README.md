# seng271-team23-timetable

Department Course Timetable Management System, SENG 271 Team 23

| Member            | GitHub       |
| ----------------- | ------------ |
| Kerem Berke AKYÖN | keremberke   |
| Doğuş Can KILIÇ   | kilicandogus |

## Demo video

[Watch the demo video on Google Drive](https://drive.google.com/file/d/1TzQDzTLcbZIywC6SKhCanNVvwBlV1w4c/view?usp=sharing)

The video uses `data2`. It shows loading the data, automatic generation, the Year 3 timetable, a move rejected because the room is booked, a valid move with the updated timetable, the unscheduled sessions and a classroom request email.

## How to run

Run these commands from the repository folder. Java 17 or newer is needed.

```
javac -d out src/*.java
java -cp out Main
```

To use the second data set (with sessions that cannot be placed):

```
java -cp out Main data2
```

## Menu

1. Load input data
2. Generate timetable automatically
3. View timetable by year group
4. View all scheduled sessions
5. View unscheduled sessions and warnings
6. Modify / remove an assignment
7. Generate classroom request email
8. Save timetable to file

Options 7 and 8 write their files into `output/`.

## Input files

| File              | Line format                                                                           |
| ----------------- | ------------------------------------------------------------------------------------- |
| `instructors.txt` | `id,name,unavailable,preferred`                                                       |
| `rooms.csv`       | `id,type,capacity,unavailable` (first line is the header)                             |
| `courses.csv`     | `code,title,year,instructor,theoryHours,labHours,students` (first line is the header) |
| `constraints.txt` | `course,TIME or ROOM or LAB_BEFORE_THEORY,value,MANDATORY or PREFERRED`               |

A time is written as `MON 09-12`. Several times are separated by `;`, for example `MON 09-17;FRI 09-17`. A TIME request fixes the first block of the course that fits in it, so a second TIME request can fix the lab.

## Documents

- `docs/requirements/`: SRS
- `docs/design/`: SDD, class diagram and flowchart
- `docs/testing/`: test results
- `output/`: sample timetable and classroom request email made from `data2`
