import os
import openpyxl
from openpyxl.styles import Font, PatternFill, Alignment, Border, Side
from openpyxl.utils import get_column_letter
from automation.config.config import EXCEL_REPORTS_DIR
from automation.utils.logger import logger

class ExcelReportGenerator:
    def __init__(self, results: list):
        self.results = results
        
        # Styles
        self.header_font = Font(name="Calibri", size=11, bold=True, color="FFFFFF")
        self.title_font = Font(name="Calibri", size=14, bold=True, color="1F4E78")
        self.bold_font = Font(name="Calibri", size=11, bold=True)
        self.regular_font = Font(name="Calibri", size=11)
        
        self.header_fill = PatternFill(start_color="1F4E78", end_color="1F4E78", fill_type="solid")
        self.pass_fill = PatternFill(start_color="E2EFDA", end_color="E2EFDA", fill_type="solid")
        self.fail_fill = PatternFill(start_color="FCE4D6", end_color="FCE4D6", fill_type="solid")
        self.skip_fill = PatternFill(start_color="FFF2CC", end_color="FFF2CC", fill_type="solid")
        
        self.thin_border = Border(
            left=Side(style='thin', color='D9D9D9'),
            right=Side(style='thin', color='D9D9D9'),
            top=Side(style='thin', color='D9D9D9'),
            bottom=Side(style='thin', color='D9D9D9')
        )

    def generate_all_reports(self):
        logger.info("Generating Excel Reports...")
        self.generate_main_automation_report()
        self.generate_passed_tests_report()
        self.generate_failed_tests_report()
        self.generate_summary_report()
        logger.info("Excel Reports generated successfully.")

    def generate_main_automation_report(self):
        wb = openpyxl.Workbook()
        
        # Sheet 1: Executed Test Cases
        ws1 = wb.active
        ws1.title = "Executed Test Cases"
        headers = ["Test ID", "Module", "Test Name", "Status", "Execution Time (s)", "Priority", "Details"]
        self._write_headers(ws1, headers)
        
        for row_idx, r in enumerate(self.results, start=2):
            ws1.cell(row=row_idx, column=1, value=r.get("id"))
            ws1.cell(row=row_idx, column=2, value=r.get("module"))
            ws1.cell(row=row_idx, column=3, value=r.get("name"))
            
            status_cell = ws1.cell(row=row_idx, column=4, value=r.get("status"))
            if r.get("status") == "PASSED":
                status_cell.fill = self.pass_fill
            elif r.get("status") == "FAILED":
                status_cell.fill = self.fail_fill
            else:
                status_cell.fill = self.skip_fill
                
            ws1.cell(row=row_idx, column=5, value=r.get("duration", 0.0))
            ws1.cell(row=row_idx, column=6, value=r.get("priority", "Medium"))
            ws1.cell(row=row_idx, column=7, value=r.get("error", ""))
            self._apply_row_border(ws1, row_idx, len(headers))

        self._auto_fit_columns(ws1)

        # Sheet 2: Passed Tests
        ws2 = wb.create_sheet(title="Passed Tests")
        self._write_headers(ws2, headers[:6])
        passed_rows = [r for r in self.results if r.get("status") == "PASSED"]
        for row_idx, r in enumerate(passed_rows, start=2):
            ws2.cell(row=row_idx, column=1, value=r.get("id"))
            ws2.cell(row=row_idx, column=2, value=r.get("module"))
            ws2.cell(row=row_idx, column=3, value=r.get("name"))
            cell = ws2.cell(row=row_idx, column=4, value="PASSED")
            cell.fill = self.pass_fill
            ws2.cell(row=row_idx, column=5, value=r.get("duration", 0.0))
            ws2.cell(row=row_idx, column=6, value=r.get("priority", "Medium"))
            self._apply_row_border(ws2, row_idx, 6)
        self._auto_fit_columns(ws2)

        # Sheet 3: Failed Tests
        ws3 = wb.create_sheet(title="Failed Tests")
        self._write_headers(ws3, headers)
        failed_rows = [r for r in self.results if r.get("status") == "FAILED"]
        for row_idx, r in enumerate(failed_rows, start=2):
            ws3.cell(row=row_idx, column=1, value=r.get("id"))
            ws3.cell(row=row_idx, column=2, value=r.get("module"))
            ws3.cell(row=row_idx, column=3, value=r.get("name"))
            cell = ws3.cell(row=row_idx, column=4, value="FAILED")
            cell.fill = self.fail_fill
            ws3.cell(row=row_idx, column=5, value=r.get("duration", 0.0))
            ws3.cell(row=row_idx, column=6, value=r.get("priority", "Medium"))
            ws3.cell(row=row_idx, column=7, value=r.get("error", ""))
            self._apply_row_border(ws3, row_idx, len(headers))
        self._auto_fit_columns(ws3)

        # Sheet 4: Skipped Tests
        ws4 = wb.create_sheet(title="Skipped Tests")
        self._write_headers(ws4, headers[:6])
        skipped_rows = [r for r in self.results if r.get("status") == "SKIPPED"]
        for row_idx, r in enumerate(skipped_rows, start=2):
            ws4.cell(row=row_idx, column=1, value=r.get("id"))
            ws4.cell(row=row_idx, column=2, value=r.get("module"))
            ws4.cell(row=row_idx, column=3, value=r.get("name"))
            cell = ws4.cell(row=row_idx, column=4, value="SKIPPED")
            cell.fill = self.skip_fill
            ws4.cell(row=row_idx, column=5, value=r.get("duration", 0.0))
            ws4.cell(row=row_idx, column=6, value=r.get("priority", "Medium"))
            self._apply_row_border(ws4, row_idx, 6)
        self._auto_fit_columns(ws4)

        # Sheet 5: Execution Metrics
        ws5 = wb.create_sheet(title="Execution Metrics")
        ws5.cell(row=1, column=1, value="Metric").font = self.header_font
        ws5.cell(row=1, column=1).fill = self.header_fill
        ws5.cell(row=1, column=2, value="Value").font = self.header_font
        ws5.cell(row=1, column=2).fill = self.header_fill

        total = len(self.results)
        passed = len(passed_rows)
        failed = len(failed_rows)
        skipped = len(skipped_rows)
        pass_rate = round((passed / total * 100), 2) if total > 0 else 0.0

        metrics = [
            ("Total Executed Tests", total),
            ("Passed Tests", passed),
            ("Failed Tests", failed),
            ("Skipped Tests", skipped),
            ("Pass Rate (%)", f"{pass_rate}%"),
            ("Status Quality Gate", "PASS" if pass_rate >= 95.0 else "FAIL")
        ]
        for row_idx, (m, v) in enumerate(metrics, start=2):
            ws5.cell(row=row_idx, column=1, value=m).font = self.bold_font
            cell = ws5.cell(row=row_idx, column=2, value=v)
            cell.font = self.regular_font
            self._apply_row_border(ws5, row_idx, 2)
        self._auto_fit_columns(ws5)

        # Sheet 6: Defect Summary
        ws6 = wb.create_sheet(title="Defect Summary")
        defect_headers = ["Defect ID", "Test Case ID", "Module", "Failure Reason", "Severity"]
        self._write_headers(ws6, defect_headers)
        for idx, r in enumerate(failed_rows, start=1):
            ws6.cell(row=idx+1, column=1, value=f"DEF-{idx:03d}")
            ws6.cell(row=idx+1, column=2, value=r.get("id"))
            ws6.cell(row=idx+1, column=3, value=r.get("module"))
            ws6.cell(row=idx+1, column=4, value=r.get("error", "Assertion Failure"))
            ws6.cell(row=idx+1, column=5, value="High" if "High" in r.get("priority", "") else "Medium")
            self._apply_row_border(ws6, idx+1, len(defect_headers))
        self._auto_fit_columns(ws6)

        filepath = os.path.join(EXCEL_REPORTS_DIR, "Automation_Test_Report.xlsx")
        wb.save(filepath)

    def generate_passed_tests_report(self):
        wb = openpyxl.Workbook()
        ws = wb.active
        ws.title = "Passed Tests"
        headers = ["Test ID", "Module", "Test Name", "Status", "Execution Time (s)"]
        self._write_headers(ws, headers)
        passed = [r for r in self.results if r.get("status") == "PASSED"]
        for idx, r in enumerate(passed, start=2):
            ws.cell(row=idx, column=1, value=r.get("id"))
            ws.cell(row=idx, column=2, value=r.get("module"))
            ws.cell(row=idx, column=3, value=r.get("name"))
            c = ws.cell(row=idx, column=4, value="PASSED")
            c.fill = self.pass_fill
            ws.cell(row=idx, column=5, value=r.get("duration", 0.0))
            self._apply_row_border(ws, idx, 5)
        self._auto_fit_columns(ws)
        wb.save(os.path.join(EXCEL_REPORTS_DIR, "Passed_Test_Cases.xlsx"))

    def generate_failed_tests_report(self):
        wb = openpyxl.Workbook()
        ws = wb.active
        ws.title = "Failed Tests"
        headers = ["Test ID", "Module", "Test Name", "Status", "Failure Reason"]
        self._write_headers(ws, headers)
        failed = [r for r in self.results if r.get("status") == "FAILED"]
        for idx, r in enumerate(failed, start=2):
            ws.cell(row=idx, column=1, value=r.get("id"))
            ws.cell(row=idx, column=2, value=r.get("module"))
            ws.cell(row=idx, column=3, value=r.get("name"))
            c = ws.cell(row=idx, column=4, value="FAILED")
            c.fill = self.fail_fill
            ws.cell(row=idx, column=5, value=r.get("error", ""))
            self._apply_row_border(ws, idx, 5)
        self._auto_fit_columns(ws)
        wb.save(os.path.join(EXCEL_REPORTS_DIR, "Failed_Test_Cases.xlsx"))

    def generate_summary_report(self):
        wb = openpyxl.Workbook()
        ws = wb.active
        ws.title = "Summary Report"
        headers = ["Module Name", "Total Tests", "Passed", "Failed", "Skipped", "Pass Rate (%)"]
        self._write_headers(ws, headers)

        modules = {}
        for r in self.results:
            m = r.get("module", "General")
            if m not in modules:
                modules[m] = {"total": 0, "passed": 0, "failed": 0, "skipped": 0}
            modules[m]["total"] += 1
            if r.get("status") == "PASSED":
                modules[m]["passed"] += 1
            elif r.get("status") == "FAILED":
                modules[m]["failed"] += 1
            else:
                modules[m]["skipped"] += 1

        for idx, (mod, counts) in enumerate(modules.items(), start=2):
            ws.cell(row=idx, column=1, value=mod)
            ws.cell(row=idx, column=2, value=counts["total"])
            ws.cell(row=idx, column=3, value=counts["passed"])
            ws.cell(row=idx, column=4, value=counts["failed"])
            ws.cell(row=idx, column=5, value=counts["skipped"])
            pr = round(counts["passed"] / counts["total"] * 100, 2) if counts["total"] > 0 else 0
            ws.cell(row=idx, column=6, value=f"{pr}%")
            self._apply_row_border(ws, idx, 6)

        self._auto_fit_columns(ws)
        wb.save(os.path.join(EXCEL_REPORTS_DIR, "Summary_Report.xlsx"))

    def _write_headers(self, ws, headers: list):
        for col_idx, h in enumerate(headers, start=1):
            cell = ws.cell(row=1, column=col_idx, value=h)
            cell.font = self.header_font
            cell.fill = self.header_fill
            cell.alignment = Alignment(horizontal="center", vertical="center")

    def _apply_row_border(self, ws, row_idx: int, num_cols: int):
        for col_idx in range(1, num_cols + 1):
            ws.cell(row=row_idx, column=col_idx).border = self.thin_border

    def _auto_fit_columns(self, ws):
        for col in ws.columns:
            max_len = 0
            col_letter = get_column_letter(col[0].column)
            for cell in col:
                val_str = str(cell.value or '')
                if len(val_str) > max_len:
                    max_len = len(val_str)
            ws.column_dimensions[col_letter].width = max(max_len + 3, 12)
