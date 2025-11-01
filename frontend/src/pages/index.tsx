'use client';

import { useState } from 'react';

export default function Home() {
  const [amount, setAmount] = useState('');
  const [department, setDepartment] = useState('');
  const [requiresManager, setRequiresManager] = useState(false);
  const [result, setResult] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setResult(null);

    try {
      const response = await fetch('/api/workflow', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          amount: parseFloat(amount),
          department,
          requiresManagerApproval: requiresManager,
        }),
      });

      const text = await response.text();
      if (!response.ok) throw new Error(text);
      const obj = JSON.parse(text);
      setResult(JSON.stringify(obj, null, 2));
    } catch (err: any) {
      setResult('Error executing workflow: ' + err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="min-h-screen flex items-center justify-center bg-gray-50 p-4">
      <div className="bg-white shadow-lg rounded-2xl p-8 w-full">
        <h1 className="text-2xl font-semibold text-center mb-6 text-gray-800">
          Invoice Approval Workflow
        </h1>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block mb-1 font-medium text-gray-700">
              Amount (USD)
            </label>
            <input
              type="number"
              className="w-full border border-gray-300 rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              required
            />
          </div>

          <div>
            <label className="block mb-1 font-medium text-gray-700">
              Department
            </label>
            <input
              type="text"
              className="w-full border border-gray-300 rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
              value={department}
              onChange={(e) => setDepartment(e.target.value)}
              required
            />
          </div>

          <div className="flex items-center">
            <input
              type="checkbox"
              id="managerApproval"
              checked={requiresManager}
              onChange={(e) => setRequiresManager(e.target.checked)}
              className="mr-2"
            />
            <label htmlFor="managerApproval" className="text-gray-700">
              Requires Manager Approval
            </label>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 transition disabled:opacity-70"
          >
            {loading ? 'Executing...' : 'Execute Workflow'}
          </button>
        </form>

        {result && (
          <div className="bg-gray-50 rounded-lg p-4 h-96 overflow-y-auto">
            <pre>{result}</pre>
          </div>
        )}
      </div>
    </main>
  );
}
