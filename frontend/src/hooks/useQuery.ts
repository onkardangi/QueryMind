import { useState } from 'react';
import type { QueryResponse } from '../types';
import { executeQuery } from '../api/queries';

type LoadingStep = 'Analyzing schema...' | 'Generating SQL...' | 'Running query...' | 'Explaining results...';

export function useNLQuery() {
  const [loading, setLoading] = useState(false);
  const [loadingStep, setLoadingStep] = useState<LoadingStep | null>(null);
  const [results, setResults] = useState<QueryResponse[]>([]);
  const [error, setError] = useState<string | null>(null);

  const runQuery = async (connectionId: string, naturalLanguageQuery: string) => {
    setLoading(true);
    setError(null);

    const steps: LoadingStep[] = [
      'Analyzing schema...',
      'Generating SQL...',
      'Running query...',
      'Explaining results...',
    ];
    let stepIndex = 0;
    setLoadingStep(steps[0]);

    const interval = setInterval(() => {
      stepIndex = Math.min(stepIndex + 1, steps.length - 1);
      setLoadingStep(steps[stepIndex]);
    }, 2000);

    try {
      const { data } = await executeQuery({ connectionId, naturalLanguageQuery });
      setResults((prev) => [...prev, data]);
    } catch (err) {
      const message = err instanceof Error ? err.message : 'An error occurred';
      setError(message);
    } finally {
      clearInterval(interval);
      setLoading(false);
      setLoadingStep(null);
    }
  };

  const clearResults = () => setResults([]);

  return { loading, loadingStep, results, error, runQuery, clearResults };
}
