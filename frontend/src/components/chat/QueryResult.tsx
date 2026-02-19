import { useState } from 'react';
import { Light as SyntaxHighlighter } from 'react-syntax-highlighter';
import sql from 'react-syntax-highlighter/dist/esm/languages/hljs/sql';
import { vs2015 } from 'react-syntax-highlighter/dist/esm/styles/hljs';
import type { QueryResponse } from '../../types';
import SmartChart from '../charts/SmartChart';
import { ChevronDown, ChevronUp, AlertTriangle, Clock, Rows3 } from 'lucide-react';

SyntaxHighlighter.registerLanguage('sql', sql);

interface QueryResultProps {
  result: QueryResponse;
}

export default function QueryResult({ result }: QueryResultProps) {
  const [sqlExpanded, setSqlExpanded] = useState(false);

  if (result.executionStatus === 'BLOCKED') {
    return (
      <div className="bg-amber-50 border border-amber-200 rounded-xl p-4">
        <div className="flex items-center gap-2 text-amber-700 font-medium text-sm">
          <AlertTriangle className="w-4 h-4" />
          Query Blocked
        </div>
        <p className="text-sm text-amber-600 mt-1">{result.blockedReason}</p>
      </div>
    );
  }

  if (result.executionStatus === 'FAILED') {
    return (
      <div className="bg-red-50 border border-red-200 rounded-xl p-4">
        <div className="flex items-center gap-2 text-red-700 font-medium text-sm">
          <AlertTriangle className="w-4 h-4" />
          Query Failed
        </div>
        <p className="text-sm text-red-600 mt-1">{result.errorMessage}</p>
        <button onClick={() => setSqlExpanded(!sqlExpanded)} className="mt-2 text-xs text-red-500 hover:underline">
          {sqlExpanded ? 'Hide SQL' : 'Show SQL'}
        </button>
        {sqlExpanded && (
          <SyntaxHighlighter language="sql" style={vs2015} className="rounded-lg mt-2 text-xs">
            {result.generatedSql}
          </SyntaxHighlighter>
        )}
      </div>
    );
  }

  return (
    <div className="bg-white border border-gray-200 rounded-xl overflow-hidden">
      {/* SQL block */}
      <button
        onClick={() => setSqlExpanded(!sqlExpanded)}
        className="w-full flex items-center justify-between px-4 py-2 bg-gray-50 text-sm text-gray-600 hover:bg-gray-100"
      >
        <span className="font-medium">Generated SQL</span>
        {sqlExpanded ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
      </button>
      {sqlExpanded && (
        <SyntaxHighlighter language="sql" style={vs2015} className="text-xs !m-0 !rounded-none">
          {result.generatedSql}
        </SyntaxHighlighter>
      )}

      {/* Chart / Data */}
      <div className="p-4">
        <SmartChart
          chartType={result.chartType}
          columns={result.columns}
          rows={result.rows}
        />
      </div>

      {/* AI explanation */}
      {result.aiExplanation && (
        <div className="px-4 pb-3">
          <p className="text-sm text-gray-700">{result.aiExplanation}</p>
        </div>
      )}

      {/* Footer metadata */}
      <div className="px-4 py-2 bg-gray-50 flex items-center gap-4 text-xs text-gray-400">
        {result.rowCount != null && (
          <span className="flex items-center gap-1">
            <Rows3 className="w-3 h-3" />
            {result.rowCount} rows
          </span>
        )}
        {result.executionTimeMs != null && (
          <span className="flex items-center gap-1">
            <Clock className="w-3 h-3" />
            {result.executionTimeMs}ms
          </span>
        )}
      </div>
    </div>
  );
}
