
const API_URL = "http://localhost:8090/api/stats";
const LOGS_API_URL = "http://localhost:8090/api/logs";

// Load statistics from Java Monitoring API
async function updateDashboard() {
    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Monitoring API unavailable");
        }

        const data = await response.json();

        document.getElementById("totalRequests").textContent =
            data.totalRequests;

        document.getElementById("cacheHits").textContent =
            data.cacheHits;

        document.getElementById("cacheMisses").textContent =
            data.cacheMisses;

        document.getElementById("hitRate").textContent =
            data.hitRate.toFixed(2) + "%";

        document.getElementById("cachedResources").textContent =
            data.cachedResources;

        updateChart(data);
		const backendStatuses = [
		    data.backends.backend1,
		    data.backends.backend2,
		    data.backends.backend3
		];

		document.querySelectorAll(".server-status").forEach((element, index) => {
		    if (backendStatuses[index]) {
		        element.textContent = "ONLINE";
		        element.style.color = "#4ade80";
		        element.style.background = "#163b2a";
		    } else {
		        element.textContent = "OFFLINE";
		        element.style.color = "#f87171";
		        element.style.background = "#451f25";
		    }
		});

    } catch (error) {
        console.error("Dashboard error:", error);
    }
}

// Load balancing chart
const ctx = document.getElementById("requestChart");

const requestChart = new Chart(ctx, {
    type: "doughnut",

    data: {
        labels: ["Backend 1", "Backend 2", "Backend 3"],

        datasets: [{
            data: [0, 0, 0],
            backgroundColor: ["#38bdf8", "#a78bfa", "#4ade80"]
        }]
    },

    options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
			legend: {
			    labels: {
			        color: "#365B69",
			        font: {
			            size: 13
			        }
			    }
			},
			title: {
			    display: true,
			    text: "Backend Request Distribution",
			    color: "#164E63",
			    font: {
			        size: 16,
			        weight: "bold"
			    }
			}
        }
    }
});

// Update chart
function updateChart(data) {
    requestChart.data.datasets[0].data = [
        data.backendRequests.backend1,
        data.backendRequests.backend2,
        data.backendRequests.backend3
    ];

    requestChart.update();
}
async function updateLogs() {
    try {
        const response = await fetch(LOGS_API_URL);

        if (!response.ok) {
            throw new Error("Unable to fetch HTTP logs");
        }

        const logs = await response.json();

        const tableBody = document.getElementById("logsTableBody");

        if (logs.length === 0) {
            tableBody.innerHTML =
                '<tr><td colspan="5">Waiting for HTTP requests...</td></tr>';
            return;
        }

        tableBody.innerHTML = "";

        logs.forEach(log => {
            const row = document.createElement("tr");

            [log.time, log.method, log.url, log.backend, log.status]
                .forEach(value => {
                    const cell = document.createElement("td");
                    cell.textContent = value;
                    row.appendChild(cell);
                });

            tableBody.appendChild(row);
        });

    } catch (error) {
        console.error("HTTP Logs error:", error);
    }
}

// Refresh statistics every 2 seconds
updateDashboard();
updateLogs();

setInterval(updateDashboard, 2000);
setInterval(updateLogs, 2000);
