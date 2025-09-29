class Dashboard {
    constructor() {
        this.baseUrl = 'http://localhost:8082/api/metrics';
        this.popularPagesChart = null;
        this.recentActivityChart = null;
        this.updateInterval = 5000; // Update every 5 seconds
        
        this.init();
    }

    init() {
        this.loadData();
        setInterval(() => this.loadData(), this.updateInterval);
    }

    async loadData() {
        try {
            await Promise.all([
                this.loadUserActivity(),
                this.loadRealTimeData(),
                this.loadPopularPages(),
                this.loadRecentActivity()
            ]);
            this.updateLastUpdated();
        } catch (error) {
            console.error('Error loading data:', error);
        }
    }

    async loadUserActivity() {
        const response = await fetch(`${this.baseUrl}/user-activity?hoursBack=24`);
        const data = await response.json();
        document.getElementById('totalViews').textContent = data.totalViews.toLocaleString();
    }

    async loadRealTimeData() {
        const response = await fetch(`${this.baseUrl}/realtime`);
        const data = await response.json();
        
        const currentMinuteViews = data.reduce((sum, item) => sum + item.viewCount, 0);
        document.getElementById('currentMinuteViews').textContent = currentMinuteViews;
    }

    async loadPopularPages() {
        const response = await fetch(`${this.baseUrl}/popular-pages?hoursBack=24`);
        const data = await response.json();
        
        // Update top page card
        if (data.length > 0) {
            const [topPage, topViews] = data[0];
            document.getElementById('topPage').textContent = this.truncateUrl(topPage);
            document.getElementById('topPageViews').textContent = `${topViews} views`;
        }

        // Update popular pages chart
        this.updatePopularPagesChart(data);
    }

    async loadRecentActivity() {
        const response = await fetch(`${this.baseUrl}/page-views?hoursBack=1`);
        const data = await response.json();
        this.updateRecentActivityChart(data);
    }

    updatePopularPagesChart(data) {
        const ctx = document.getElementById('popularPagesChart').getContext('2d');
        
        const labels = data.map(item => this.truncateUrl(item[0]));
        const views = data.map(item => item[1]);

        if (this.popularPagesChart) {
            this.popularPagesChart.destroy();
        }

        this.popularPagesChart = new Chart(ctx, {
            type: 'bar',
            data: {
                labels: labels,
                datasets: [{
                    label: 'Page Views',
                    data: views,
                    backgroundColor: 'rgba(54, 162, 235, 0.6)',
                    borderColor: 'rgba(54, 162, 235, 1)',
                    borderWidth: 1
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    legend: {
                        display: false
                    },
                    title: {
                        display: true,
                        text: 'Most Viewed Pages'
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        title: {
                            display: true,
                            text: 'Views'
                        }
                    }
                }
            }
        });
    }

    updateRecentActivityChart(data) {
        const ctx = document.getElementById('recentActivityChart').getContext('2d');
        
        // Group by time window and sum views
        const timeMap = new Map();
        data.forEach(item => {
            const time = new Date(item.timeWindow).toLocaleTimeString();
            timeMap.set(time, (timeMap.get(time) || 0) + item.viewCount);
        });

        const labels = Array.from(timeMap.keys());
        const views = Array.from(timeMap.values());

        if (this.recentActivityChart) {
            this.recentActivityChart.destroy();
        }

        this.recentActivityChart = new Chart(ctx, {
            type: 'line',
            data: {
                labels: labels,
                datasets: [{
                    label: 'Views per Minute',
                    data: views,
                    backgroundColor: 'rgba(255, 99, 132, 0.2)',
                    borderColor: 'rgba(255, 99, 132, 1)',
                    borderWidth: 2,
                    tension: 0.1,
                    fill: true
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    title: {
                        display: true,
                        text: 'Recent Page View Activity'
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        title: {
                            display: true,
                            text: 'Views'
                        }
                    },
                    x: {
                        title: {
                            display: true,
                            text: 'Time'
                        }
                    }
                }
            }
        });
    }

    truncateUrl(url, maxLength = 30) {
        if (url.length <= maxLength) return url;
        return url.substring(0, maxLength) + '...';
    }

    updateLastUpdated() {
        const now = new Date().toLocaleTimeString();
        document.getElementById('lastUpdated').textContent = `Last updated: ${now}`;
    }
}

// Initialize dashboard when page loads
document.addEventListener('DOMContentLoaded', () => {
    new Dashboard();
});
