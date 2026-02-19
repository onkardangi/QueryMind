import { clsx } from 'clsx';

interface MessageBubbleProps {
  type: 'user' | 'system';
  content: string;
}

export default function MessageBubble({ type, content }: MessageBubbleProps) {
  return (
    <div className={clsx('flex', type === 'user' ? 'justify-end' : 'justify-start')}>
      <div
        className={clsx(
          'max-w-[80%] px-4 py-2 rounded-2xl text-sm',
          type === 'user'
            ? 'bg-indigo-600 text-white rounded-br-sm'
            : 'bg-gray-100 text-gray-800 rounded-bl-sm'
        )}
      >
        {content}
      </div>
    </div>
  );
}
