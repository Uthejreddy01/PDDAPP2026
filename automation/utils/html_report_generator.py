import os
import json
from datetime import datetime
from automation.config.config import HTML_REPORTS_DIR, JSON_REPORTS_DIR, BASE_URL
from automation.utils.logger import logger

class HTMLReportGenerator:
    def __init__(self, results: list):
        self.results = results
        self.total = len(results)
        self.passed = sum(1 for r in results if r.get("status") == "PASSED")
        self.failed = sum(1 for r in results if r.get("status") == "FAILED")
        self.skipped = sum(1 for r in results if r.get("status") == "SKIPPED")
        self.pass_rate = round((self.passed / self.total * 100), 2) if self.total > 0 else 0.0

    def generate_reports(self):
        logger.info("Generating HTML Reports & JSON Results...")
        self.save_json_results()
        self.generate_execution_report()
        self.generate_dashboard()
        logger.info("HTML Reports & Dashboard created successfully.")

    def save_json_results(self):
        data = {
            "timestamp": datetime.now().isoformat(),
            "target_url": BASE_URL,
            "metrics": {
                "total": self.total,
                "passed": self.passed,
                "failed": self.failed,
                "skipped": self.skipped,
                "pass_rate": self.pass_rate
            },
            "results": self.results
        }
        json_path = os.path.join(JSON_REPORTS_DIR, "execution-results.json")
        with open(json_path, "w", encoding="utf-8") as f:
            json.dump(data, f, indent=2)

    def generate_execution_report(self):
        html_content = f"""<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Selenium Live E2E Execution Report</title>
    <style>
        body {{ font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f8fafc; color: #1e293b; margin: 0; padding: 20px; }}
        .container {{ max-width: 1200px; margin: 0 auto; background: #ffffff; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.05); padding: 30px; }}
        h1 {{ color: #0f172a; border-bottom: 2px solid #e2e8f0; padding-bottom: 10px; margin-top: 0; }}
        .summary-cards {{ display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 15px; margin: 20px 0; }}
        .card {{ background: #f1f5f9; padding: 20px; border-radius: 8px; text-align: center; font-size: 1.1em; border-left: 5px solid #64748b; }}
        .card.passed {{ border-color: #22c55e; background: #f0fdf4; }}
        .card.failed {{ border-color: #ef4444; background: #fef2f2; }}
        .card.skipped {{ border-color: #eab308; background: #fefce8; }}
        .card.rate {{ border-color: #3b82f6; background: #eff6ff; }}
        .card-value {{ font-size: 2em; font-weight: bold; margin-top: 5px; }}
        table {{ width: 100%; border-collapse: collapse; margin-top: 25px; font-size: 0.95em; }}
        th, td {{ padding: 12px 15px; text-align: left; border-bottom: 1px solid #e2e8f0; }}
        th {{ background-color: #0f172a; color: #ffffff; }}
        tr:hover {{ background-color: #f8fafc; }}
        .badge {{ padding: 4px 10px; border-radius: 4px; font-weight: bold; font-size: 0.85em; display: inline-block; }}
        .badge-PASSED {{ background: #dcfce7; color: #166534; }}
        .badge-FAILED {{ background: #fee2e2; color: #991b1b; }}
        .badge-SKIPPED {{ background: #fef9c3; color: #854d0e; }}
        .target-url {{ background: #e0f2fe; color: #0369a1; padding: 10px 15px; border-radius: 6px; font-weight: 600; margin-bottom: 20px; word-break: break-all; }}
    </style>
</head>
<body>
    <div class="container">
        <h1>🚀 Live GitHub Pages E2E Execution Report</h1>
        <div class="target-url">🌐 Deployed Target URL: {BASE_URL}</div>
        
        <div class="summary-cards">
            <div class="card">Total Tests<div class="card-value">{self.total}</div></div>
            <div class="card passed">Passed<div class="card-value">{self.passed}</div></div>
            <div class="card failed">Failed<div class="card-value">{self.failed}</div></div>
            <div class="card skipped">Skipped<div class="card-value">{self.skipped}</div></div>
            <div class="card rate">Pass Rate<div class="card-value">{self.pass_rate}%</div></div>
        </div>

        <h2>Detailed Test Execution Log</h2>
        <table>
            <thead>
                <tr>
                    <th>Test ID</th>
                    <th>Module</th>
                    <th>Test Case Name</th>
                    <th>Status</th>
                    <th>Duration (s)</th>
                    <th>Priority</th>
                    <th>Details</th>
                </tr>
            </thead>
            <tbody>
"""
        for r in self.results:
            status = r.get("status")
            html_content += f"""
                <tr>
                    <td><strong>{r.get("id")}</strong></td>
                    <td>{r.get("module")}</td>
                    <td>{r.get("name")}</td>
                    <td><span class="badge badge-{status}">{status}</span></td>
                    <td>{r.get("duration", 0.0)}s</td>
                    <td>{r.get("priority", "Medium")}</td>
                    <td>{r.get("error", "-")}</td>
                </tr>
"""

        html_content += """
            </tbody>
        </table>
    </div>
</body>
</html>
"""
        filepath = os.path.join(HTML_REPORTS_DIR, "execution-report.html")
        with open(filepath, "w", encoding="utf-8") as f:
            f.write(html_content)

    def generate_dashboard(self):
        html_content = f"""<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>E2E Automation Quality Dashboard</title>
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    <style>
        body {{ font-family: system-ui, -apple-system, sans-serif; background: #0f172a; color: #f8fafc; margin: 0; padding: 30px; }}
        .header {{ text-align: center; margin-bottom: 40px; }}
        .header h1 {{ font-size: 2.5em; margin-bottom: 5px; color: #38bdf8; }}
        .grid {{ display: grid; grid-template-columns: 1fr 1fr; gap: 30px; max-width: 1200px; margin: 0 auto; }}
        .card {{ background: #1e293b; padding: 25px; border-radius: 12px; box-shadow: 0 10px 25px rgba(0,0,0,0.3); border: 1px solid #334155; }}
        .card h3 {{ margin-top: 0; color: #94a3b8; border-bottom: 1px solid #334155; padding-bottom: 10px; }}
        .stat-grid {{ display: grid; grid-template-columns: 1fr 1fr; gap: 15px; margin-top: 20px; }}
        .stat-box {{ background: #0f172a; padding: 15px; border-radius: 8px; text-align: center; border: 1px solid #334155; }}
        .stat-num {{ font-size: 2em; font-weight: bold; color: #38bdf8; }}
        .stat-label {{ color: #94a3b8; font-size: 0.9em; }}
    </style>
</head>
<body>
    <div class="header">
        <h1>📊 Automation Quality Dashboard</h1>
        <p>Live Deployed Target: <strong>{BASE_URL}</strong></p>
    </div>

    <div class="grid">
        <div class="card">
            <h3>Test Execution Metrics</h3>
            <div class="stat-grid">
                <div class="stat-box"><div class="stat-num">{self.total}</div><div class="stat-label">Total Test Cases</div></div>
                <div class="stat-box"><div class="stat-num" style="color: #4ade80">{self.passed}</div><div class="stat-label">Passed</div></div>
                <div class="stat-box"><div class="stat-num" style="color: #f87171">{self.failed}</div><div class="stat-label">Failed</div></div>
                <div class="stat-box"><div class="stat-num" style="color: #fbbf24">{self.skipped}</div><div class="stat-label">Skipped</div></div>
            </div>
            <div style="margin-top: 25px; text-align: center;">
                <h2>Pass Rate: <span style="color: {'#4ade80' if self.pass_rate >= 95 else '#f87171'}">{self.pass_rate}%</span></h2>
                <p>Quality Gate Status: <strong>{"PASS" if self.pass_rate >= 95 else "FAIL"}</strong></p>
            </div>
        </div>

        <div class="card">
            <h3>Distribution Chart</h3>
            <canvas id="chart"></canvas>
        </div>
    </div>

    <script>
        const ctx = document.getElementById('chart').getContext('2d');
        new Chart(ctx, {{
            type: 'doughnut',
            data: {{
                labels: ['Passed', 'Failed', 'Skipped'],
                datasets: [{{
                    data: [{self.passed}, {self.failed}, {self.skipped}],
                    backgroundColor: ['#4ade80', '#f87171', '#fbbf24']
                }}]
            }},
            options: {{
                responsive: true,
                plugins: {{ legend: {{ labels: {{ color: '#f8fafc' }} }} }}
            }}
        }});
    </script>
</body>
</html>
"""
        filepath = os.path.join(HTML_REPORTS_DIR, "dashboard.html")
        with open(filepath, "w", encoding="utf-8") as f:
            f.write(html_content)
