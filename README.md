# University Client-Server (Java)

A small client-server system. A server keeps student records and grades, and a Swing client sends commands to it over a socket. Written for a university course, then cleaned up.

## Files

| File | What it does |
| --- | --- |
| `src/UniversityServer.java` | Opens the socket, accepts clients, hands each to a thread pool. |
| `src/ClientSession.java` | Reads one client's lines and sends replies. |
| `src/CommandProcessor.java` | Turns a command line into a reply. No socket, so it can be tested. |
| `src/Student.java`, `User.java`, `Reportable.java` | The model. |
| `src/DataStorage.java` | Saves and loads the database with Java serialization. |
| `src/UniversityClient.java` | The Swing window. |
| `test/CommandProcessorTest.java` | 42 checks, plain asserts, no framework. |

## Build and run

```bash
mkdir out
javac -d out src/*.java test/*.java
java -cp out CommandProcessorTest          # tests
java -cp out UniversityServer              # port 8080
java -cp out UniversityClient              # in another terminal
```

The server takes optional `[port] [datafile]`, the client `[host] [port]`.

## Commands

| Command | Reply |
| --- | --- |
| `REGISTER,id,name` | Adds a student. Refuses a duplicate id. |
| `ADD_GRADE,id,grade` | Adds a grade from 0 to 100. |
| `REPORT,id` | Id, name, average and grade count. |
| `EXIT` | Closes the connection. |

## What changed from the course version, and why

I ran the original server and tested it by hand. These were real:

1. **Registering an existing id wiped the student.** `REGISTER,101,...` replaced the old record and all its grades. It now refuses.
2. **A name with a comma was cut.** `Ali, Jr` was saved as `Ali`. The command is now split into at most 3 parts.
3. **Bad grades answered "Success".** `NaN` and negative numbers were accepted by the server and silently dropped by the student. `addGrade` now returns false and the server says so. Grades must be 0 to 100.
4. **"GPA" was a plain average.** A GPA is credit weighted on a 4.0 scale. The method is now `calculateAverage` and the report says Average.
5. **A bad data file lost everything.** Any read error returned an empty map and the next save overwrote the file. Now the unreadable file is moved to `.corrupt` and saves go through a temp file.
6. **Static global state.** The database and file name were static. They are now objects passed in, which is what made the tests possible.
7. **One unbounded thread per client.** Now a fixed pool of 20.
8. **The client froze while waiting for the server.** The network call ran on the Swing thread. It now runs on its own thread.
9. **Repo hygiene.** Removed `.idea/`, `out/` and the saved data file, added `.gitignore`, split the classes into one file each.

## Known limits

- No login or password. The server accepts connections on every network interface, so only run it on a trusted network.
- Java serialization is fine for a lab, not for real data. A database would be the next step.
- Plain text protocol, no encryption.
