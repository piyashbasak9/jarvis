import { useEffect, useState } from 'react';
import {
  FlatList,
  KeyboardAvoidingView,
  Platform,
  StyleSheet,
  View,
} from 'react-native';
import { ActivityIndicator, Button, Card, Text, TextInput } from 'react-native-paper';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  createConversation,
  getMessages,
  sendMessage,
  type ChatMessage,
  type Conversation,
} from '../../src/api/chat';

const suggestions = [
  'I got my salary 38k today',
  'Spent 250 on lunch',
  'How much did I spend today?',
  'What is my net worth?',
];

const clientId = () =>
  'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (character) => {
    const random = (Math.random() * 16) | 0;
    return (character === 'x' ? random : (random & 0x3) | 0x8).toString(16);
  });

export default function ChatScreen() {
  const [conversation, setConversation] = useState<Conversation | null>(null);
  const [text, setText] = useState('');
  const queryClient = useQueryClient();

  useEffect(() => {
    void createConversation().then(setConversation);
  }, []);

  const messages = useQuery({
    queryKey: ['chat', conversation?.id],
    queryFn: () => getMessages(conversation!.id),
    enabled: !!conversation,
  });

  const mutation = useMutation({
    mutationFn: (value: string) => sendMessage(conversation!.id, value, clientId()),
    onSuccess: async (result) => {
      await queryClient.invalidateQueries({ queryKey: ['chat', conversation?.id] });
      if (result.assistantMessage) {
        queryClient.setQueryData<ChatMessage[]>(['chat', conversation?.id], (old) => [
          ...(old ?? []),
          result.userMessage,
          result.assistantMessage!,
        ]);
      }
      await queryClient.invalidateQueries({ queryKey: ['dashboard'] });
      await queryClient.invalidateQueries({ queryKey: ['accounts'] });
      await queryClient.invalidateQueries({ queryKey: ['transactions'] });
    },
  });

  const send = (value = text) => {
    const clean = value.trim();
    if (!clean || !conversation || mutation.isPending) return;
    setText('');
    mutation.mutate(clean);
  };

  return (
    <KeyboardAvoidingView
      style={styles.screen}
      behavior={Platform.OS === 'ios' ? 'padding' : undefined}
    >
      <View style={styles.header}>
        <Text variant="titleLarge">Chat with Jarvis</Text>
        <Text style={styles.subtitle}>Ask, record, or review your money.</Text>
      </View>

      {!conversation || messages.isLoading ? (
        <View style={styles.loader}>
          <ActivityIndicator color="#39D5E8" />
        </View>
      ) : (
        <FlatList
          data={messages.data ?? []}
          keyExtractor={(item) => item.id}
          contentContainerStyle={styles.list}
          renderItem={({ item }) => (
            <Card style={[styles.bubble, item.role === 'USER' ? styles.userBubble : styles.assistantBubble]}>
              <Card.Content>
                <Text>{item.content}</Text>
              </Card.Content>
            </Card>
          )}
          ListEmptyComponent={
            <View style={styles.suggestions}>
              <Text style={styles.subtitle}>Try asking</Text>
              {suggestions.map((suggestion) => (
                <Button
                  key={suggestion}
                  mode="outlined"
                  compact
                  onPress={() => send(suggestion)}
                  style={styles.suggestion}
                >
                  {suggestion}
                </Button>
              ))}
            </View>
          }
        />
      )}

      {mutation.isPending ? <Text style={styles.typing}>Jarvis is thinking…</Text> : null}
      {mutation.isError ? (
        <Text style={styles.error}>Could not send this message. Please try again.</Text>
      ) : null}

      <View style={styles.composer}>
        <TextInput
          mode="outlined"
          value={text}
          onChangeText={setText}
          placeholder="Message Jarvis"
          multiline
          style={styles.input}
          onSubmitEditing={() => send()}
        />
        <Button mode="contained" disabled={!text.trim() || mutation.isPending} onPress={() => send()}>
          Send
        </Button>
      </View>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: '#070B12' },
  header: { padding: 18, borderBottomWidth: 1, borderBottomColor: '#1B2634' },
  subtitle: { color: '#9CAABD', marginTop: 4 },
  list: { padding: 16, gap: 10, flexGrow: 1 },
  bubble: { maxWidth: '88%', backgroundColor: '#101722' },
  userBubble: { alignSelf: 'flex-end', backgroundColor: '#004F58' },
  assistantBubble: { alignSelf: 'flex-start' },
  suggestions: { flex: 1, justifyContent: 'center', gap: 10 },
  suggestion: { alignSelf: 'flex-start' },
  loader: { flex: 1, justifyContent: 'center' },
  typing: { color: '#9CAABD', paddingHorizontal: 16 },
  error: { color: '#FF9C9C', paddingHorizontal: 16 },
  composer: {
    flexDirection: 'row',
    alignItems: 'flex-end',
    padding: 10,
    gap: 8,
    borderTopWidth: 1,
    borderTopColor: '#1B2634',
  },
  input: { flex: 1, maxHeight: 120, backgroundColor: '#101722' },
});
