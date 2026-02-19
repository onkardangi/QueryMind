import { useState, useRef, useEffect } from 'react';
import { useNLQuery } from '../../hooks/useQuery';
import MessageBubble from './MessageBubble';
import QueryResult from './QueryResult';
import { Send, Loader2 } from 'lucide-react';

interface ChatInterfaceProps {
  connectionId: string;
}

export default function ChatInterface({ connectionId }: ChatInterfaceProps) {
  const [input, setInput] = useState('');
  const { loading, loadingStep, results, error, runQuery } = useNLQuery();
  const messagesEndRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [results, loading]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!input.trim() || loading) return;
    runQuery(connectionId, input.trim());
    setInput('');
  };

  return (
    <div className="flex flex-col h-full">
      <div className="flex-1 overflow-auto p-6 space-y-6">
        {results.length === 0 && !loading && (
          <div className="flex items-center justify-center h-full text-gray-400">
            <div className="text-center">
              <p className="text-lg">Ask a question about your data</p>
              <p className="text-sm mt-1">e.g. "What are the top 10 customers by revenue?"</p>
            </div>
          </div>
        )}

        {results.map((result) => (
          <div key={result.id} className="space-y-3">
            <MessageBubble type="user" content={result.naturalLanguageQuery} />
            <QueryResult result={result} />
          </div>
        ))}

        {loading && (
          <div className="flex items-center gap-3 text-indigo-600">
            <Loader2 className="w-5 h-5 animate-spin" />
            <span className="text-sm font-medium">{loadingStep}</span>
          </div>
        )}

        {error && (
          <div className="p-4 bg-red-50 text-red-700 rounded-lg text-sm">{error}</div>
        )}

        <div ref={messagesEndRef} />
      </div>

      <form onSubmit={handleSubmit} className="p-4 border-t border-gray-200 bg-white">
        <div className="flex gap-3 max-w-4xl mx-auto">
          <input
            type="text"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Ask a question about your data..."
            className="flex-1 px-4 py-3 border border-gray-300 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:border-transparent"
            disabled={loading}
          />
          <button
            type="submit"
            disabled={loading || !input.trim()}
            className="px-4 py-3 bg-indigo-600 text-white rounded-xl hover:bg-indigo-700 disabled:opacity-50"
          >
            <Send className="w-5 h-5" />
          </button>
        </div>
      </form>
    </div>
  );
}
