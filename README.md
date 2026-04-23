# Smart Campus Sensor & Room Management API

**Module:** 5COSC022W — Client-Server Architectures  
**Student:** Akil Dikshan  
**University:** University of Westminster  
**Technology:** JAX-RS (Jersey 2.41) deployed on Apache Tomcat 9

---

## Overview

This project implements a fully RESTful API for the University's Smart Campus initiative. The API manages Rooms and Sensors across campus buildings, providing facilities managers and automated building systems with a clean, versioned HTTP interface.

The system is built using **JAX-RS (Jersey 2.41)** deployed as a **WAR file on Apache Tomcat 9**. All data is held in-memory using thread-safe `ConcurrentHashMap` structures managed by a singleton `DataStore` class. There is no database — in accordance with the coursework specification.

### Architecture at a Glance

```
com.university.smartcampus
├── SmartCampusApplication.java       # JAX-RS Application bootstrap (@ApplicationPath)
├── Main.java                         # Empty — Tomcat manages lifecycle
├── dto/
│   ├── Room.java                     # Room POJO
│   ├── Sensor.java                   # Sensor POJO
│   └── SensorReading.java            # SensorReading POJO
├── storage/
│   └── DataStore.java                # Singleton in-memory data store (ConcurrentHashMap)
├── resources/
│   ├── RootResource.java             # GET /api/v1 — Discovery endpoint
│   ├── RoomResource.java             # GET/POST/DELETE /api/v1/rooms
│   ├── SensorResource.java           # GET/POST /api/v1/sensors + sub-resource locator
│   └── SensorReadingResource.java    # GET/POST /api/v1/sensors/{id}/readings
├── exceptions/
│   ├── RoomNotEmptyException.java
│   ├── LinkedResourceNotFoundException.java
│   └── SensorUnavailableException.java
├── mappers/
│   ├── RoomNotEmptyExceptionMapper.java         # 409 Conflict
│   ├── LinkedResourceNotFoundExceptionMapper.java # 422 Unprocessable Entity
│   ├── SensorUnavailableExceptionMapper.java    # 403 Forbidden
│   └── GlobalExceptionMapper.java               # 500 Internal Server Error (catch-all)
└── filters/
    └── LoggingFilter.java            # ContainerRequestFilter + ContainerResponseFilter
```

### API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/` | Discovery — returns version, contact, resource links |
| GET | `/api/v1/rooms` | List all rooms |
| POST | `/api/v1/rooms` | Create a new room |
| GET | `/api/v1/rooms/{id}` | Get a room by ID |
| DELETE | `/api/v1/rooms/{id}` | Delete a room (fails with 409 if sensors are assigned) |
| GET | `/api/v1/sensors` | List all sensors (optional `?type=` filter) |
| POST | `/api/v1/sensors` | Register a new sensor |
| GET | `/api/v1/sensors/{id}/readings` | Get reading history for a sensor |
| POST | `/api/v1/sensors/{id}/readings` | Submit a new reading for a sensor |

### HTTP Status Codes Used

| Code | Meaning | When Used |
|------|---------|-----------|
| 200 | OK | Successful GET |
| 201 | Created | Successful POST |
| 204 | No Content | Successful DELETE |
| 403 | Forbidden | POSTing a reading to a MAINTENANCE/OFFLINE sensor |
| 404 | Not Found | Requesting a room or sensor that does not exist |
| 409 | Conflict | Deleting a room that still has sensors assigned |
| 422 | Unprocessable Entity | Creating a sensor with a roomId that does not exist |
| 500 | Internal Server Error | Any unexpected runtime error |

---

## How to Build and Run

### Prerequisites

- Java 11 or higher (JDK)
- Apache Maven (or use your IDE's built-in Maven)
- Apache Tomcat 9

### Step 1 — Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/smart-campus-api.git
cd smart-campus-api
```

### Step 2 — Build the WAR file

Using Maven from the terminal:

```bash
mvn clean package
```

Or in **NetBeans**: right-click the project → Clean and Build.  
Or in **IntelliJ IDEA**: Maven panel (right side) → Lifecycle → `package`.

This produces `target/smart-campus-api-1.0-SNAPSHOT.war`.

### Step 3 — Deploy to Tomcat

Copy the WAR file into Tomcat's `webapps/ROOT` directory:

**Windows (PowerShell):**
```powershell
# Remove old deployment if present
Remove-Item "C:\apache-tomcat-9.0.117\webapps\ROOT" -Recurse -Force -ErrorAction SilentlyContinue

# Copy new WAR as ROOT.war
Copy-Item "target\smart-campus-api-1.0-SNAPSHOT.war" "C:\apache-tomcat-9.0.117\webapps\ROOT.war" -Force
```

### Step 4 — Start Tomcat

**Windows (PowerShell):**
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-23"
cd "C:\apache-tomcat-9.0.117\bin"
.\startup.bat
```

### Step 5 — Verify the API is Running

Open your browser or Postman and navigate to:

```
http://localhost:8080/api/v1/
```

You should receive a JSON discovery response with API version and resource links.

### Running via NetBeans (Alternative)

1. Open NetBeans → File → Open Project → select the `smart-campus-api` folder
2. Right-click the project → Properties → Run → select your Tomcat server
3. Press **Run** (F6) — NetBeans will build, deploy, and open the browser automatically

---

## Sample curl Commands

### 1. Discovery Endpoint
```bash
curl -X GET http://localhost:8080/api/v1/
```

### 2. Create a Room
```bash
curl -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"name": "Library Quiet Study", "capacity": 50}'
```

### 3. Get All Rooms
```bash
curl -X GET http://localhost:8080/api/v1/rooms
```

### 4. Create an Active Sensor (replace `<roomId>` with a real ID)
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"type": "CO2", "status": "ACTIVE", "currentValue": 0.0, "roomId": "<roomId>"}'
```

### 5. Submit a Sensor Reading (replace `<sensorId>` with a real ID)
```bash
curl -X POST http://localhost:8080/api/v1/sensors/<sensorId>/readings \
  -H "Content-Type: application/json" \
  -d '{"value": 450.5}'
```

### 6. Filter Sensors by Type
```bash
curl -X GET "http://localhost:8080/api/v1/sensors?type=CO2"
```

### 7. Trigger 403 — Post to a MAINTENANCE Sensor
```bash
curl -X POST http://localhost:8080/api/v1/sensors/<maintenanceSensorId>/readings \
  -H "Content-Type: application/json" \
  -d '{"value": 22.0}'
```

### 8. Trigger 422 — Create Sensor with Invalid roomId
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"type": "Occupancy", "status": "ACTIVE", "currentValue": 0.0, "roomId": "fake-id-999"}'
```

### 9. Trigger 409 — Delete Room with Sensors
```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/<roomId>
```

### 10. Delete an Empty Room (204 No Content)
```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/<emptyRoomId>
```

---

## Conceptual Report — Question Answers

---

### Part 1 — Service Architecture & Setup

#### Question 1 (Task 1.1): JAX-RS Resource Class Lifecycle

By default, JAX-RS creates a **new instance of each resource class for every incoming HTTP request**. This is the per-request lifecycle, and it is the default behaviour defined by the JAX-RS specification. Each request gets its own isolated resource object, which means instance variables on the resource class are not shared between requests and do not need to be synchronised.

However, this per-request model creates a critical architectural challenge for managing in-memory data. If each resource instance were to hold its own data, every request would start with an empty state — data from previous requests would be lost. To prevent this, the application uses a **singleton `DataStore` class**. The `DataStore` is instantiated once for the lifetime of the application and accessed statically by all resource instances. It holds all rooms, sensors, and readings in `ConcurrentHashMap` structures.

`ConcurrentHashMap` is chosen deliberately over a standard `HashMap` because it is **thread-safe**. With multiple requests potentially executing concurrently on different threads (which Tomcat handles via a thread pool), a plain `HashMap` could suffer race conditions — where two threads simultaneously modify the map and corrupt the data structure. `ConcurrentHashMap` uses internal locking at the bucket level, allowing concurrent reads while serialising writes, which prevents data loss and ensures consistency without blocking the entire map on every operation.

---

#### Question 2 (Task 1.2): HATEOAS and Hypermedia in REST

HATEOAS — Hypermedia As The Engine Of Application State — is the principle that API responses should include **navigable links** to related resources and available actions, rather than requiring clients to construct URLs themselves from external documentation.

For example, the discovery endpoint at `GET /api/v1/` returns links such as `"rooms": "/api/v1/rooms"` and `"sensors": "/api/v1/sensors"`. A client can start at the root and discover the entire API structure dynamically without any prior knowledge of URL patterns.

This benefits client developers in several key ways. First, it makes the API **self-documenting** — a developer can explore the API by following links just as a browser follows hyperlinks on a web page. Second, it decouples clients from server-side URL structures. If the server later changes a path, clients following hypermedia links adapt automatically, whereas clients with hardcoded URLs would break. Third, it reduces the cognitive burden on developers because they do not need to memorise or synchronise with a separate static document. HATEOAS is considered a hallmark of mature REST design (Level 3 of the Richardson Maturity Model) because it treats the API as a navigable web of resources rather than a flat list of remote procedure calls.

---

### Part 2 — Room Management

#### Question 3 (Task 2.1): Returning Full Objects vs IDs Only

When a client calls `GET /api/v1/rooms`, the API returns **full room objects** rather than just a list of IDs. This is a deliberate design choice with trade-offs.

Returning only IDs is lightweight — the response payload is minimal and fast to transmit. However, it forces the client to make a second HTTP request for each ID to retrieve the actual room data. For a list of 100 rooms, this means up to 100 additional round trips (the N+1 problem), dramatically increasing latency and server load.

Returning full objects means a larger initial payload, but **eliminates the need for follow-up requests**. For most client use cases — displaying a list of rooms, filtering by capacity, or showing a dashboard — all the necessary data is already present in the single response. This is more efficient in terms of total network round trips and reduces client-side complexity, since the client does not need to manage a two-phase fetch. In the context of a campus management system where room lists are browsed frequently, returning full objects is the better choice.

---

#### Question 4 (Task 2.2): Idempotency of DELETE

The DELETE operation in this implementation is **partially idempotent**. According to REST principles, an idempotent operation produces the same server state regardless of how many times it is called.

In this API, the first call to `DELETE /api/v1/rooms/{id}` on an empty room removes it from the data store and returns **204 No Content**. If the same request is sent again, the room no longer exists, so the API returns **404 Not Found**. The server state is the same after both calls — the room is absent — which satisfies the idempotency requirement at the state level. However, the HTTP response code differs between the first and subsequent calls.

This is consistent with standard REST practice. The key point is that repeated DELETE requests do not cause any additional side effects or corrupt data. A client that accidentally sends the same DELETE twice will find the resource is gone after the first call, and the second call simply confirms it is not there. The 404 on subsequent calls is informative but does not represent a failure of idempotency at the resource state level.

---

### Part 3 — Sensor Operations & Linking

#### Question 5 (Task 3.1): Effect of @Consumes(APPLICATION_JSON) Mismatch

The `@Consumes(MediaType.APPLICATION_JSON)` annotation declares that a resource method will only accept requests whose `Content-Type` header is `application/json`. If a client sends a request with a different content type — such as `text/plain` or `application/xml` — JAX-RS handles this mismatch automatically at the framework level before the method is ever invoked.

Specifically, Jersey will inspect the incoming `Content-Type` header and attempt to find a resource method that can handle it. If no matching method exists (i.e. none is annotated with `@Consumes` for that media type), Jersey returns an **HTTP 415 Unsupported Media Type** response immediately. The application code never executes. This is a significant security and correctness benefit — it prevents malformed or unexpected data from reaching business logic, and provides the client with a clear, standard error code indicating exactly what went wrong. Without this annotation, the server would attempt to deserialise arbitrary input and could throw an unpredictable runtime exception.

---

#### Question 6 (Task 3.2): @QueryParam vs Path-Based Filtering

The query parameter approach (`GET /api/v1/sensors?type=CO2`) is generally superior to embedding the filter in the path (`GET /api/v1/sensors/type/CO2`) for the following reasons.

Firstly, **REST path segments should identify resources**, not describe filters. `/api/v1/sensors` identifies the sensors collection as a resource. Adding `/type/CO2` to the path implies that `type/CO2` is a sub-resource, which is semantically incorrect — it is a search criterion, not a resource location.

Secondly, query parameters are **composable**. Multiple filters can be added naturally: `?type=CO2&status=ACTIVE&floor=2`. Achieving the same with path segments requires a rigid, predetermined URL structure that becomes unwieldy as filter options grow.

Thirdly, query parameters are **optional by nature**. `GET /api/v1/sensors` returns all sensors, and `GET /api/v1/sensors?type=CO2` returns a filtered subset — the same resource is accessed with different constraints. This is a clean RESTful design. With path-based filtering, the unfiltered and filtered paths are entirely different URLs, which breaks the concept of a single canonical resource identifier.

---

### Part 4 — Deep Nesting with Sub-Resources

#### Question 7 (Task 4.1): Sub-Resource Locator Pattern

The Sub-Resource Locator pattern delegates the handling of a URL sub-path to a separate dedicated class. In this API, `SensorResource` handles `/api/v1/sensors` and contains a method annotated with `@Path("{sensorId}/readings")` that returns an instance of `SensorReadingResource`. Jersey then routes all further path processing — such as `GET /` and `POST /` within readings — to that returned instance.

The architectural benefits of this pattern are significant. First, it enforces **separation of concerns**. `SensorResource` is responsible only for sensor-level operations; `SensorReadingResource` is responsible only for reading-level operations. Neither class needs to know the internal details of the other. Second, it keeps classes **small and focused**, which makes them easier to understand, test, and modify in isolation. A large monolithic controller class that handles every nested path becomes a maintenance burden — changes to reading logic risk breaking sensor logic because they share the same file and scope. Third, the pattern mirrors the **hierarchical structure of the domain** (a sensor has readings) in the code structure itself, making the codebase intuitive to navigate. As the API grows — for example, adding `/sensors/{id}/alerts` or `/sensors/{id}/calibrations` — new sub-resource classes can be added without modifying existing ones.

---

### Part 5 — Advanced Error Handling, Exception Mapping & Logging

#### Question 8 (Task 5.2): HTTP 422 vs 404 for Missing References

When a client sends a `POST /api/v1/sensors` request with a `roomId` that does not exist, the appropriate response is **422 Unprocessable Entity** rather than 404 Not Found.

The distinction lies in what is missing. A 404 means the **requested resource URL does not exist** — the client asked for something at a path the server cannot find. In this scenario, however, the URL `/api/v1/sensors` is perfectly valid and the server found it without any problem. The issue is not with the URL but with the **content of the request body**: the `roomId` value references an entity that does not exist in the system.

HTTP 422 means the server understood the request, parsed the JSON successfully, but was unable to process it because of a **semantic error in the payload**. The room ID is syntactically valid (it is a proper string value) but logically invalid (no room with that ID exists). This is precisely the scenario 422 was designed for. Using 404 here would mislead clients into thinking the `/api/v1/sensors` endpoint was not found, rather than that their request data was internally inconsistent. Using 422 communicates the exact nature of the problem clearly and accurately.

---

#### Question 9 (Task 5.4): Cybersecurity Risks of Exposing Stack Traces

Exposing raw Java stack traces to external API consumers poses serious security risks that justify the implementation of a catch-all `GlobalExceptionMapper`.

A stack trace reveals the **internal structure of the application**: package names, class names, method names, and line numbers. An attacker can use this information to identify which libraries and frameworks are in use, and at which versions. If a known vulnerability exists in those versions (a Common Vulnerability and Exposure, or CVE), the attacker now has a targeted attack vector.

Stack traces can also reveal **file system paths**, database query structures, configuration details, or the logic flow of the application. For example, a `NullPointerException` trace might expose the fact that an authentication check is performed in a particular class, giving an attacker a map of where to probe for bypass opportunities. A `SQLException` trace might reveal table and column names, enabling SQL injection attempts to be crafted more precisely.

Beyond active exploitation, stack traces represent a violation of the **principle of least privilege** — external clients should receive only the information they need to correct their request, nothing more. The `GlobalExceptionMapper` solves this by catching all unhandled `Throwable` instances and returning a generic, uninformative 500 response to the client, while the actual error detail can be logged securely server-side for developers to inspect.

---

#### Question 10 (Task 5.5): JAX-RS Filters vs Manual Logging

Using a JAX-RS filter (`LoggingFilter` implementing both `ContainerRequestFilter` and `ContainerResponseFilter`) to handle logging is far superior to inserting `Logger.info()` calls inside every resource method, for several reasons.

First, it embodies the **DRY principle** (Don't Repeat Yourself). With manual logging, every resource method — across `RoomResource`, `SensorResource`, `SensorReadingResource`, and any future resources — would need its own logging statements. If the log format needs to change, every method must be updated individually, which is error-prone and time-consuming. The filter centralises this logic in one place.

Second, logging is a **cross-cutting concern** — it applies to all requests regardless of which resource handles them. JAX-RS filters are the framework's designated mechanism for cross-cutting concerns: they execute for every request and response automatically, without any resource class needing to invoke them. This keeps resource classes focused purely on business logic.

Third, filters have access to the **full request and response context** — the HTTP method, URI, status code, headers, and timing — which is difficult to capture cleanly from within a resource method, especially the response status code which is only determined after the method returns.

Finally, this approach is more **maintainable and testable**. The filter can be unit-tested independently, enabled or disabled with a single annotation change, and swapped out for a different logging implementation without touching any business logic.

---

## Project Structure

```
smart-campus-api/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/com/university/smartcampus/
        │   ├── SmartCampusApplication.java
        │   ├── Main.java
        │   ├── dto/
        │   ├── storage/
        │   ├── resources/
        │   ├── exceptions/
        │   ├── mappers/
        │   └── filters/
        └── webapp/
            └── WEB-INF/
                └── web.xml
```
