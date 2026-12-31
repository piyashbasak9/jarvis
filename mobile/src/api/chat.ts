import { api } from './client';

export type ChatMessage = {
  id: string;
  role: 'USER' | 'ASSISTANT' | 'TOOL';
  content: string;
  createdAt: string;
};

export type Conversation = {
  id: string;
  title: string;
  lastMessageAt: string;
};

export async function createConversation() {
  return (await api.post<Conversation>('/chat/conversations')).data;
}

export async function getMessages(id: string) {
  return (await api.get<ChatMessage[]>(`/chat/conversations/${id}/messages`)).data;
}

export async function sendMessage(id: string, text: string, clientMessageId: string) {
  return (
    await api.post<{ userMessage: ChatMessage; assistantMessage: ChatMessage | null }>(
      `/chat/conversations/${id}/messages`,
      { text, clientMessageId },
    )
  ).data;
}
