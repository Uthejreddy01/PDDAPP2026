import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Download, FileText, CheckCircle, ArrowLeft, Printer, Share2 } from 'lucide-react';

export default function ExportReportPage() {
  const { patientId = 'P001' } = useParams();
  const navigate = useNavigate();
  const [format, setFormat] = useState('pdf');
  const [dateRange, setDateRange] = useState('30d');
  const [includeCharts, setIncludeCharts] = useState(true);
  const [includeNotes, setIncludeNotes] = useState(true);
  const [isExporting, setIsExporting] = useState(false);
  const [exportComplete, setExportComplete] = useState(false);

  const handleExport = () => {
    setIsExporting(true);
    setTimeout(() => {
      setIsExporting(false);
      setExportComplete(true);
    }, 1500);
  };

  return (
    <div className="p-6 max-w-4xl mx-auto space-y-6">
      <button 
        onClick={() => navigate(-1)}
        className="flex items-center text-sm text-gray-500 hover:text-gray-700 transition"
      >
        <ArrowLeft className="w-4 h-4 mr-1" /> Back to Patient Profile
      </button>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
        <div className="flex items-center space-x-3 mb-6 border-b pb-4">
          <div className="p-3 bg-teal-50 text-teal-600 rounded-lg">
            <FileText className="w-6 h-6" />
          </div>
          <div>
            <h1 className="text-xl font-bold text-gray-900">Export Clinical Report</h1>
            <p className="text-sm text-gray-500">Patient ID: {patientId} — Generate compliance & recovery summary</p>
          </div>
        </div>

        {exportComplete ? (
          <div className="text-center py-8 space-y-4">
            <CheckCircle className="w-16 h-16 text-emerald-500 mx-auto animate-bounce" />
            <h2 className="text-xl font-bold text-gray-800">Report Successfully Exported!</h2>
            <p className="text-gray-500 text-sm max-w-md mx-auto">
              The clinical summary report for Patient <strong>{patientId}</strong> in <strong>{format.toUpperCase()}</strong> format is ready for download.
            </p>
            <div className="flex justify-center space-x-3 pt-4">
              <button 
                onClick={() => setExportComplete(false)}
                className="px-4 py-2 border border-gray-300 rounded-lg text-sm text-gray-700 hover:bg-gray-50"
              >
                Export Another Report
              </button>
              <button 
                onClick={() => navigate(`/doctor/patients/${patientId}`)}
                className="px-4 py-2 bg-teal-600 text-white rounded-lg text-sm font-semibold hover:bg-teal-700 shadow"
              >
                Return to Patient Details
              </button>
            </div>
          </div>
        ) : (
          <div className="space-y-6">
            {/* Format Selection */}
            <div>
              <label className="block text-sm font-semibold text-gray-700 mb-2">Export Format</label>
              <div className="grid grid-cols-3 gap-4">
                {['pdf', 'csv', 'json'].map((f) => (
                  <button
                    key={f}
                    onClick={() => setFormat(f)}
                    className={`p-4 rounded-xl border text-center font-bold text-sm uppercase transition ${
                      format === f 
                        ? 'border-teal-500 bg-teal-50 text-teal-700 ring-2 ring-teal-500/20' 
                        : 'border-gray-200 text-gray-600 hover:border-gray-300'
                    }`}
                  >
                    {f}
                  </button>
                ))}
              </div>
            </div>

            {/* Date Range Selection */}
            <div>
              <label className="block text-sm font-semibold text-gray-700 mb-2">Date Range</label>
              <select 
                value={dateRange}
                onChange={(e) => setDateRange(e.target.value)}
                className="w-full p-3 border border-gray-200 rounded-lg text-sm bg-white focus:ring-2 focus:ring-teal-500"
              >
                <option value="7d">Last 7 Days</option>
                <option value="30d">Last 30 Days (Recommended)</option>
                <option value="90d">Last 90 Days</option>
                <option value="full">Full Recovery History</option>
              </select>
            </div>

            {/* Content Options */}
            <div className="space-y-3 pt-2">
              <label className="block text-sm font-semibold text-gray-700">Include Sections</label>
              <label className="flex items-center space-x-3 text-sm text-gray-700 cursor-pointer">
                <input 
                  type="checkbox" 
                  checked={includeCharts} 
                  onChange={(e) => setIncludeCharts(e.target.checked)}
                  className="rounded text-teal-600 focus:ring-teal-500 w-4 h-4" 
                />
                <span>Pain & Adherence Visual Charts</span>
              </label>
              <label className="flex items-center space-x-3 text-sm text-gray-700 cursor-pointer">
                <input 
                  type="checkbox" 
                  checked={includeNotes} 
                  onChange={(e) => setIncludeNotes(e.target.checked)}
                  className="rounded text-teal-600 focus:ring-teal-500 w-4 h-4" 
                />
                <span>Doctor Recommendation History & Clinical Notes</span>
              </label>
            </div>

            {/* Action Buttons */}
            <div className="pt-6 border-t flex justify-end space-x-3">
              <button 
                onClick={() => navigate(-1)}
                className="px-4 py-2 text-gray-600 text-sm font-medium hover:text-gray-800"
              >
                Cancel
              </button>
              <button 
                onClick={handleExport}
                disabled={isExporting}
                className="flex items-center space-x-2 px-6 py-2.5 bg-teal-600 text-white rounded-lg font-semibold text-sm hover:bg-teal-700 shadow disabled:opacity-50 transition"
              >
                {isExporting ? (
                  <span>Generating Report...</span>
                ) : (
                  <>
                    <Download className="w-4 h-4" />
                    <span>Download {format.toUpperCase()} Report</span>
                  </>
                )}
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
