import { useConnectionStore } from '../store/connectionStore';
import ChatInterface from '../components/chat/ChatInterface';

export default function DashboardPage() {
  const { activeConnectionId } = useConnectionStore();

  if (!activeConnectionId) {
    return (
      <div className="flex items-center justify-center h-full text-gray-500">
        <div className="text-center">
          <p className="text-lg font-medium">No connection selected</p>
          <p className="text-sm mt-1">Select a database connection from the sidebar to start querying.</p>
        </div>
      </div>
    );
  }

  return <ChatInterface connectionId={activeConnectionId} />;
}
