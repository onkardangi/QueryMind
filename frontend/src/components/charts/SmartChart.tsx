import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
  LineChart, Line,
  PieChart, Pie, Cell,
} from 'recharts';
import type { ColumnMeta } from '../../types';
import { clsx } from 'clsx';

const PIE_COLORS = ['#6366f1', '#8b5cf6', '#06b6d4', '#10b981', '#f59e0b', '#ef4444', '#ec4899', '#84cc16'];

interface SmartChartProps {
  chartType: string | null;
  columns: ColumnMeta[];
  rows: unknown[][];
}

export default function SmartChart({ chartType, columns, rows }: SmartChartProps) {
  if (!columns.length || !rows.length) {
    return <p className="text-sm text-gray-400">No data to display.</p>;
  }

  const data = rows.map((row) => {
    const obj: Record<string, unknown> = {};
    columns.forEach((col, i) => {
      obj[col.name] = row[i];
    });
    return obj;
  });

  if (chartType === 'STAT') {
    const value = rows[0][0];
    return (
      <div className="flex flex-col items-center justify-center py-8">
        <p className="text-4xl font-bold text-indigo-600">
          {typeof value === 'number' ? value.toLocaleString() : String(value)}
        </p>
        <p className="text-sm text-gray-500 mt-2">{columns[0].name}</p>
      </div>
    );
  }

  if (chartType === 'BAR') {
    const labelKey = columns[0].name;
    const valueKey = columns[1].name;
    const maxLabelLen = Math.max(...data.map((d) => String(d[labelKey] ?? '').length));
    const horizontal = maxLabelLen > 10;

    return (
      <ResponsiveContainer width="100%" height={300}>
        {horizontal ? (
          <BarChart data={data} layout="vertical" margin={{ left: 20 }}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis type="number" />
            <YAxis dataKey={labelKey} type="category" width={120} tick={{ fontSize: 12 }} />
            <Tooltip />
            <Bar dataKey={valueKey} fill="#6366f1" radius={[0, 4, 4, 0]} />
          </BarChart>
        ) : (
          <BarChart data={data}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey={labelKey} tick={{ fontSize: 12 }} />
            <YAxis />
            <Tooltip />
            <Bar dataKey={valueKey} fill="#6366f1" radius={[4, 4, 0, 0]} />
          </BarChart>
        )}
      </ResponsiveContainer>
    );
  }

  if (chartType === 'LINE') {
    const xKey = columns[0].name;
    const yKey = columns[1].name;
    return (
      <ResponsiveContainer width="100%" height={300}>
        <LineChart data={data}>
          <CartesianGrid strokeDasharray="3 3" />
          <XAxis dataKey={xKey} tick={{ fontSize: 12 }} />
          <YAxis />
          <Tooltip />
          <Line type="monotone" dataKey={yKey} stroke="#6366f1" strokeWidth={2} dot={{ r: 3 }} />
        </LineChart>
      </ResponsiveContainer>
    );
  }

  if (chartType === 'PIE') {
    const nameKey = columns[0].name;
    const valueKey = columns[1].name;
    return (
      <ResponsiveContainer width="100%" height={300}>
        <PieChart>
          <Pie
            data={data}
            dataKey={valueKey}
            nameKey={nameKey}
            cx="50%"
            cy="50%"
            outerRadius={100}
            label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
          >
            {data.map((_, i) => (
              <Cell key={i} fill={PIE_COLORS[i % PIE_COLORS.length]} />
            ))}
          </Pie>
          <Tooltip />
        </PieChart>
      </ResponsiveContainer>
    );
  }

  // TABLE (default)
  return (
    <div className="overflow-auto max-h-96">
      <table className="w-full text-sm">
        <thead>
          <tr className="border-b border-gray-200">
            {columns.map((col) => (
              <th key={col.name} className="text-left px-3 py-2 font-medium text-gray-700">
                <div className="flex items-center gap-1">
                  {col.name}
                  <span
                    className={clsx(
                      'text-[10px] px-1.5 py-0.5 rounded-full font-normal',
                      isNumericType(col.type) && 'bg-green-100 text-green-700',
                      isDateType(col.type) && 'bg-purple-100 text-purple-700',
                      isTextType(col.type) && 'bg-blue-100 text-blue-700',
                      !isNumericType(col.type) && !isDateType(col.type) && !isTextType(col.type) && 'bg-gray-100 text-gray-600'
                    )}
                  >
                    {col.type}
                  </span>
                </div>
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((row, ri) => (
            <tr key={ri} className={ri % 2 === 0 ? 'bg-white' : 'bg-gray-50'}>
              {row.map((cell, ci) => (
                <td key={ci} className="px-3 py-2 text-gray-600">
                  {cell == null ? <span className="text-gray-300">NULL</span> : String(cell)}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function isNumericType(t: string) {
  return /int|numeric|decimal|float|real|double|serial|money/i.test(t);
}
function isDateType(t: string) {
  return /date|timestamp|time/i.test(t);
}
function isTextType(t: string) {
  return /varchar|text|char|name|bpchar/i.test(t);
}
