# User Repository API

The User Repository API provides a clean interface to fetch GitHub-style user repository data. It supports standard retrieval and an optional cache-refresh mechanism.

---

# Starting the Spring Boot Application

Choose one of the following methods to start your application based on your current workflow:

### 1. Using Docker (Containerized)
This command builds your container image based on your `Dockerfile` and starts the application as a service defined in your `docker-compose.yml`.

* **Prerequisite**: Install [Docker Desktop](https://www.docker.com/products/docker-desktop/) on your local machine.
* **Command**:
  ```bash
  docker compose up --build
  ```

### 2. Using Gradle (Development)
This is the standard way to run the application directly from source code during development. It compiles the code and starts the embedded web server.
* **Prerequisite**: Ensure you have [Gradle](https://gradle.org/install/) and [Java](https://www.oracle.com/java/technologies/javase-jdk11-downloads.html) installed on your machine.
* **Command**:
  ```bash
  ./gradlew bootRun
  ```

### 3. Using Java (Production/Standalone)
Once you have built the application into an executable JAR file, you can run it directly with the Java runtime.
* **Prerequisite**: First, build the JAR file using `./gradlew bootJar`.
* **Command**:
  ```bash
  java -jar build/libs/your-app-name-0.0.1-SNAPSHOT.jar
  ```
*(Note: Replace `your-app-name-0.0.1-SNAPSHOT.jar` with the actual name of the file generated in your `build/libs` directory.)*

---

### Comparison of Methods

| Method | Best For | Requirement |
| :--- | :--- | :--- |
| **Docker** | Environment consistency | Docker Desktop running |
| **Gradle** | Rapid local development | Java/Gradle installed |
| **Java** | Production deployment | Compiled `.jar` file |

## Endpoint Specification

### `GET /api/{username}`
Retrieves repository information for the specified GitHub user.

*   **Path Parameter**: `{username}` — The GitHub username to look up.
*   **Query Parameter**: `refresh` (optional) — If set to `true`, forces a fresh fetch from the remote GitHub API, bypassing the local cache. Defaults to `false`.
*   **Content-Type**: `application/json`

---

## How to Access the API

Ensure your Spring Boot application is running (typically on `http://localhost:8080`).

### 1. Web Browser
Simply navigate to the URL in your address bar.

*   **Standard Request**: `http://localhost:8080/api/octocat`
*   **Bypass Cache**: `http://localhost:8080/api/octocat?refresh=true`

### 2. cURL
Use the following commands in your terminal to interact with the API:

*   **Standard Request**:
    ```bash
    curl -X GET http://localhost:8080/api/octocat
    ```
*   **Bypass Cache**:
    ```bash
    curl -X GET "http://localhost:8080/api/octocat?refresh=true"
    ```

### 3. Postman
1. Open **Postman** and create a new **HTTP Request**.
2. Set the method dropdown to **GET**.
3. Enter the Request URL: `http://localhost:8080/api/octocat`
4. To bypass the cache, navigate to the **Params** tab and add the query parameter:
   *   **Key**: `refresh`
   *   **Value**: `true`
5. Click **Send**.

---

## Example Response Format
The API returns a JSON object representing the user's repository details:

```json
{
   "user_name": "octocat",
   "repositories": [
      {
         "name": "boysenberry-repo-1",
         "url": "https://github.com/octocat/boysenberry-repo-1"
      }
   ]
}
```
## System Architecture & Rate Limiting

This application implements a custom in-memory **Fixed Window Rate Limiter** to prevent API abuse and manage throughput effectively.

### Rate Limiter Configuration
The system uses a sliding-window-like mechanism based on the following configurations defined in `application.properties`:

*   **Max Requests**: `github.ratelimit` set to `30` requests within a `60` minute window.
*   **Default Cleanup**: The `GitHubRateLimiter` bean enforces a hard-coded global reset window of 60 minutes for the base `RateLimiter` logic.

### How it works:
*   **Key-Based Tracking**: Requests are tracked per api key using a `ConcurrentHashMap` for thread-safe access.
*   **Expiration**: Once the `expiresIn` timestamp is reached, the counter for that specific key is reset automatically.
*   **Threshold Enforcement**: If the `AtomicInteger` count exceeds the `maxRequests` configured for that user, the `exceededRequests` method returns `true`.


### TTL (Time-To-Live) Cache Implementation

This application features a custom, thread-safe `TtlCache` abstract class designed for efficient in-memory data expiration and automated cleanup.

*   **Storage**: Utilizes a `ConcurrentHashMap` to store cache entries, ensuring thread-safe access for high-concurrency environments.
*   **Expiration Logic**: Each entry is wrapped in an `Entry<V>` object containing a pre-calculated `expiryTime` based on the configured `timeToLive`.
*   **Lazy Validation**: The `get(K key)` method performs an immediate check; if an entry is null or expired, it returns `null` regardless of its presence in the map.

### Automated Cleanup Strategy
To prevent memory leaks from stale entries, the cache implements an asynchronous, periodic eviction strategy:

*   **Trigger**: Cleanup is triggered during `get()` requests only after the `cleanupIntervalTime` (fixed at 5 minutes) has elapsed.
*   **Concurrency Control**: Uses an `AtomicBoolean` (`isCleaning`) to ensure only one cleanup task runs at a time, preventing redundant processing.
*   **Non-Blocking Execution**: Cleanup tasks are dispatched using a dedicated `ExecutorService` configured for **Java Virtual Threads** (`Executors.newVirtualThreadPerTaskExecutor()`), minimizing impact on application latency.
*   **Eviction**: The task iterates through the map and uses `removeIf` to purge all expired entries in the background.

### Key Configuration
| Property | Value | Description |
| :--- | :--- | :--- |
| **Cleanup Interval** | 5 Minutes | The minimum time elapsed before a new background cleanup cycle is triggered. |
| **Concurrency** | `ConcurrentHashMap` | Thread-safe storage for key-value pairs. |
| **Threading Model** | Virtual Threads | Lightweight threads used for asynchronous background eviction. |

> **Note**: Because cleanup is triggered by `get()` calls, the cache relies on traffic to initiate the eviction of expired entries. In low-traffic scenarios, expired items may remain in memory until the next `get()` request triggers the threshold check.
---