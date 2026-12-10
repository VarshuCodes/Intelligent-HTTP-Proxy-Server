"Intelligent HTTP/1.1 Proxy Server"

An intelligent HTTP/1.1 proxy server developed using Java Socket Programming. The project implements web caching, conditional GET requests, round-robin load balancing, backend failure detection, HTTP request logging, and a real-time monitoring dashboard.

**Project Overview**
-This project demonstrates how a proxy server acts as an intermediary between clients and multiple backend servers.
-It receives HTTP requests, selects an available backend, forwards requests, manages cached responses, and monitors server performance.
-The system is designed to improve response efficiency, distribute incoming requests, and provide visibility into backend server health.

**Features**
- HTTP/1.1 Proxy Server: Handles client HTTP requests and forwards them to backend servers.
- Web Caching: Stores responses in memory to reduce unnecessary data transfer.
- Conditional GET: Uses `If-Modified-Since` requests to validate cached resources and handle `304 Not Modified` responses.
- Round-Robin Load Balancing: Distributes incoming requests across multiple backend servers.
- Backend Failure Detection: Detects unavailable backend servers and skips them during server selection.
- Service Unavailable Handling: Returns HTTP `503 Service Unavailable` when all backend servers are offline.
- Request Logging: Records request time, method, URL, selected backend, and HTTP response status.
- Real-Time Monitoring Dashboard: Displays request statistics, backend status, cache metrics, and HTTP logs.

**Technologies Used**
| Technology | Purpose |
| Java | Core application development |
| Java Socket Programming | Client-server communication |
| HTTP/1.1 | Request and response handling |
| HTML | Dashboard structure |
| CSS | Dashboard styling |
| JavaScript | Dashboard functionality |
| Chart.js | Backend request distribution chart |
| Eclipse IDE | Development environment |

**System Architecture**
The application consists of a proxy server, three backend server instances, a caching manager, a load balancer, a request logger, and a monitoring dashboard.

             Client / Browser
                    |
                    v
          HTTP Proxy Server
               Port 8080
                    |
          +---------+---------+
          |         |         |
          v         v         v
       Backend 1 Backend 2 Backend 3
        :8081     :8082     :8083
          |
          v
     HTTP Response
          |
          v
    Cache Management
          |
          v
   Monitoring Server
        Port 8090
          |
          v
    Web Dashboard

**Project Structure**
IntelligentHTTPProxy/
│
├── src/
│   ├── module-info.java
│   └── proxy/
│       ├── BackendServer.java
│       ├── CacheManager.java
│       ├── LoadBalancer.java
│       ├── MonitoringServer.java
│       ├── ProxyServer.java
│       └── RequestLogger.java
│
├── dashboard/
│   ├── index.html
│   ├── style.css
│   └── script.js
│
├── .classpath
└── .project


**-> How to Run**
Prerequisites
- Java Development Kit (JDK)
- Eclipse IDE
- A modern web browser
Step 1: Import the Project
1. Open Eclipse IDE.
2. Select File → Import → Existing Projects into Workspace.
3. Browse to the downloaded project folder.
4. Select the project and click Finish.

Step 2: Start Backend Servers
Run `BackendServer.java` three times using separate Eclipse Run Configurations.
| Instance | Program Arguments | Port |
|---|---|---|
| Backend 1 | `8081 Backend-1` | 8081 |
| Backend 2 | `8082 Backend-2` | 8082 |
| Backend 3 | `8083 Backend-3` | 8083 |

Step 3: Start the Proxy Server
Run `ProxyServer.java`.
The proxy server listens on port 8080. The monitoring server starts automatically on port 8090.

Step 4: Open the Dashboard
Open `dashboard/index.html` in a web browser to view the monitoring dashboard.

Step 5: Test the Proxy
Open the following URL:
`http://localhost:8080/test`
The proxy forwards the request to an available backend server and returns its response.
Monitoring endpoints:
- `http://localhost:8090/api/stats`
- `http://localhost:8090/api/logs`

**Testing**
The following scenarios can be tested:
1. Start all three backend servers and send multiple requests through the proxy.
2. Stop one backend and verify that requests are routed to available servers.
3. Stop all backend servers and verify that the proxy returns HTTP 503.
4. Send repeated requests to observe cache validation using conditional GET.
5. Open the monitoring dashboard to view request statistics and backend health.
6. Access the HTTP logs endpoint to inspect recorded requests.

**Future Enhancements**
- Persistent caching using disk storage.
- HTTPS support.
- Advanced load-balancing algorithms.
- Authentication and access control.
- Improved monitoring and performance analytics.

**Author**
VarshuCodes
Developed as a Computer Science Engineering mini project.

This project demonstrates HTTP communication, socket programming, caching, load balancing, and distributed server monitoring using Java.
